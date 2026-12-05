package com.itcpc.spices.billing.dto;

import com.itcpc.spices.billing.entity.BillStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateBillStatusRequest(@NotNull BillStatus status) {
}
