package com.vee.bank.dto.response;

import com.vee.bank.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        TransactionType transactionType,
        String sourceAccountNumber,
        String destinationAccountNumber,  // transfer-specific
        BigDecimal originalAmount,
        BigDecimal discountPercent,
        BigDecimal discountAmount,
        BigDecimal chargedAmount,
        LocalDateTime createdAt

) {
}
