package com.vee.bank.rule;

import com.vee.bank.entity.Account;
import com.vee.bank.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DiscountEngine {

    private final List<DiscountRule> rules;
    public DiscountEngine(List<DiscountRule> rules){
        this.rules = rules;
    }

    public BigDecimal bestRate(Account account, BigDecimal amount, TransactionType transactionType, long monthlyTxCount){
        return rules.stream()
                .filter(rule -> rule.isApplicable(account, amount, transactionType, monthlyTxCount))
                .map(DiscountRule::discountRate)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

    }
}
