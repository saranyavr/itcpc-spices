package com.itcpc.spices.wallet.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WithdrawRequest(@NotNull @Positive Long amountPaise) {}
