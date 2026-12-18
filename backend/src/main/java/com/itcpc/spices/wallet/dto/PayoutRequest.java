package com.itcpc.spices.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PayoutRequest(
        @NotNull @Positive Long amountPaise,
        /** Bank transfer reference (UTR). Recording the same reference twice is ignored, so a double click is safe. */
        @NotBlank @Size(max = 80) String reference,
        @Size(max = 200) String note
) {}
