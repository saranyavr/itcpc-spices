package com.itcpc.spices.payment.webhook;

import com.itcpc.spices.payment.config.PaymentProperties;
import com.itcpc.spices.payment.service.PaymentService;
import com.itcpc.spices.payment.service.SignatureService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;

@RestController
@RequestMapping("/api/payment/webhooks")
public class RazorpayWebhookController {
 private final SignatureService signatures; private final PaymentProperties properties;
 private final PaymentService payments; private final ObjectMapper mapper;
 public RazorpayWebhookController(SignatureService signatures,PaymentProperties properties,PaymentService payments,ObjectMapper mapper){this.signatures=signatures;this.properties=properties;this.payments=payments;this.mapper=mapper;}
 @PostMapping("/razorpay") public ResponseEntity<?> gateway(@RequestHeader(value="X-Razorpay-Signature",required=false) String signature,@RequestBody String raw){
  if(!signatures.verify(raw,signature,properties.webhookSecret()))return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
  try{payments.handleGatewayWebhook(mapper.readValue(raw,Map.class));return ResponseEntity.ok(Map.of("received",true));}catch(Exception ex){return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message","Invalid webhook payload"));}
 }
 @PostMapping("/payouts") public ResponseEntity<?> payouts(@RequestHeader(value="X-Razorpay-Signature",required=false) String signature,@RequestBody String raw){
  if(!signatures.verify(raw,signature,properties.payoutWebhookSecret()))return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
  try{payments.payoutWebhook(mapper.readValue(raw,Map.class));return ResponseEntity.ok(Map.of("received",true));}catch(Exception ex){return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message","Invalid payout webhook payload"));}
 }
}
