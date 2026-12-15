package com.vee.bank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"customer", "transfers", "airtimePurchases"})
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @NotBlank
    @Pattern(regexp = "\\d{10}", message = "Account number must contain exactly 10 digits (NUBAN)")
    @Column(nullable = false, unique = true, length = 10, updatable = false)
    private String accountNumber;

    @NotBlank
    @Column(nullable = false, length = 50)
    private String accountName;

    @Builder.Default
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Builder.Default
    @OneToMany(mappedBy = "sourceAccount", fetch = FetchType.LAZY)
    private List<Transfer> transfers = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "sourceAccount", fetch = FetchType.LAZY)
    private List<AirtimePurchase> airtimePurchases = new ArrayList<>();
}
