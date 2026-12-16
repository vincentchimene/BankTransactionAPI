package com.vee.bank.dto.response;

import com.vee.bank.enums.NetworkProvider;
import com.vee.bank.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AirtimeResponse(
        Long id,
        TransactionType transactionType,
        String sourceAccountNumber,
        NetworkProvider networkProvider,  // airtime-specific
        String phoneNumber,               // airtime-specific
        BigDecimal originalAmount,
        BigDecimal discountPercent,
        BigDecimal discountAmount,
        BigDecimal chargedAmount,
        LocalDateTime createdAt
) {
}
