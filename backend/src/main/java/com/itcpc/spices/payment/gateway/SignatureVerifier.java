package com.itcpc.spices.payment.gateway;

import com.itcpc.spices.payment.PaymentGatewayProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
public class SignatureVerifier {

    private final PaymentGatewayProperties props;

    public SignatureVerifier(PaymentGatewayProperties props) {
        this.props = props;
    }

    public boolean verifyPayment(String orderId, String paymentId, String signature) {
        String data = orderId + "|" + paymentId;
        return matches(data, props.keySecret(), signature);
    }

    public boolean verifyWebhook(String rawBody, String signature) {
        return matches(rawBody, props.webhookSecret(), signature);
    }

    private boolean matches(String data, String secret, String signature) {
        if (data == null || secret == null || signature == null) {
            return false;
        }
        String expected = hmacSha256Hex(data, secret);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Signature calculation failed", e);
        }
    }
}