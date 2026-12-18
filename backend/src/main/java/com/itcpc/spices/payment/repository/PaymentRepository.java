package com.itcpc.spices.payment.repository;

import com.itcpc.spices.payment.entity.Payment;
import com.itcpc.spices.payment.entity.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    boolean existsByBillIdAndStatus(Long billId, PaymentStatus status);

    Optional<Payment> findFirstByBillIdAndStatusInOrderByIdDesc(Long billId, Collection<PaymentStatus> statuses);

    List<Payment> findByBillIdOrderByIdDesc(Long billId);

    // Row locks: verify() and the webhook can arrive at the same moment for the same payment.
    // Locking makes the second one wait, then see PAID, so the bill is settled exactly once.

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.gatewayOrderId = :orderId")
    Optional<Payment> findByGatewayOrderIdForUpdate(@Param("orderId") String orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.gatewayPaymentId = :paymentId")
    Optional<Payment> findByGatewayPaymentIdForUpdate(@Param("paymentId") String paymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") Long id);
}
