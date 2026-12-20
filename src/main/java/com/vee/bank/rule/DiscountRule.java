package com.vee.bank.rule;

import com.vee.bank.entity.Account;
import com.vee.bank.enums.TransactionType;

import java.math.BigDecimal;

public interface DiscountRule {
    boolean isApplicable(Account account, BigDecimal amount, TransactionType transactionType, long monthlyTxCount);

    BigDecimal discountRate();
}
