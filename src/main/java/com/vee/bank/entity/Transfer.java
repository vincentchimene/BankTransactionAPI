package com.vee.bank.entity;

import com.vee.bank.enums.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType = TransactionType.TRANSFER;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_account_id", nullable = false)
    private Account sourceAccount;

    @NotBlank
    @Pattern(
            regexp = "\\d{10}",
            message = "Destination account number must contain exactly 10 digits"
    )
    @Column(nullable = false, length = 10)
    private String destinationAccountNumber;

    @NotNull
    @DecimalMin(value = "0.01", message = "Transfer amount must be greater than zero")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal originalAmount;

    @NotNull
    @DecimalMin(value = "0.0000")
    @DecimalMax(value = "1.0000")
    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal chargedAmount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Transfer() {
    }
}