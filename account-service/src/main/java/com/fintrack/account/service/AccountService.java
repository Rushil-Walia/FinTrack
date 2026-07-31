package com.fintrack.account.service;

import com.fintrack.account.model.Account;
import com.fintrack.account.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
    }

    @Transactional(readOnly = true)
    public List<Account> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Account openAccount(Account account) {
        account.setAccountNumber("FT" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        account.setStatus("ACTIVE");
        Account saved = accountRepository.save(account);
        log.info("Opened account {} for customer {}", saved.getAccountNumber(), saved.getCustomerId());
        return saved;
    }

    @Transactional
    public Account deposit(Long accountId, Double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        Account account = getAccountById(accountId);
        account.setBalance(account.getBalance() + amount);
        log.info("Deposited {} to account {} (new balance: {})", amount, account.getAccountNumber(), account.getBalance());
        return accountRepository.save(account);
    }

    @Transactional
    public Account withdraw(Long accountId, Double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        Account account = getAccountById(accountId);
        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient funds. Balance: " + account.getBalance());
        }
        account.setBalance(account.getBalance() - amount);
        log.info("Withdrew {} from account {} (new balance: {})", amount, account.getAccountNumber(), account.getBalance());
        return accountRepository.save(account);
    }

    @Transactional
    public void closeAccount(Long accountId) {
        Account account = getAccountById(accountId);
        account.setStatus("CLOSED");
        accountRepository.save(account);
        log.info("Closed account {}", account.getAccountNumber());
    }

    @Transactional(readOnly = true)
    public Double getTotalBalance(Long customerId) {
        return accountRepository.getTotalBalanceByCustomerId(customerId);
    }

    @Transactional
    public int processMonthlyInterest() {
        int updated = accountRepository.processMonthlyInterest();
        log.info("Processed monthly interest for {} savings accounts", updated);
        return updated;
    }

    @Transactional
    public int applyAnnualFee() {
        int updated = accountRepository.applyAnnualFee();
        log.info("Applied annual fee to {} accounts", updated);
        return updated;
    }
}
