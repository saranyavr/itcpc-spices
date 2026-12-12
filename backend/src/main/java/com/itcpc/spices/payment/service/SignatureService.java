package com.itcpc.spices.payment.service;
import javax.crypto.Mac; import javax.crypto.spec.SecretKeySpec; import java.nio.charset.StandardCharsets; import java.security.MessageDigest; import java.util.HexFormat;
import org.springframework.stereotype.Component;
@Component public class SignatureService {
 public boolean verify(String data,String signature,String secret){if(data==null||signature==null||secret==null||secret.isBlank())return false; try{Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));String expected=HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),signature.getBytes(StandardCharsets.UTF_8));}catch(Exception e){throw new IllegalStateException("Unable to verify Razorpay signature",e);}}
}
