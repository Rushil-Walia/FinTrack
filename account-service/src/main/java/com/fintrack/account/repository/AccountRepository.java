package com.fintrack.account.repository;

import com.fintrack.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByCustomerId(Long customerId);

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByAccountType(String accountType);

    List<Account> findByStatus(String status);

    // HQL: Total balance for a customer — mirrors PL/SQL GetTotalBalance
    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM Account a WHERE a.customerId = :customerId")
    Double getTotalBalanceByCustomerId(@Param("customerId") Long customerId);

    // Monthly interest for savings accounts — mirrors PL/SQL ProcessMonthlyInterest
    @Modifying
    @Query("UPDATE Account a SET a.balance = a.balance * 1.01 WHERE a.accountType = 'SAVINGS' AND a.status = 'ACTIVE'")
    int processMonthlyInterest();

    // Annual fee deduction — mirrors PL/SQL cursor exercise
    @Modifying
    @Query("UPDATE Account a SET a.balance = a.balance - 50 WHERE a.status = 'ACTIVE'")
    int applyAnnualFee();
}
