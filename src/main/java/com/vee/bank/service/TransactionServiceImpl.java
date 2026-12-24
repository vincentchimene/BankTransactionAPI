package com.vee.bank.service;


import com.vee.bank.dto.request.BuyAirtimeRequest;
import com.vee.bank.dto.request.DoTransferRequest;
import com.vee.bank.dto.response.AirtimeResponse;
import com.vee.bank.dto.response.TransactionResponse;
import com.vee.bank.dto.response.TransferResponse;
import com.vee.bank.entity.Account;
import com.vee.bank.entity.AirtimePurchase;
import com.vee.bank.entity.Transfer;
import com.vee.bank.enums.NetworkProvider;
import com.vee.bank.enums.TransactionType;
import com.vee.bank.exception.InsufficientFundsException;
import com.vee.bank.exception.ResourceNotFoundException;
import com.vee.bank.repository.AccountRepository;
import com.vee.bank.repository.AirtimePurchaseRepository;
import com.vee.bank.repository.TransferRepository;
import com.vee.bank.rule.DiscountEngine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransferRepository transferRepository;
    private final AirtimePurchaseRepository airtimePurchaseRepository;
    private final AccountRepository accountRepository;
    private final DiscountEngine discountEngine;

    public TransactionServiceImpl(TransferRepository transferRepository,
                                  AirtimePurchaseRepository airtimePurchaseRepository,
                                  AccountRepository accountRepository,
                                  DiscountEngine discountEngine) {
        this.transferRepository = transferRepository;
        this.airtimePurchaseRepository = airtimePurchaseRepository;
        this.accountRepository = accountRepository;
        this.discountEngine = discountEngine;
    }

    @Override
    @Transactional
    public TransferResponse transfer(DoTransferRequest request) {
        Account source = findAccount(request.sourceAccountNumber());
        Account destination = findAccount(request.destinationAccountNumber());

        BigDecimal originalAmount = request.amount();
        long monthlyTxCount = monthlyTransactionCount(source);
        BigDecimal rate = discountEngine.bestRate(source, originalAmount, TransactionType.TRANSFER, monthlyTxCount);
        BigDecimal discountAmount = originalAmount.multiply(rate)
                .setScale(4, RoundingMode.HALF_UP);
        BigDecimal chargedAmount = originalAmount.subtract(discountAmount)
                .setScale(4, RoundingMode.HALF_UP);

        if (source.getBalance().compareTo(chargedAmount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Balance: " + source.getBalance()
                            + ", Required: " + chargedAmount);
        }

        source.setBalance(source.getBalance().subtract(chargedAmount));
        destination.setBalance(destination.getBalance().add(chargedAmount));
        accountRepository.save(source);
        accountRepository.save(destination);

        Transfer transfer = Transfer.builder()
                .sourceAccount(source)
                .destinationAccountNumber(request.destinationAccountNumber())
                .originalAmount(originalAmount)
                .discountPercent(rate)
                .discountAmount(discountAmount)
                .chargedAmount(chargedAmount)
                .createdAt(LocalDateTime.now())
                .build();

        return toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional
    public AirtimeResponse buyAirtime(BuyAirtimeRequest request) {

        Account source = findAccount(request.sourceAccountNumber());
        BigDecimal originalAmount = request.amount();
        long monthlyTxCount = monthlyTransactionCount(source);
        BigDecimal rate = discountEngine.bestRate(source, originalAmount, TransactionType.AIRTIME, monthlyTxCount);
        BigDecimal chargedAmount = originalAmount; // rate is always 0 for airtime

        if (source.getBalance().compareTo(chargedAmount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Balance: " + source.getBalance()
                            + ", Required: " + chargedAmount);
        }

        source.setBalance(source.getBalance().subtract(chargedAmount));
        accountRepository.save(source);

        AirtimePurchase purchase = AirtimePurchase.builder()
                .sourceAccount(source)
                .networkProvider(request.networkProvider())
                .phoneNumber(request.phoneNumber())
                .originalAmount(originalAmount)
                .discountPercent(rate)
                .discountAmount(BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP)) // rate is always 0 for airtime
                .chargedAmount(chargedAmount)
                .createdAt(LocalDateTime.now())
                .build();

        return toAirtimeResponse(airtimePurchaseRepository.save(purchase));

    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getHistory(String accountNumber) {
        Account account = findAccount(accountNumber);
        List<TransactionResponse> history = new ArrayList<>();
        transferRepository.findBySourceAccount(account)
                .forEach(transfer -> history.add(toTransactionResponse(transfer)));
        airtimePurchaseRepository.findBySourceAccount(account)
                .forEach(purchase -> history.add(toTransactionResponse(purchase)));
        history.sort(Comparator.comparing(TransactionResponse::createdAt).reversed());
        return history;

    }

    // Helper methods

    private Account findAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with account number: " + accountNumber));
    }

    private long monthlyTransactionCount(Account account) {
        LocalDate today = LocalDate.now();
        LocalDateTime from = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime to = today.plusMonths(1).withDayOfMonth(1).atStartOfDay();

        long transfers = transferRepository.countByAccountAndPeriod(account, from, to);
        long airtimePurchases = airtimePurchaseRepository.findBySourceAccount(account).stream()
                .filter(purchase -> purchase.getCreatedAt() != null
                        && !purchase.getCreatedAt().isBefore(from)
                        && purchase.getCreatedAt().isBefore(to))
                .count();
        return transfers + airtimePurchases;
    }

    private TransferResponse toTransferResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getTransactionType(),
                transfer.getSourceAccount().getAccountNumber(),
                transfer.getDestinationAccountNumber(),
                transfer.getOriginalAmount(),
                transfer.getDiscountPercent(),
                transfer.getDiscountAmount(),
                transfer.getChargedAmount(),
                transfer.getCreatedAt()
        );
    }

    private AirtimeResponse toAirtimeResponse(AirtimePurchase purchase) {
        return new AirtimeResponse(
                purchase.getId(),
                purchase.getTransactionType(),
                purchase.getSourceAccount().getAccountNumber(),
                purchase.getNetworkProvider(),
                purchase.getPhoneNumber(),
                purchase.getOriginalAmount(),
                purchase.getDiscountPercent(),
                purchase.getDiscountAmount(),
                purchase.getChargedAmount(),
                purchase.getCreatedAt()
        );
    }

    private TransactionResponse toTransactionResponse(Transfer transfer) {
        return new TransactionResponse(
                transfer.getId(),
                transfer.getTransactionType(),
                transfer.getSourceAccount().getAccountNumber(),
                transfer.getDestinationAccountNumber(),
                null,
                null,
                transfer.getOriginalAmount(),
                transfer.getDiscountPercent(),
                transfer.getDiscountAmount(),
                transfer.getChargedAmount(),
                transfer.getCreatedAt()
        );
    }

    private TransactionResponse toTransactionResponse(AirtimePurchase purchase) {
        return new TransactionResponse(
                purchase.getId(),
                purchase.getTransactionType(),
                purchase.getSourceAccount().getAccountNumber(),
                null,
                purchase.getNetworkProvider(),
                purchase.getPhoneNumber(),
                purchase.getOriginalAmount(),
                purchase.getDiscountPercent(),
                purchase.getDiscountAmount(),
                purchase.getChargedAmount(),
                purchase.getCreatedAt()
        );
    }
}
