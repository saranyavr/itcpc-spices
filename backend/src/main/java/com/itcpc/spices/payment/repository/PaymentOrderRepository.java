package com.itcpc.spices.payment.repository;
import com.itcpc.spices.payment.entity.PaymentOrder; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder,Long>{ Optional<PaymentOrder> findByRazorpayOrderId(String id); Optional<PaymentOrder> findByRazorpayQrId(String id); }
