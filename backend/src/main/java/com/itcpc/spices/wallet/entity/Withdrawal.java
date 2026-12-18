package com.itcpc.spices.wallet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** A seller's cash-out request. Created and paid out automatically, no admin approval. */
@Entity
@Table(name = "withdrawal")
public class Withdrawal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seller_id", nullable = false, updatable = false)
    private Long sellerId;

    @Column(name = "amount_paise", nullable = false, updatable = false)
    private long amountPaise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WithdrawalStatus status = WithdrawalStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, updatable = false)
    private PayoutMethod method;

    /** Masked snapshot of where the money was sent, e.g. "A/c ****1234 (HDFC0001234)". */
    @Column(nullable = false, length = 80, updatable = false)
    private String destination;

    @Column(name = "gateway_payout_id", length = 60)
    private String gatewayPayoutId;

    @Column(length = 60)
    private String utr;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Withdrawal() {}

    public Withdrawal(Long sellerId, long amountPaise, PayoutMethod method, String destination) {
        this.sellerId = sellerId;
        this.amountPaise = amountPaise;
        this.method = method;
        this.destination = destination;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getSellerId() { return sellerId; }
    public long getAmountPaise() { return amountPaise; }
    public WithdrawalStatus getStatus() { return status; }
    public void setStatus(WithdrawalStatus status) { this.status = status; }
    public PayoutMethod getMethod() { return method; }
    public String getDestination() { return destination; }
    public String getGatewayPayoutId() { return gatewayPayoutId; }
    public void setGatewayPayoutId(String gatewayPayoutId) { this.gatewayPayoutId = gatewayPayoutId; }
    public String getUtr() { return utr; }
    public void setUtr(String utr) { this.utr = utr; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
