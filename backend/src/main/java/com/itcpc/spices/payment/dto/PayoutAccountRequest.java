package com.itcpc.spices.payment.dto;
import jakarta.validation.constraints.*;
public record PayoutAccountRequest(@NotBlank String name,@Email String email,@NotBlank String contactNumber,@NotBlank String accountNumber,@NotBlank String ifsc){}
