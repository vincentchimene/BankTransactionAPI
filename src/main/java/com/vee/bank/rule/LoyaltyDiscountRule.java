package com.vee.bank.rule;

import com.vee.bank.entity.Account;
import com.vee.bank.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


@Component
public class LoyaltyDiscountRule implements DiscountRule {

    private static final long MIN_TENURE_YEARS = 4L;
    private static final BigDecimal RATE = new BigDecimal("0.10");
    private static final int MAX_DISCOUNTED_TX_PER_MONTH = 3;

    @Override
    public boolean isApplicable(Account account, BigDecimal amount, TransactionType transactionType, long monthlyTxCount) {
        if (!TransactionType.TRANSFER.equals(transactionType)) {
            return false;
        }
        long yearsAsCustomer = ChronoUnit.YEARS.between(
                account.getCustomer().getJoinedDate(), LocalDate.now());

        return yearsAsCustomer > MIN_TENURE_YEARS
                && monthlyTxCount < MAX_DISCOUNTED_TX_PER_MONTH;
    }

    @Override
    public BigDecimal discountRate(){
        return RATE;
    }

}
