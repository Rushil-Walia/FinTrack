package com.fintrack.account.service;

import com.fintrack.account.model.Account;
import com.fintrack.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AccountService.
 * Covers deposit, withdrawal, interest processing, and balance checks.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService Unit Tests")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private Account savingsAccount;
    private Account currentAccount;

    @BeforeEach
    void setUp() {
        savingsAccount = Account.builder()
                .id(1L)
                .accountNumber("FT-SAVINGS-001")
                .customerId(10L)
                .accountType("SAVINGS")
                .balance(5000.0)
                .status("ACTIVE")
                .build();

        currentAccount = Account.builder()
                .id(2L)
                .accountNumber("FT-CURRENT-001")
                .customerId(10L)
                .accountType("CURRENT")
                .balance(20000.0)
                .status("ACTIVE")
                .build();
    }

    // ─── getAllAccounts ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllAccounts - returns all accounts")
    void getAllAccounts_shouldReturnAll() {
        when(accountRepository.findAll()).thenReturn(List.of(savingsAccount, currentAccount));

        List<Account> result = accountService.getAllAccounts();

        assertThat(result).hasSize(2);
        verify(accountRepository).findAll();
    }

    // ─── getAccountById ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getAccountById - returns account when found")
    void getAccountById_whenFound_shouldReturnAccount() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savingsAccount));

        Account result = accountService.getAccountById(1L);

        assertThat(result.getAccountNumber()).isEqualTo("FT-SAVINGS-001");
    }

    @Test
    @DisplayName("getAccountById - throws RuntimeException when not found")
    void getAccountById_whenNotFound_shouldThrowException() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("999");
    }

    // ─── openAccount ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("openAccount - generates account number and sets ACTIVE status")
    void openAccount_shouldGenerateNumberAndSetActive() {
        Account newAccount = Account.builder()
                .customerId(5L)
                .accountType("SAVINGS")
                .balance(1000.0)
                .build();

        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        Account result = accountService.openAccount(newAccount);

        assertThat(result.getAccountNumber()).startsWith("FT");
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
        verify(accountRepository).save(any());
    }

    // ─── deposit ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deposit - increases balance by deposit amount")
    void deposit_shouldIncreaseBalance() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savingsAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account result = accountService.deposit(1L, 2000.0);

        assertThat(result.getBalance()).isEqualTo(7000.0);
    }

    @Test
    @DisplayName("deposit - throws exception for zero or negative amount")
    void deposit_withNonPositiveAmount_shouldThrow() {
        assertThatThrownBy(() -> accountService.deposit(1L, 0.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");

        assertThatThrownBy(() -> accountService.deposit(1L, -100.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ─── withdraw ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("withdraw - decreases balance by withdrawal amount")
    void withdraw_withSufficientFunds_shouldDecreaseBalance() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savingsAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        Account result = accountService.withdraw(1L, 1500.0);

        assertThat(result.getBalance()).isEqualTo(3500.0);
    }

    @Test
    @DisplayName("withdraw - throws exception for insufficient funds")
    void withdraw_withInsufficientFunds_shouldThrow() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savingsAccount));

        assertThatThrownBy(() -> accountService.withdraw(1L, 10000.0))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Insufficient");
    }

    @Test
    @DisplayName("withdraw - throws exception for non-positive amount")
    void withdraw_withNonPositiveAmount_shouldThrow() {
        assertThatThrownBy(() -> accountService.withdraw(1L, -50.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ─── closeAccount ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("closeAccount - sets account status to CLOSED")
    void closeAccount_shouldSetStatusClosed() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(savingsAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        accountService.closeAccount(1L);

        verify(accountRepository).save(argThat(a -> "CLOSED".equals(a.getStatus())));
    }

    // ─── getTotalBalance ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getTotalBalance - returns sum of all accounts for customer")
    void getTotalBalance_shouldReturnSummedBalance() {
        when(accountRepository.getTotalBalanceByCustomerId(10L)).thenReturn(25000.0);

        Double result = accountService.getTotalBalance(10L);

        assertThat(result).isEqualTo(25000.0);
    }

    // ─── getAccountsByCustomerId ──────────────────────────────────────────────

    @Test
    @DisplayName("getAccountsByCustomerId - returns accounts for given customer")
    void getAccountsByCustomerId_shouldReturnCustomerAccounts() {
        when(accountRepository.findByCustomerId(10L))
                .thenReturn(List.of(savingsAccount, currentAccount));

        List<Account> result = accountService.getAccountsByCustomerId(10L);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(a -> a.getCustomerId().equals(10L));
    }

    // ─── processMonthlyInterest ───────────────────────────────────────────────

    @Test
    @DisplayName("processMonthlyInterest - returns number of accounts updated")
    void processMonthlyInterest_shouldReturnUpdateCount() {
        when(accountRepository.processMonthlyInterest()).thenReturn(5);

        int result = accountService.processMonthlyInterest();

        assertThat(result).isEqualTo(5);
        verify(accountRepository).processMonthlyInterest();
    }
}
