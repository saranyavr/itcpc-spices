package com.itcpc.spices.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="payment_order") @Getter @Setter @NoArgsConstructor
public class PaymentOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="bill_id",nullable=false) private Long billId;
 @Column(name="buyer_id",nullable=false) private Long buyerId;
 @Column(name="seller_id",nullable=false) private Long sellerId;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal amount;
 @Column(name="razorpay_order_id",nullable=false,unique=true,length=80) private String razorpayOrderId;
 @Column(name="razorpay_payment_id",unique=true,length=80) private String razorpayPaymentId;
 @Column(name="razorpay_qr_id",unique=true,length=80) private String razorpayQrId;
 @Column(nullable=false,length=20) private String status="CREATED";
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt=LocalDateTime.now();
 @PreUpdate void touch(){updatedAt=LocalDateTime.now();}
}
