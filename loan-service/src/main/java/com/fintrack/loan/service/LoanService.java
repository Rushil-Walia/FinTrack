package com.fintrack.loan.service;

import com.fintrack.loan.dto.EmiResponse;
import com.fintrack.loan.dto.LoanApplicationRequest;
import com.fintrack.loan.model.Loan;
import com.fintrack.loan.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    @Autowired
    private LoanRepository loanRepository;

    @Transactional(readOnly = true)
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Loan getLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Loan> getLoansByCustomerId(Long customerId) {
        return loanRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Loan applyForLoan(LoanApplicationRequest request) {
        double emi = calculateMonthlyInstallment(
                request.getLoanAmount(), request.getInterestRate(), request.getTenureMonths());

        Loan loan = Loan.builder()
                .customerId(request.getCustomerId())
                .loanAmount(request.getLoanAmount())
                .interestRate(request.getInterestRate())
                .tenureMonths(request.getTenureMonths())
                .monthlyInstallment(emi)
                .loanType(request.getLoanType())
                .status("ACTIVE")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(request.getTenureMonths()))
                .createdDate(LocalDate.now())
                .build();

        Loan saved = loanRepository.save(loan);
        log.info("Loan approved for customer {} — amount: {}, EMI: {}, tenure: {} months",
                saved.getCustomerId(), saved.getLoanAmount(), saved.getMonthlyInstallment(), saved.getTenureMonths());
        return saved;
    }

    /**
     * EMI calculation — mirrors PL/SQL CalculateMonthlyInstallment function.
     * Formula: EMI = P * r * (1+r)^n / ((1+r)^n - 1)
     */
    public double calculateMonthlyInstallment(double principal, double annualRate, int tenureMonths) {
        double monthlyRate = annualRate / 100 / 12;
        if (monthlyRate == 0) {
            return Math.round(principal / tenureMonths * 100.0) / 100.0;
        }
        double emi = principal * (monthlyRate * Math.pow(1 + monthlyRate, tenureMonths))
                / (Math.pow(1 + monthlyRate, tenureMonths) - 1);
        return Math.round(emi * 100.0) / 100.0;
    }

    public EmiResponse calculateEmi(double loanAmount, double interestRate, int tenureMonths) {
        double emi = calculateMonthlyInstallment(loanAmount, interestRate, tenureMonths);
        double totalPayment = emi * tenureMonths;
        double totalInterest = totalPayment - loanAmount;

        return EmiResponse.builder()
                .loanAmount(loanAmount)
                .interestRate(interestRate)
                .tenureMonths(tenureMonths)
                .monthlyInstallment(emi)
                .totalPayment(Math.round(totalPayment * 100.0) / 100.0)
                .totalInterest(Math.round(totalInterest * 100.0) / 100.0)
                .build();
    }

    @Transactional(readOnly = true)
    public List<Loan> getLoansDueSoon() {
        LocalDate today = LocalDate.now();
        return loanRepository.findLoansDueSoon(today, today.plusDays(30));
    }

    @Transactional
    public int applySeniorDiscount(Long customerId) {
        int updated = loanRepository.applySeniorCitizenDiscount(customerId);
        log.info("Applied senior citizen discount for customer {} ({} loans updated)", customerId, updated);
        return updated;
    }
}
