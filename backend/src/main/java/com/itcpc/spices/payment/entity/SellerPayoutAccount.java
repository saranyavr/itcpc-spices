package com.itcpc.spices.payment.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="seller_payout_account") @Getter @Setter @NoArgsConstructor
public class SellerPayoutAccount {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="seller_id",nullable=false,unique=true) private Long sellerId;
 @Column(name="razorpay_contact_id",nullable=false,length=80) private String contactId;
 @Column(name="razorpay_fund_account_id",nullable=false,length=80) private String fundAccountId;
 @Column(name="account_type",nullable=false,length=10) private String accountType;
 @Column(name="account_mask",length=40) private String accountMask;
 @Column(nullable=false) private boolean verified=false;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
}
