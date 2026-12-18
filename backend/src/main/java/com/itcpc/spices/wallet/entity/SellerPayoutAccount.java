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

/** Bank account or UPI id where a seller receives withdrawals. One per seller. */
@Entity
@Table(name = "seller_payout_account")
public class SellerPayoutAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seller_id", nullable = false, unique = true)
    private Long sellerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PayoutMethod method;

    @Column(name = "account_holder", nullable = false, length = 120)
    private String accountHolder;

    @Column(name = "account_number", length = 30)
    private String accountNumber;

    @Column(length = 15)
    private String ifsc;

    @Column(name = "upi_id", length = 80)
    private String upiId;

    @Column(name = "gateway_contact_id", length = 60)
    private String gatewayContactId;

    @Column(name = "gateway_fund_account_id", length = 60)
    private String gatewayFundAccountId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected SellerPayoutAccount() {}

    public SellerPayoutAccount(Long sellerId) {
        this.sellerId = sellerId;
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

    /** What the seller sees and what the withdrawal row keeps: never the full account number. */
    public String maskedDestination() {
        if (method == PayoutMethod.UPI) {
            String id = upiId == null ? "" : upiId;
            int at = id.indexOf('@');
            if (at <= 0) {
                return "UPI";
            }
            return id.substring(0, Math.min(2, at)) + "***" + id.substring(at);
        }
        String number = accountNumber == null ? "" : accountNumber;
        String last4 = number.length() <= 4 ? number : number.substring(number.length() - 4);
        return "A/c ****" + last4 + (ifsc == null || ifsc.isBlank() ? "" : " (" + ifsc + ")");
    }

    public Long getId() { return id; }
    public Long getSellerId() { return sellerId; }
    public PayoutMethod getMethod() { return method; }
    public void setMethod(PayoutMethod method) { this.method = method; }
    public String getAccountHolder() { return accountHolder; }
    public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
    public String getGatewayContactId() { return gatewayContactId; }
    public void setGatewayContactId(String gatewayContactId) { this.gatewayContactId = gatewayContactId; }
    public String getGatewayFundAccountId() { return gatewayFundAccountId; }
    public void setGatewayFundAccountId(String gatewayFundAccountId) { this.gatewayFundAccountId = gatewayFundAccountId; }
}
