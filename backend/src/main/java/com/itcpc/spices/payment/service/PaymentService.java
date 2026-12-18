package com.itcpc.spices.payment.service;

import com.itcpc.spices.payment.BillLookup;
import com.itcpc.spices.payment.PayableBill;
import com.itcpc.spices.payment.PaymentCompletedEvent;
import com.itcpc.spices.payment.PaymentGatewayProperties;
import com.itcpc.spices.payment.PaymentRefundedEvent;
import com.itcpc.spices.payment.dto.InitiatePaymentRequest;
import com.itcpc.spices.payment.dto.InitiatePaymentResponse;
import com.itcpc.spices.payment.dto.PaymentResponse;
import com.itcpc.spices.payment.dto.VerifyPaymentRequest;
import com.itcpc.spices.payment.dto.VerifyPaymentResponse;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private static final String CURRENCY = "INR";

    /** An existing order in one of these states is reused instead of creating a second order. */
    private static final List<PaymentStatus> REUSABLE =
            List.of(PaymentStatus.CREATED, PaymentStatus.PENDING, PaymentStatus.FAILED);

    private final PaymentRepository paymentRepository;
    private final PaymentWebhookEventRepository webhookEventRepository;
    private final PaymentGateway gateway;
    private final SignatureVerifier signatureVerifier;
    private final BillLookup billLookup;
    private final PaymentGatewayProperties props;
    private final JsonMapper jsonMapper;
    private final UserApi userApi;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentWebhookEventRepository webhookEventRepository,
                          PaymentGateway gateway,
                          SignatureVerifier signatureVerifier,
                          BillLookup billLookup,
                          PaymentGatewayProperties props,
                          JsonMapper jsonMapper,
                          UserApi userApi,
                          ApplicationEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.webhookEventRepository = webhookEventRepository;
        this.gateway = gateway;
        this.signatureVerifier = signatureVerifier;
        this.billLookup = billLookup;
        this.props = props;
        this.jsonMapper = jsonMapper;
        this.userApi = userApi;
        this.eventPublisher = eventPublisher;
    }

    // ------------------------------------------------------------------ initiate

    /**
     * Deliberately NOT @Transactional: the Razorpay HTTP call must not hold a DB connection open.
     * Each repository call below runs in its own short transaction.
     */
    public InitiatePaymentResponse initiate(InitiatePaymentRequest request, String username, boolean admin) {
        // amount comes from the server (bill), never from the client
        PayableBill bill = billLookup.getPayableBill(request.billId());
        assertCanAccess(bill.traderId(), username, admin);

        if (bill.paid() || paymentRepository.existsByBillIdAndStatus(bill.billId(), PaymentStatus.PAID)) {
            throw new PaymentException(HttpStatus.CONFLICT, "This bill is already paid");
        }

        // Double-click / page refresh: hand back the same order instead of creating another one.
        Payment existing = paymentRepository
                .findFirstByBillIdAndStatusInOrderByIdDesc(bill.billId(), REUSABLE)
                .filter(p -> p.getAmountPaise() == bill.amountPaise())
                .orElse(null);
        if (existing != null) {
            return toInitiateResponse(existing);
        }

        GatewayOrder order = gateway.createOrder(bill.amountPaise(), CURRENCY, "bill_" + bill.billId());

        Payment payment = new Payment();
        payment.setBillId(bill.billId());
        payment.setTraderId(bill.traderId());
        payment.setSellerId(bill.sellerId());
        payment.setAmountPaise(bill.amountPaise());
        payment.setCurrency(CURRENCY);
        payment.setStatus(PaymentStatus.CREATED);
        payment.setGatewayOrderId(order.orderId());
        paymentRepository.save(payment);

        log.info("Payment order created: bill={} order={} amountPaise={}",
                bill.billId(), order.orderId(), bill.amountPaise());
        return toInitiateResponse(payment);
    }

    // -------------------------------------------------------------------- verify

    @Transactional
    public VerifyPaymentResponse verify(VerifyPaymentRequest request, String username, boolean admin) {
        Payment payment = paymentRepository.findByGatewayOrderIdForUpdate(request.gatewayOrderId())
                .orElseThrow(() -> new PaymentException(HttpStatus.NOT_FOUND, "Payment not found"));
        assertCanAccess(payment.getTraderId(), username, admin);

        if (payment.getStatus() == PaymentStatus.PAID) {
            return new VerifyPaymentResponse(payment.getId(), payment.getStatus().name());
        }

        boolean valid = signatureVerifier.verifyPayment(
                request.gatewayOrderId(),
                request.gatewayPaymentId(),
                request.signature());

        if (!valid) {
            // Do NOT change the status here: anyone could otherwise fail a good payment
            // by sending a wrong signature. The webhook decides success or failure.
            log.warn("Invalid payment signature for order {}", request.gatewayOrderId());
            throw new PaymentException(HttpStatus.BAD_REQUEST, "Invalid payment signature");
        }

        markPaid(payment, request.gatewayPaymentId());
        return new VerifyPaymentResponse(payment.getId(), payment.getStatus().name());
    }

    // ------------------------------------------------------------------- webhook

    @Transactional
    public void handleWebhook(String rawBody, String signature, String headerEventId) {
        if (!signatureVerifier.verifyWebhook(rawBody, signature)) {
            log.warn("Webhook rejected: invalid signature");
            throw new PaymentException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }

        JsonNode root;
        try {
            root = jsonMapper.readTree(rawBody);
        } catch (RuntimeException e) {
            throw new PaymentException(HttpStatus.BAD_REQUEST, "Malformed webhook body");
        }

        String event = text(root.path("event"));
        JsonNode paymentEntity = root.path("payload").path("payment").path("entity");
        JsonNode refundEntity = root.path("payload").path("refund").path("entity");

        String orderId = text(paymentEntity.path("order_id"));
        String paymentId = text(paymentEntity.path("id"));
        if (paymentId.isEmpty()) {
            paymentId = text(refundEntity.path("payment_id"));
        }
        String refundId = text(refundEntity.path("id"));
        long amountPaise = parseLong(text(paymentEntity.path("amount")));

        // Razorpay's own event id is the same on every retry, so it is the best dedupe key.
        String eventId = (headerEventId != null && !headerEventId.isBlank())
                ? headerEventId
                : event + ":" + (refundId.isEmpty() ? paymentId : refundId);

        if (webhookEventRepository.existsByEventId(eventId)) {
            log.debug("Webhook {} already processed", eventId);
            return;
        }
        PaymentWebhookEvent record = new PaymentWebhookEvent(eventId, rawBody);
        webhookEventRepository.save(record);

        switch (event) {
            case "payment.captured", "order.paid" -> onCaptured(orderId, paymentId, amountPaise);
            case "payment.failed" -> onFailed(orderId);
            case "refund.processed" -> onRefundProcessed(paymentId, refundId);
            default -> log.debug("Webhook event {} ignored", event);
        }

        record.setProcessedAt(LocalDateTime.now());
    }

    private void onCaptured(String orderId, String paymentId, long amountPaise) {
        Payment payment = paymentRepository.findByGatewayOrderIdForUpdate(orderId).orElse(null);
        if (payment == null) {
            log.warn("Webhook for unknown order {}", orderId);
            return;
        }
        if (amountPaise != payment.getAmountPaise()) {
            log.error("Webhook amount mismatch for order {}: expected {} paise, got {}",
                    orderId, payment.getAmountPaise(), amountPaise);
            return;
        }
        markPaid(payment, paymentId);
    }

    private void onFailed(String orderId) {
        Payment payment = paymentRepository.findByGatewayOrderIdForUpdate(orderId).orElse(null);
        if (payment == null) {
            log.warn("Failure webhook for unknown order {}", orderId);
            return;
        }
        // A late "failed" event must never undo a payment that already succeeded.
        if (payment.getStatus() == PaymentStatus.CREATED || payment.getStatus() == PaymentStatus.PENDING) {
            payment.setStatus(PaymentStatus.FAILED);
        }
    }

    private void onRefundProcessed(String paymentId, String refundId) {
        Payment payment = paymentRepository.findByGatewayPaymentIdForUpdate(paymentId).orElse(null);
        if (payment == null || payment.getStatus() == PaymentStatus.REFUNDED) {
            return;
        }
        boolean paidTheBill = payment.getStatus() == PaymentStatus.PAID;
        payment.setStatus(PaymentStatus.REFUNDED);
        if (!refundId.isEmpty()) {
            payment.setGatewayRefundId(refundId);
        }
        eventPublisher.publishEvent(refundedEvent(payment, paidTheBill));
        log.info("Payment {} refunded via webhook", payment.getId());
    }

    // -------------------------------------------------------------------- refund

    @Transactional
    public PaymentResponse refund(Long paymentId) {
        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new PaymentException(HttpStatus.NOT_FOUND, "Payment not found"));

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            return PaymentResponse.from(payment); // idempotent
        }
        if (payment.getStatus() != PaymentStatus.PAID && payment.getStatus() != PaymentStatus.REFUND_REQUIRED) {
            throw new PaymentException(HttpStatus.CONFLICT, "Only paid payments can be refunded");
        }
        if (payment.getGatewayPaymentId() == null) {
            throw new PaymentException(HttpStatus.CONFLICT, "Payment has no gateway payment id");
        }

        boolean paidTheBill = payment.getStatus() == PaymentStatus.PAID;
        GatewayRefund refund = gateway.refund(
                payment.getGatewayPaymentId(), payment.getAmountPaise(), "refund_" + payment.getId());

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setGatewayRefundId(refund.refundId());
        eventPublisher.publishEvent(refundedEvent(payment, paidTheBill));

        log.info("Payment {} refunded: refund={} amountPaise={}",
                payment.getId(), refund.refundId(), payment.getAmountPaise());
        return PaymentResponse.from(payment);
    }

    // --------------------------------------------------------------------- reads

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long id, String username, boolean admin) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentException(HttpStatus.NOT_FOUND, "Payment not found"));
        assertCanAccess(payment.getTraderId(), username, admin);
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForBill(Long billId, String username, boolean admin) {
        PayableBill bill = billLookup.getPayableBill(billId);
        assertCanAccess(bill.traderId(), username, admin);
        return paymentRepository.findByBillIdOrderByIdDesc(billId).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    // ------------------------------------------------------------------- helpers

    private void markPaid(Payment payment, String gatewayPaymentId) {
        PaymentStatus status = payment.getStatus();
        if (status == PaymentStatus.PAID || status == PaymentStatus.REFUNDED
                || status == PaymentStatus.REFUND_REQUIRED) {
            return; // already settled: nothing to do
        }

        payment.setGatewayPaymentId(gatewayPaymentId);

        if (paymentRepository.existsByBillIdAndStatus(payment.getBillId(), PaymentStatus.PAID)) {
            // The customer paid twice (two orders). Keep the money trail, but do not settle the bill again.
            payment.setStatus(PaymentStatus.REFUND_REQUIRED);
            log.error("Duplicate payment {} for already paid bill {}: refund required",
                    gatewayPaymentId, payment.getBillId());
            return;
        }

        payment.setStatus(PaymentStatus.PAID);
        eventPublisher.publishEvent(new PaymentCompletedEvent(
                payment.getId(), payment.getBillId(), payment.getSellerId(), payment.getAmountPaise()));
        log.info("Payment {} marked PAID for bill {}", gatewayPaymentId, payment.getBillId());
    }

    /** Admins can act on any payment; everyone else only on their own. */
    private void assertCanAccess(Long ownerTraderId, String username, boolean admin) {
        if (admin) {
            return;
        }
        Long userId = userApi.findUserIdByUsername(username).orElse(null);
        if (userId == null || ownerTraderId == null || !ownerTraderId.equals(userId)) {
            throw new PaymentException(HttpStatus.FORBIDDEN, "You are not allowed to access this payment");
        }
    }

    private static PaymentRefundedEvent refundedEvent(Payment payment, boolean paidTheBill) {
        return new PaymentRefundedEvent(payment.getId(), payment.getBillId(), payment.getSellerId(),
                payment.getAmountPaise(), paidTheBill);
    }

    private InitiatePaymentResponse toInitiateResponse(Payment payment) {
        return new InitiatePaymentResponse(
                payment.getId(),
                payment.getGatewayOrderId(),
                payment.getAmountPaise(),
                payment.getCurrency(),
                props.keyId());
    }

    private static String text(JsonNode node) {
        return node.asText();
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}
