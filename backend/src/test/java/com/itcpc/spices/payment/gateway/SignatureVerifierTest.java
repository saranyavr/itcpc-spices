package com.itcpc.spices.payment.gateway;

import com.itcpc.spices.payment.PaymentGatewayProperties;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignatureVerifierTest {

    private static final String KEY_SECRET = "test_key_secret";
    private static final String WEBHOOK_SECRET = "test_webhook_secret";

    private final SignatureVerifier verifier = new SignatureVerifier(
            new PaymentGatewayProperties("key_id", KEY_SECRET, WEBHOOK_SECRET, "http://localhost"));

    private static String hmac(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void validPaymentSignatureIsAccepted() throws Exception {
        String signature = hmac("order_1|pay_1", KEY_SECRET);
        assertTrue(verifier.verifyPayment("order_1", "pay_1", signature));
    }

    @Test
    void wrongPaymentSignatureIsRejected() {
        assertFalse(verifier.verifyPayment("order_1", "pay_1", "wrong_signature"));
    }

    @Test
    void tamperedPaymentIdIsRejected() throws Exception {
        String signature = hmac("order_1|pay_1", KEY_SECRET);
        assertFalse(verifier.verifyPayment("order_1", "pay_2", signature));
    }

    @Test
    void validWebhookSignatureIsAccepted() throws Exception {
        String body = "{\"event\":\"payment.captured\"}";
        assertTrue(verifier.verifyWebhook(body, hmac(body, WEBHOOK_SECRET)));
    }

    @Test
    void wrongWebhookSignatureIsRejected() {
        assertFalse(verifier.verifyWebhook("{\"event\":\"x\"}", "bad"));
    }

    @Test
    void nullSignatureIsRejected() {
        assertFalse(verifier.verifyPayment("order_1", "pay_1", null));
    }
}