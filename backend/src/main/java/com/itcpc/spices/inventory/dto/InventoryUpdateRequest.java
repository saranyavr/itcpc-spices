package com.itcpc.spices.inventory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryUpdateRequest {

    private String productName;

    private String grade;

    private String warehouseLocation;
}