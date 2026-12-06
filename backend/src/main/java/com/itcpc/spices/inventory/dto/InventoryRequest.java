package com.itcpc.spices.inventory.dto;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryRequest {

    private Long sellerId;

    private String productName;

    private String grade;

    private BigDecimal totalQuantity;

    private String warehouseLocation;
}
