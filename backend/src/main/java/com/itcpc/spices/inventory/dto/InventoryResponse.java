package com.itcpc.spices.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.itcpc.spices.inventory.entity.LotStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryResponse {

    private Long lotId;

    private Long sellerId;

    private String productName;

    private String grade;

    private BigDecimal totalQuantity;

    private BigDecimal availableQuantity;

    private String warehouseLocation;

    private LotStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}