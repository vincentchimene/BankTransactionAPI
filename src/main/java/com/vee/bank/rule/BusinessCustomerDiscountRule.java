package com.vee.bank.rule;

import com.vee.bank.entity.Account;
import com.vee.bank.enums.CustomerType;
import com.vee.bank.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BusinessCustomerDiscountRule implements DiscountRule {

    private static final BigDecimal AMOUNT_THRESHHOLD = new BigDecimal("150000");
    private static final BigDecimal RATE = new BigDecimal("0.27");
    private static final int MIN_PRIOR_TX = 3;

    @Override
    public boolean isApplicable(Account account, BigDecimal amount, TransactionType transactionType, long monthlyTxCount){
        return CustomerType.BUSINESS.equals(account.getCustomer().getCustomerType())
                && TransactionType.TRANSFER.equals(transactionType)
                && amount.compareTo(AMOUNT_THRESHHOLD) > 0
                && monthlyTxCount >= MIN_PRIOR_TX;
    }

    @Override
    public BigDecimal discountRate() {
        return RATE;
    }
}