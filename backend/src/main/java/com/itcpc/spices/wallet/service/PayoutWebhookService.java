package com.itcpc.spices.wallet.service;

import com.itcpc.spices.wallet.gateway.PayoutGatewayProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Receives RazorpayX payout events (payout.processed, payout.failed, payout.reversed, ...). */
@Service
public class PayoutWebhookService {

    private static final Logger log = LoggerFactory.getLogger(PayoutWebhookService.class);

    private final PayoutGatewayProperties props;
    private final WithdrawalStore store;
    private final JsonMapper jsonMapper;

    public PayoutWebhookService(PayoutGatewayProperties props, WithdrawalStore store, JsonMapper jsonMapper) {
        this.props = props;
        this.store = store;
        this.jsonMapper = jsonMapper;
    }

    public void handle(String rawBody, String signature) {
        if (!validSignature(rawBody, signature)) {
            log.warn("Payout webhook rejected: invalid signature");
            throw new WalletException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }

        JsonNode root;
        try {
            root = jsonMapper.readTree(rawBody);
        } catch (RuntimeException e) {
            throw new WalletException(HttpStatus.BAD_REQUEST, "Malformed webhook body");
        }

        String event = root.path("event").asText("");
        if (!event.startsWith("payout.")) {
            log.debug("Payout webhook event {} ignored", event);
            return;
        }
        JsonNode payout = root.path("payload").path("payout").path("entity");
        String reason = firstNonBlank(
                payout.path("failure_reason").asText(""),
                payout.path("status_details").path("description").asText(""));

        store.applyWebhook(
                payout.path("id").asText(""),
                payout.path("reference_id").asText(""),
                payout.path("status").asText(""),
                payout.path("utr").asText(""),
                reason);
    }

    private boolean validSignature(String rawBody, String signature) {
        String secret = props.webhookSecret();
        if (secret == null || secret.isBlank() || rawBody == null || signature == null) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    signature.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Signature calculation failed", e);
        }
    }

    private static String firstNonBlank(String a, String b) {
        return !a.isBlank() ? a : b;
    }
}
