package com.itcpc.spices.wallet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Append-only ledger line. Never updated or deleted: corrections are new lines. */
@Entity
@Table(name = "wallet_transaction")
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "wallet_id", nullable = false)
    private Long walletId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WalletTransactionType type;

    /** Positive = money in, negative = money out. */
    @Column(name = "amount_paise", nullable = false)
    private long amountPaise;

    @Column(name = "balance_after_paise", nullable = false)
    private long balanceAfterPaise;

    /** Unique per business event (e.g. PAYMENT:42). This is what makes crediting idempotent. */
    @Column(name = "reference_key", nullable = false, unique = true, length = 100)
    private String referenceKey;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected WalletTransaction() {}

    public WalletTransaction(Long walletId, WalletTransactionType type, long amountPaise,
                             long balanceAfterPaise, String referenceKey, Long paymentId, String description) {
        this.walletId = walletId;
        this.type = type;
        this.amountPaise = amountPaise;
        this.balanceAfterPaise = balanceAfterPaise;
        this.referenceKey = referenceKey;
        this.paymentId = paymentId;
        this.description = description;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getWalletId() { return walletId; }
    public WalletTransactionType getType() { return type; }
    public long getAmountPaise() { return amountPaise; }
    public long getBalanceAfterPaise() { return balanceAfterPaise; }
    public String getReferenceKey() { return referenceKey; }
    public Long getPaymentId() { return paymentId; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
