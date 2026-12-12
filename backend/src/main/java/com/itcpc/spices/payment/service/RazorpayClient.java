package com.itcpc.spices.payment.service;

import com.itcpc.spices.payment.config.PaymentProperties;
import org.springframework.http.MediaType; import org.springframework.stereotype.Component; import org.springframework.web.client.RestClient;
import java.nio.charset.StandardCharsets; import java.util.Base64; import java.util.Map;

@Component
public class RazorpayClient {
 private final RestClient client; private final PaymentProperties props;
 public RazorpayClient(PaymentProperties props){this.props=props; String token=Base64.getEncoder().encodeToString((props.keyId()+":"+props.keySecret()).getBytes(StandardCharsets.UTF_8)); this.client=RestClient.builder().baseUrl("https://api.razorpay.com/v1").defaultHeader("Authorization","Basic "+token).defaultHeader("Content-Type",MediaType.APPLICATION_JSON_VALUE).build();}
 public Map createOrder(Map body){return client.post().uri("/orders").body(body).retrieve().body(Map.class);}
 public Map fetchPayment(String paymentId){return client.get().uri("/payments/{id}",paymentId).retrieve().body(Map.class);}
 public Map createQr(Map body){return client.post().uri("/payments/qr_codes").body(body).retrieve().body(Map.class);}
 public Map createContact(Map body){return client.post().uri("/contacts").body(body).retrieve().body(Map.class);}
 public Map createFundAccount(Map body){return client.post().uri("/fund_accounts").body(body).retrieve().body(Map.class);}
 public Map createPayout(Map body,String idem){return client.post().uri("/payouts").header("X-Payout-Idempotency",idem).body(body).retrieve().body(Map.class);}
 public String keyId(){return props.keyId();}
}
