package com.vee.bank.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DoTransferRequest(
        @NotBlank(message = "Source account number is required")
        String sourceAccount,

        @NotBlank(message = "Destination account number is required")
        String destinationAccount,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount
) {
}
