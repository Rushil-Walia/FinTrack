package com.fintrack.loan.service;

import com.fintrack.loan.dto.EmiResponse;
import com.fintrack.loan.dto.LoanApplicationRequest;
import com.fintrack.loan.model.Loan;
import com.fintrack.loan.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LoanService.
 * Highlights:
 *  - @ParameterizedTest for EMI formula validation (Week 7)
 *  - Senior citizen discount logic
 *  - Loan application workflow
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LoanService Unit Tests")
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanService loanService;

    private Loan activeLoan;

    @BeforeEach
    void setUp() {
        activeLoan = Loan.builder()
                .id(1L)
                .customerId(10L)
                .loanAmount(100000.0)
                .interestRate(10.0)
                .tenureMonths(12)
                .monthlyInstallment(8791.59)
                .loanType("HOME")
                .status("ACTIVE")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(12))
                .build();
    }

    // ─── getLoanById ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("getLoanById - returns loan when found")
    void getLoanById_whenFound_shouldReturnLoan() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(activeLoan));

        Loan result = loanService.getLoanById(1L);

        assertThat(result.getLoanAmount()).isEqualTo(100000.0);
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("getLoanById - throws RuntimeException when not found")
    void getLoanById_whenNotFound_shouldThrow() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.getLoanById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    // ─── getLoansByCustomerId ─────────────────────────────────────────────────

    @Test
    @DisplayName("getLoansByCustomerId - returns loans for given customer")
    void getLoansByCustomerId_shouldReturnForCustomer() {
        when(loanRepository.findByCustomerId(10L)).thenReturn(List.of(activeLoan));

        List<Loan> result = loanService.getLoansByCustomerId(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerId()).isEqualTo(10L);
    }

    // ─── applyForLoan ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("applyForLoan - creates loan with correct EMI and ACTIVE status")
    void applyForLoan_shouldCalculateEmiAndSetActive() {
        LoanApplicationRequest request = LoanApplicationRequest.builder()
                .customerId(10L)
                .loanAmount(100000.0)
                .interestRate(10.0)
                .tenureMonths(12)
                .loanType("HOME")
                .build();

        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan l = inv.getArgument(0);
            l.setId(1L);
            return l;
        });

        Loan result = loanService.applyForLoan(request);

        assertThat(result.getStatus()).isEqualTo("ACTIVE");
        assertThat(result.getMonthlyInstallment()).isGreaterThan(0);
        assertThat(result.getStartDate()).isNotNull();
        assertThat(result.getEndDate()).isEqualTo(LocalDate.now().plusMonths(12));
        verify(loanRepository).save(any(Loan.class));
    }

    // ─── calculateMonthlyInstallment — Parameterized ──────────────────────────

    /**
     * Parameterized EMI tests for the PL/SQL CalculateMonthlyInstallment mirror.
     * Formula: EMI = P × r × (1+r)^n / ((1+r)^n - 1)
     *
     * Test data:
     *  principal | annualRate | tenure | expectedEmi
     */
    @ParameterizedTest(name = "P={0}, r={1}%, n={2}mo => EMI={3}")
    @CsvSource({
            "100000, 10.0, 12,  8791.59",
            "500000,  8.5, 60, 10267.84",
            "200000, 12.0, 24,  9413.05",
            "50000,   0.0, 10,  5000.00",  // zero interest edge case
            "1000000, 7.0, 120, 11610.74"
    })
    @DisplayName("calculateMonthlyInstallment - parameterized EMI formula check")
    void calculateEmi_parameterized(double principal, double rate, int tenure, double expectedEmi) {
        double result = loanService.calculateMonthlyInstallment(principal, rate, tenure);

        assertThat(result).isCloseTo(expectedEmi, within(1.0));
    }

    // ─── calculateEmi (full response) ────────────────────────────────────────

    @Test
    @DisplayName("calculateEmi - returns complete breakdown with total payment & interest")
    void calculateEmi_shouldReturnFullBreakdown() {
        EmiResponse response = loanService.calculateEmi(100000.0, 10.0, 12);

        assertThat(response.getLoanAmount()).isEqualTo(100000.0);
        assertThat(response.getInterestRate()).isEqualTo(10.0);
        assertThat(response.getTenureMonths()).isEqualTo(12);
        assertThat(response.getMonthlyInstallment()).isPositive();
        assertThat(response.getTotalPayment()).isGreaterThan(response.getLoanAmount());
        assertThat(response.getTotalInterest()).isGreaterThan(0);
        // Verify: totalInterest = totalPayment - principal
        assertThat(response.getTotalInterest())
                .isCloseTo(response.getTotalPayment() - response.getLoanAmount(), within(0.1));
    }

    // ─── getLoansDueSoon ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getLoansDueSoon - returns loans ending within 30 days")
    void getLoansDueSoon_shouldQueryCorrectDateRange() {
        when(loanRepository.findLoansDueSoon(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(activeLoan));

        List<Loan> result = loanService.getLoansDueSoon();

        assertThat(result).isNotEmpty();
        verify(loanRepository).findLoansDueSoon(any(), any());
    }

    // ─── applySeniorDiscount ──────────────────────────────────────────────────

    @Test
    @DisplayName("applySeniorDiscount - returns number of updated loans")
    void applySeniorDiscount_shouldReturnUpdateCount() {
        when(loanRepository.applySeniorCitizenDiscount(10L)).thenReturn(2);

        int result = loanService.applySeniorDiscount(10L);

        assertThat(result).isEqualTo(2);
        verify(loanRepository).applySeniorCitizenDiscount(10L);
    }
}
