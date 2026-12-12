package com.itcpc.spices.payment.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.LocalDateTime;
@Entity @Table(name="seller_wallet") @Getter @Setter @NoArgsConstructor
public class SellerWallet { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="seller_id",nullable=false,unique=true) private Long sellerId; @Column(name="available_balance",nullable=false,precision=14,scale=2) private BigDecimal availableBalance=BigDecimal.ZERO; @Column(name="updated_at") private LocalDateTime updatedAt=LocalDateTime.now(); }
