package com.itcpc.spices.payment.service;

import com.itcpc.spices.payment.BillLookup;
import com.itcpc.spices.payment.PayableBill;
import com.itcpc.spices.payment.PaymentCompletedEvent;
import com.itcpc.spices.payment.PaymentGatewayProperties;
import com.itcpc.spices.payment.PaymentRefundedEvent;
import com.itcpc.spices.payment.dto.InitiatePaymentRequest;
import com.itcpc.spices.payment.dto.PaymentResponse;
import com.itcpc.spices.payment.dto.VerifyPaymentRequest;
import com.itcpc.spices.payment.entity.Payment;
import com.itcpc.spices.payment.entity.PaymentStatus;
import com.itcpc.spices.payment.entity.PaymentWebhookEvent;
import com.itcpc.spices.payment.gateway.GatewayOrder;
import com.itcpc.spices.payment.gateway.GatewayRefund;
import com.itcpc.spices.payment.gateway.PaymentGateway;
import com.itcpc.spices.payment.gateway.SignatureVerifier;
import com.itcpc.spices.payment.repository.PaymentRepository;
import com.itcpc.spices.payment.repository.PaymentWebhookEventRepository;
import com.itcpc.spices.user.UserApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final String USER = "trader1";

    @Mock private PaymentRepository paymentRepository;
    @Mock private PaymentWebhookEventRepository webhookEventRepository;
    @Mock private PaymentGateway gateway;
    @Mock private SignatureVerifier signatureVerifier;
    @Mock private BillLookup billLookup;
    @Mock private UserApi userApi;
    @Mock private ApplicationEventPublisher eventPublisher;

    private PaymentService service;

    @BeforeEach
    void setUp() {
        PaymentGatewayProperties props = new PaymentGatewayProperties("rzp_key", "secret", "whsec", "http://localhost");
        service = new PaymentService(paymentRepository, webhookEventRepository, gateway, signatureVerifier,
                billLookup, props, JsonMapper.builder().build(), userApi, eventPublisher);
    }

    // ----------------------------------------------------------------- helpers

    private static Payment payment(PaymentStatus status) {
        Payment p = new Payment();
        ReflectionTestUtils.setField(p, "id", 100L);
        p.setBillId(1L);
        p.setTraderId(7L);
        p.setSellerId(9L);
        p.setAmountPaise(50000L);
        p.setCurrency("INR");
        p.setStatus(status);
        p.setGatewayOrderId("order_1");
        return p;
    }

    private static PayableBill bill(boolean paid) {
        return new PayableBill(1L, 7L, 9L, 50000L, paid);
    }

    private static String webhookBody(String event, String orderId, String paymentId, long amount) {
        return "{\"event\":\"" + event + "\",\"payload\":{\"payment\":{\"entity\":{\"id\":\"" + paymentId
                + "\",\"order_id\":\"" + orderId + "\",\"amount\":" + amount + "}}}}";
    }

    private void traderIs(long userId) {
        when(userApi.findUserIdByUsername(USER)).thenReturn(Optional.of(userId));
    }

    private void webhookSignatureIsValid(String body) {
        when(signatureVerifier.verifyWebhook(body, "sig")).thenReturn(true);
    }

    // ---------------------------------------------------------------- initiate

    @Test
    void initiateCreatesOrderWithAmountFromTheBill() {
        when(billLookup.getPayableBill(1L)).thenReturn(bill(false));
        traderIs(7L);
        when(gateway.createOrder(50000L, "INR", "bill_1")).thenReturn(new GatewayOrder("order_1", 50000L, "INR"));

        var response = service.initiate(new InitiatePaymentRequest(1L), USER, false);

        assertEquals("order_1", response.gatewayOrderId());
        assertEquals(50000L, response.amountPaise());
        assertEquals("rzp_key", response.keyId());

        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(saved.capture());
        assertEquals(PaymentStatus.CREATED, saved.getValue().getStatus());
        assertEquals(7L, saved.getValue().getTraderId());
        assertEquals(9L, saved.getValue().getSellerId());
    }

    @Test
    void initiateRejectsAnotherTradersBill() {
        when(billLookup.getPayableBill(1L)).thenReturn(bill(false));
        traderIs(8L);

        PaymentException ex = assertThrows(PaymentException.class,
                () -> service.initiate(new InitiatePaymentRequest(1L), USER, false));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(gateway, never()).createOrder(any(), any(), any());
    }

    @Test
    void adminCanInitiatePaymentForAnyBill() {
        when(billLookup.getPayableBill(1L)).thenReturn(bill(false));
        when(gateway.createOrder(50000L, "INR", "bill_1")).thenReturn(new GatewayOrder("order_1", 50000L, "INR"));

        var response = service.initiate(new InitiatePaymentRequest(1L), "admin", true);

        assertEquals("order_1", response.gatewayOrderId());
    }

    @Test
    void initiateRejectsAlreadyPaidBill() {
        when(billLookup.getPayableBill(1L)).thenReturn(bill(true));
        traderIs(7L);

        PaymentException ex = assertThrows(PaymentException.class,
                () -> service.initiate(new InitiatePaymentRequest(1L), USER, false));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(gateway, never()).createOrder(any(), any(), any());
    }

    @Test
    void initiateReusesAnOpenOrderInsteadOfCreatingASecondOne() {
        when(billLookup.getPayableBill(1L)).thenReturn(bill(false));
        traderIs(7L);
        when(paymentRepository.findFirstByBillIdAndStatusInOrderByIdDesc(eq(1L), anyCollection()))
                .thenReturn(Optional.of(payment(PaymentStatus.CREATED)));

        var response = service.initiate(new InitiatePaymentRequest(1L), USER, false);

        assertEquals("order_1", response.gatewayOrderId());
        verify(gateway, never()).createOrder(any(), any(), any());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    // ------------------------------------------------------------------ verify

    @Test
    void verifyWithValidSignatureMarksPaidAndPublishesEvent() {
        Payment p = payment(PaymentStatus.CREATED);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));
        traderIs(7L);
        when(signatureVerifier.verifyPayment("order_1", "pay_1", "sig")).thenReturn(true);

        var response = service.verify(new VerifyPaymentRequest("order_1", "pay_1", "sig"), USER, false);

        assertEquals("PAID", response.status());
        assertEquals("pay_1", p.getGatewayPaymentId());

        ArgumentCaptor<PaymentCompletedEvent> event = ArgumentCaptor.forClass(PaymentCompletedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertEquals(1L, event.getValue().billId());
        assertEquals(9L, event.getValue().sellerId());
        assertEquals(50000L, event.getValue().amountPaise());
    }

    @Test
    void verifyWithWrongSignatureIsRejectedAndDoesNotChangeStatus() {
        Payment p = payment(PaymentStatus.CREATED);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));
        traderIs(7L);
        when(signatureVerifier.verifyPayment("order_1", "pay_1", "bad")).thenReturn(false);

        PaymentException ex = assertThrows(PaymentException.class,
                () -> service.verify(new VerifyPaymentRequest("order_1", "pay_1", "bad"), USER, false));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals(PaymentStatus.CREATED, p.getStatus());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void verifyOnAlreadyPaidPaymentIsIdempotent() {
        Payment p = payment(PaymentStatus.PAID);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));
        traderIs(7L);

        var response = service.verify(new VerifyPaymentRequest("order_1", "pay_1", "sig"), USER, false);

        assertEquals("PAID", response.status());
        verify(signatureVerifier, never()).verifyPayment(any(), any(), any());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void verifyByAnotherTraderIsForbidden() {
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1"))
                .thenReturn(Optional.of(payment(PaymentStatus.CREATED)));
        traderIs(8L);

        PaymentException ex = assertThrows(PaymentException.class,
                () -> service.verify(new VerifyPaymentRequest("order_1", "pay_1", "sig"), USER, false));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(signatureVerifier, never()).verifyPayment(any(), any(), any());
    }

    @Test
    void secondPaymentForAnAlreadyPaidBillIsFlaggedForRefund() {
        Payment p = payment(PaymentStatus.CREATED);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));
        traderIs(7L);
        when(signatureVerifier.verifyPayment("order_1", "pay_2", "sig")).thenReturn(true);
        when(paymentRepository.existsByBillIdAndStatus(1L, PaymentStatus.PAID)).thenReturn(true);

        var response = service.verify(new VerifyPaymentRequest("order_1", "pay_2", "sig"), USER, false);

        assertEquals("REFUND_REQUIRED", response.status());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    // ----------------------------------------------------------------- webhook

    @Test
    void webhookWithBadSignatureIsRejected() {
        String body = webhookBody("payment.captured", "order_1", "pay_1", 50000);
        when(signatureVerifier.verifyWebhook(body, "bad")).thenReturn(false);

        PaymentException ex = assertThrows(PaymentException.class,
                () -> service.handleWebhook(body, "bad", "evt_1"));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        verify(webhookEventRepository, never()).save(any(PaymentWebhookEvent.class));
    }

    @Test
    void capturedWebhookMarksPaymentPaid() {
        String body = webhookBody("payment.captured", "order_1", "pay_1", 50000);
        webhookSignatureIsValid(body);
        Payment p = payment(PaymentStatus.CREATED);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));

        service.handleWebhook(body, "sig", "evt_1");

        assertEquals(PaymentStatus.PAID, p.getStatus());
        assertEquals("pay_1", p.getGatewayPaymentId());
        verify(webhookEventRepository).save(any(PaymentWebhookEvent.class));
        verify(eventPublisher).publishEvent(any(PaymentCompletedEvent.class));
    }

    @Test
    void duplicateWebhookEventIsIgnored() {
        String body = webhookBody("payment.captured", "order_1", "pay_1", 50000);
        webhookSignatureIsValid(body);
        when(webhookEventRepository.existsByEventId("evt_1")).thenReturn(true);

        service.handleWebhook(body, "sig", "evt_1");

        verify(webhookEventRepository, never()).save(any(PaymentWebhookEvent.class));
        verify(paymentRepository, never()).findByGatewayOrderIdForUpdate(any());
    }

    @Test
    void webhookWithWrongAmountDoesNotMarkPaid() {
        String body = webhookBody("payment.captured", "order_1", "pay_1", 100);
        webhookSignatureIsValid(body);
        Payment p = payment(PaymentStatus.CREATED);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));

        service.handleWebhook(body, "sig", "evt_1");

        assertEquals(PaymentStatus.CREATED, p.getStatus());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void failedWebhookMarksOpenPaymentFailed() {
        String body = webhookBody("payment.failed", "order_1", "pay_1", 50000);
        webhookSignatureIsValid(body);
        Payment p = payment(PaymentStatus.CREATED);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));

        service.handleWebhook(body, "sig", "evt_1");

        assertEquals(PaymentStatus.FAILED, p.getStatus());
    }

    @Test
    void lateFailedWebhookNeverUndoesAPaidPayment() {
        String body = webhookBody("payment.failed", "order_1", "pay_1", 50000);
        webhookSignatureIsValid(body);
        Payment p = payment(PaymentStatus.PAID);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_1")).thenReturn(Optional.of(p));

        service.handleWebhook(body, "sig", "evt_1");

        assertEquals(PaymentStatus.PAID, p.getStatus());
    }

    @Test
    void webhookForUnknownOrderIsAcknowledgedWithoutError() {
        String body = webhookBody("payment.captured", "order_x", "pay_1", 50000);
        webhookSignatureIsValid(body);
        when(paymentRepository.findByGatewayOrderIdForUpdate("order_x")).thenReturn(Optional.empty());

        service.handleWebhook(body, "sig", "evt_1");

        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void refundProcessedWebhookMarksRefundedAndPublishesEvent() {
        String body = "{\"event\":\"refund.processed\",\"payload\":{\"refund\":{\"entity\":"
                + "{\"id\":\"rfnd_1\",\"payment_id\":\"pay_1\"}}}}";
        webhookSignatureIsValid(body);
        Payment p = payment(PaymentStatus.PAID);
        p.setGatewayPaymentId("pay_1");
        when(paymentRepository.findByGatewayPaymentIdForUpdate("pay_1")).thenReturn(Optional.of(p));

        service.handleWebhook(body, "sig", "evt_1");

        assertEquals(PaymentStatus.REFUNDED, p.getStatus());
        assertEquals("rfnd_1", p.getGatewayRefundId());
        ArgumentCaptor<PaymentRefundedEvent> event = ArgumentCaptor.forClass(PaymentRefundedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertTrue(event.getValue().billWasPaidByThisPayment());
    }

    // ------------------------------------------------------------------ refund

    @Test
    void refundOfPaidPaymentCallsGatewayAndPublishesEvent() {
        Payment p = payment(PaymentStatus.PAID);
        p.setGatewayPaymentId("pay_1");
        when(paymentRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(p));
        when(gateway.refund("pay_1", 50000L, "refund_100")).thenReturn(new GatewayRefund("rfnd_1", "processed"));

        PaymentResponse response = service.refund(100L);

        assertEquals("REFUNDED", response.status());
        assertEquals("rfnd_1", p.getGatewayRefundId());
        ArgumentCaptor<PaymentRefundedEvent> event = ArgumentCaptor.forClass(PaymentRefundedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertTrue(event.getValue().billWasPaidByThisPayment());
        assertEquals(9L, event.getValue().sellerId());
        assertNotNull(event.getValue().amountPaise());
    }

    @Test
    void refundOfDuplicatePaymentDoesNotReopenTheBill() {
        Payment p = payment(PaymentStatus.REFUND_REQUIRED);
        p.setGatewayPaymentId("pay_2");
        when(paymentRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(p));
        when(gateway.refund("pay_2", 50000L, "refund_100")).thenReturn(new GatewayRefund("rfnd_2", "processed"));

        service.refund(100L);

        ArgumentCaptor<PaymentRefundedEvent> event = ArgumentCaptor.forClass(PaymentRefundedEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertEquals(false, event.getValue().billWasPaidByThisPayment());
    }

    @Test
    void refundOfUnpaidPaymentIsRejected() {
        when(paymentRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(payment(PaymentStatus.CREATED)));

        PaymentException ex = assertThrows(PaymentException.class, () -> service.refund(100L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(gateway, never()).refund(any(), any(), any());
    }

    @Test
    void refundingTwiceDoesNotCallTheGatewayAgain() {
        when(paymentRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(payment(PaymentStatus.REFUNDED)));

        PaymentResponse response = service.refund(100L);

        assertEquals("REFUNDED", response.status());
        verify(gateway, never()).refund(any(), any(), any());
    }
}
