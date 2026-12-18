package com.itcpc.spices.payment.gateway;

import com.itcpc.spices.payment.PaymentGatewayProperties;
import com.itcpc.spices.payment.service.PaymentException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

@Component
public class RazorpayGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(RazorpayGateway.class);

    private final RestClient restClient;

    public RazorpayGateway(PaymentGatewayProperties props) {
        // Fail at startup with a clear message instead of a NullPointerException later.
        require(props.keyId(), "payment.gateway.key-id (RAZORPAY_KEY_ID)");
        require(props.keySecret(), "payment.gateway.key-secret (RAZORPAY_KEY_SECRET)");
        require(props.webhookSecret(), "payment.gateway.webhook-secret (RAZORPAY_WEBHOOK_SECRET)");
        require(props.baseUrl(), "payment.gateway.base-url");

        // Without timeouts a slow gateway would hang request threads forever.
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(15));

        this.restClient = RestClient.builder()
                .baseUrl(props.baseUrl())
                .requestFactory(factory)
                .defaultHeaders(h -> h.setBasicAuth(props.keyId(), props.keySecret()))
                .build();
    }

    @Override
    public GatewayOrder createOrder(Long amountPaise, String currency, String receipt) {
        Map<String, Object> response = post("/v1/orders", Map.of(
                "amount", amountPaise,
                "currency", currency,
                "receipt", receipt));

        return new GatewayOrder(
                (String) response.get("id"),
                ((Number) response.get("amount")).longValue(),
                (String) response.get("currency"));
    }

    @Override
    public GatewayRefund refund(String gatewayPaymentId, Long amountPaise, String receipt) {
        Map<String, Object> response = post("/v1/payments/" + gatewayPaymentId + "/refund", Map.of(
                "amount", amountPaise,
                "receipt", receipt));

        return new GatewayRefund((String) response.get("id"), (String) response.get("status"));
    }

    private Map<String, Object> post(String uri, Map<String, Object> body) {
        try {
            Map<String, Object> response = restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
            if (response == null) {
                throw new PaymentException(HttpStatus.BAD_GATEWAY, "Empty response from payment gateway");
            }
            return response;
        } catch (RestClientResponseException e) {
            log.error("Razorpay call {} failed: HTTP {} {}", uri, e.getStatusCode().value(), e.getResponseBodyAsString());
            throw new PaymentException(HttpStatus.BAD_GATEWAY, "Payment gateway rejected the request", e);
        } catch (RestClientException e) {
            log.error("Razorpay call {} could not be completed", uri, e);
            throw new PaymentException(HttpStatus.BAD_GATEWAY, "Payment gateway is not reachable, please try again", e);
        }
    }

    private static void require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing payment gateway setting: " + name);
        }
    }
}
