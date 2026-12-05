
package com.itcpc.spices.inventory.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory_lot")
@Getter
@Setter
@NoArgsConstructor
public class InventoryLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lotId;

    private Long sellerId;

    private String productName;

    private String grade;

    @Column(precision = 12, scale = 3)
    private BigDecimal totalQuantity;

    @Column(precision = 12, scale = 3)
    private BigDecimal availableQuantity;

    private String warehouseLocation;

    @Enumerated(EnumType.STRING)
    private LotStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = LotStatus.AVAILABLE;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
