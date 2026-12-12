package com.itcpc.spices.payment.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="wallet_transaction") @Getter @Setter @NoArgsConstructor
public class WalletTransaction {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="seller_id",nullable=false) private Long sellerId;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal amount;
 @Column(nullable=false,length=20) private String type;
 @Column(name="source_reference",nullable=false,unique=true,length=120) private String sourceReference;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
}
