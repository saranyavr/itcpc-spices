package com.itcpc.spices.payment.controller;

import com.itcpc.spices.payment.dto.InitiatePaymentRequest;
import com.itcpc.spices.payment.dto.InitiatePaymentResponse;
import com.itcpc.spices.payment.dto.PaymentResponse;
import com.itcpc.spices.payment.dto.VerifyPaymentRequest;
import com.itcpc.spices.payment.dto.VerifyPaymentResponse;
import com.itcpc.spices.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    @PreAuthorize("hasAnyRole('TRADER','ADMIN')")
    public InitiatePaymentResponse initiate(@Valid @RequestBody InitiatePaymentRequest request,
                                            Authentication authentication) {
        return paymentService.initiate(request, authentication.getName(), isAdmin(authentication));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('TRADER','ADMIN')")
    public VerifyPaymentResponse verify(@Valid @RequestBody VerifyPaymentRequest request,
                                        Authentication authentication) {
        return paymentService.verify(request, authentication.getName(), isAdmin(authentication));
    }

    /** Public endpoint (see SecurityConfig). Protected by the Razorpay signature instead of a JWT. */
    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(
            @RequestBody String rawBody,
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestHeader(value = "X-Razorpay-Event-Id", required = false) String eventId) {
        paymentService.handleWebhook(rawBody, signature, eventId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('TRADER','ADMIN')")
    public PaymentResponse getPayment(@PathVariable Long id, Authentication authentication) {
        return paymentService.getPayment(id, authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/bill/{billId}")
    @PreAuthorize("hasAnyRole('TRADER','ADMIN')")
    public List<PaymentResponse> getPaymentsForBill(@PathVariable Long billId, Authentication authentication) {
        return paymentService.getPaymentsForBill(billId, authentication.getName(), isAdmin(authentication));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse refund(@PathVariable Long id) {
        return paymentService.refund(id);
    }

    private static boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
