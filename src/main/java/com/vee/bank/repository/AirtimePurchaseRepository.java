package com.vee.bank.repository;

import com.vee.bank.entity.Account;
import com.vee.bank.entity.AirtimePurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AirtimePurchaseRepository extends JpaRepository<AirtimePurchase, Long> {
    @Query("""
            SELECT a
            FROM AirtimePurchase a
            WHERE a.sourceAccount = :account
            ORDER BY a.createdAt DESC
          """)
    List<AirtimePurchase> findBySourceAccount(@Param("account") Account account);

    @Query("""
            SELECT COUNT(a)
            FROM AirtimePurchase a
            WHERE a.sourceAccount = :account
                AND a.createdAt >= :from
                AND a.createdAt < :to
          """)
    long countBySourceAndPeriod(@Param("account") Account account,
                                @Param("from")LocalDateTime from,
                                @Param("to") LocalDateTime to);
}
