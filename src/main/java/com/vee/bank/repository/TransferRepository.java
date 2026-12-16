package com.vee.bank.repository;

import com.vee.bank.entity.Account;
import com.vee.bank.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {

    List<Transfer> findBySourceAccountOrderByCreatedAtDesc(Account account);

    @Query("""
            SELECT COUNT(t)
            FROM Transfer t
            WHERE t.sourceAccount = :account
            AND t.createdAt >= :from
            AND t.createdAt < :to
          """)
    long countByAccountAndPeriod(@Param("account") Account account,
                                 @Param("from") LocalDateTime from,
                                 @Param("to") LocalDateTime to);
}
