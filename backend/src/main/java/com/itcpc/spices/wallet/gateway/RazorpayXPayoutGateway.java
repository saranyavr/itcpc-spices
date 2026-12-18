package com.itcpc.spices.wallet.gateway;

import com.itcpc.spices.wallet.entity.PayoutMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pays sellers through RazorpayX Payouts (contact -> fund account -> payout). */
@Component
@ConditionalOnProperty(prefix = "payout.gateway", name = "provider", havingValue = "razorpayx")
public class RazorpayXPayoutGateway implements PayoutGateway {

    private static final Logger log = LoggerFactory.getLogger(RazorpayXPayoutGateway.class);
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final RestClient restClient;
    private final String accountNumber;

    public RazorpayXPayoutGateway(PayoutGatewayProperties props) {
        require(props.keyId(), "payout.gateway.key-id (RAZORPAYX_KEY_ID)");
        require(props.keySecret(), "payout.gateway.key-secret (RAZORPAYX_KEY_SECRET)");
        require(props.accountNumber(), "payout.gateway.account-number (RAZORPAYX_ACCOUNT_NUMBER)");
        require(props.webhookSecret(), "payout.gateway.webhook-secret (RAZORPAYX_WEBHOOK_SECRET)");
        this.accountNumber = props.accountNumber();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(20));

        this.restClient = RestClient.builder()
                .baseUrl(props.baseUrl())
                .requestFactory(factory)
                .defaultHeaders(h -> h.setBasicAuth(props.keyId(), props.keySecret()))
                .build();
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public FundAccountRef createFundAccount(PayoutDestination d) {
        Map<String, Object> contact = post("/v1/contacts", Map.of(
                "name", d.accountHolder(),
                "type", "vendor",
                "reference_id", "SELLER-" + d.sellerId()), null);
        String contactId = (String) contact.get("id");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("contact_id", contactId);
        if (d.method() == PayoutMethod.UPI) {
            body.put("account_type", "vpa");
            body.put("vpa", Map.of("address", d.upiId()));
        } else {
            body.put("account_type", "bank_account");
            body.put("bank_account", Map.of(
                    "name", d.accountHolder(),
                    "ifsc", d.ifsc(),
                    "account_number", d.accountNumber()));
        }
        Map<String, Object> fundAccount = post("/v1/fund_accounts", body, null);
        return new FundAccountRef(contactId, (String) fundAccount.get("id"));
    }

    @Override
    public GatewayPayout createPayout(String fundAccountId, long amountPaise, PayoutMethod method,
                                      String referenceId, String narration) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("account_number", accountNumber);
        body.put("fund_account_id", fundAccountId);
        body.put("amount", amountPaise);
        body.put("currency", "INR");
        body.put("mode", method == PayoutMethod.UPI ? "UPI" : "IMPS");
        body.put("purpose", "payout");
        body.put("queue_if_low_balance", true);
        body.put("reference_id", referenceId);
        body.put("narration", narration);

        Map<String, Object> response = post("/v1/payouts", body, referenceId);
        Object utr = response.get("utr");
        return new GatewayPayout((String) response.get("id"), (String) response.get("status"),
                utr == null ? null : utr.toString());
    }

    private Map<String, Object> post(String uri, Map<String, Object> body, String idempotencyKey) {
        try {
            RestClient.RequestBodySpec spec = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON);
            if (idempotencyKey != null) {
                spec = spec.header("X-Payout-Idempotency", idempotencyKey);
            }
            Map<String, Object> response = spec.body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
            if (response == null) {
                throw new PayoutGatewayException(true, "Empty response from payout gateway");
            }
            return response;
        } catch (RestClientResponseException e) {
            int code = e.getStatusCode().value();
            String reason = describe(e.getResponseBodyAsString());
            log.error("RazorpayX call {} failed: HTTP {} {}", uri, code, e.getResponseBodyAsString());
            // 4xx (except 429) means the gateway looked at the request and refused it.
            boolean definiteNo = e.getStatusCode().is4xxClientError() && code != 429;
            throw new PayoutGatewayException(!definiteNo, "Payout gateway: " + reason, e);
        } catch (RestClientException e) {
            log.error("RazorpayX call {} could not be completed", uri, e);
            throw new PayoutGatewayException(true, "Payout gateway is not reachable", e);
        }
    }

    private static String describe(String body) {
        try {
            JsonNode node = MAPPER.readTree(body);
            String description = node.path("error").path("description").asText("");
            return description.isBlank() ? "request rejected" : description;
        } catch (RuntimeException e) {
            return "request rejected";
        }
    }

    private static void require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing payout gateway setting: " + name);
        }
    }
}
