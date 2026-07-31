package com.fintrack.loan.repository;

import com.fintrack.loan.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByCustomerId(Long customerId);

    List<Loan> findByStatus(String status);

    List<Loan> findByLoanType(String loanType);

    // Loans due within 30 days — mirrors PL/SQL Exercise 1 Scenario 3
    @Query("SELECT l FROM Loan l WHERE l.endDate BETWEEN :today AND :thirtyDaysLater AND l.status = 'ACTIVE'")
    List<Loan> findLoansDueSoon(@Param("today") LocalDate today, @Param("thirtyDaysLater") LocalDate thirtyDaysLater);

    // Discount interest for senior citizens — mirrors PL/SQL Exercise 1 Scenario 1
    @Modifying
    @Query("UPDATE Loan l SET l.interestRate = l.interestRate - 1 WHERE l.customerId = :customerId AND l.status = 'ACTIVE'")
    int applySeniorCitizenDiscount(@Param("customerId") Long customerId);
}
