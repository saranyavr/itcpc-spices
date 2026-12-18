package com.itcpc.spices.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** BANK needs accountNumber + ifsc. UPI needs upiId. The service checks the right fields per method. */
public record PayoutAccountRequest(
        @NotNull String method,
        @NotBlank @Size(max = 120) String accountHolder,
        @Size(max = 30) String accountNumber,
        @Size(max = 15) String ifsc,
        @Size(max = 80) String upiId
) {}
