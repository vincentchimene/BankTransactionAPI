package com.vee.bank.dto.request;

import com.vee.bank.enums.NetworkProvider;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BuyAirtimeRequest(

        @NotBlank(message = "Source account number is required")
        String sourceAccountNumber,

        @NotNull(message = "Network provider is required")
        NetworkProvider networkProvider,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Phone number is required")
        String phoneNumber
) {
}
