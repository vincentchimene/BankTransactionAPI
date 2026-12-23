package com.vee.bank.entity;

import com.vee.bank.enums.AuditStatus;
import com.vee.bank.enums.NetworkProvider;
import com.vee.bank.enums.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "sourceAccountNumber")
@Entity
@Table(name = "airtime_purchases")
public class AirtimePurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType = TransactionType.AIRTIME;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_account_id", nullable = false)
    private Account sourceAccount;

    @NotBlank
    @Pattern(regexp = "\\d{11}", message = "Phone number must be exactly 11 digits")
    @Column(nullable = false, length = 11)
    private String phoneNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NetworkProvider networkProvider;

    @NotNull
    @DecimalMin(value = "0.01", message = "Airtime amount must be greater than zero")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal originalAmount;

    @Builder.Default
    @NotNull
    @DecimalMin(value = "0.0000")
    @DecimalMax(value = "1.0000")
    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal chargedAmount;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditStatus status;
}
