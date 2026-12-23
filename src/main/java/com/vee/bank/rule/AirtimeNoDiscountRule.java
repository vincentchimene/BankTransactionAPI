package com.vee.bank.rule;

import com.vee.bank.entity.Account;
import com.vee.bank.enums.TransactionType;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class AirtimeNoDiscountRule implements DiscountRule{

    private static final BigDecimal RATE = BigDecimal.ZERO;

    @Override
    public boolean isApplicable(Account account, BigDecimal amount, TransactionType transactionType, long monthlyTxCount){
        return TransactionType.AIRTIME.equals(transactionType);
    }

    @Override
    public BigDecimal discountRate(){
        return RATE;
    }
}
