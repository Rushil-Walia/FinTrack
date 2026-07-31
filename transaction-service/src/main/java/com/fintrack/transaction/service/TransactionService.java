package com.fintrack.transaction.service;

import com.fintrack.transaction.dto.TransferRequest;
import com.fintrack.transaction.model.AuditLog;
import com.fintrack.transaction.model.Transaction;
import com.fintrack.transaction.repository.AuditLogRepository;
import com.fintrack.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Transaction service handling fund transfers and transaction logging.
 * Demonstrates inter-service communication via WebClient (Week 4),
 * and audit logging mirroring PL/SQL triggers (Week 1).
 */
@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getMonthlyStatement(Long accountId, int year, int month) {
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusSeconds(1);
        return transactionRepository.findMonthlyStatement(accountId, start, end);
    }

    /**
     * Fund transfer between accounts — mirrors PL/SQL TransferFunds procedure.
     * Uses WebClient for inter-service calls to account-service.
     */
    @Transactional
    public Map<String, Object> transferFunds(TransferRequest request) {
        log.info("Initiating transfer of {} from account {} to account {}",
                request.getAmount(), request.getFromAccountId(), request.getToAccountId());

        if (request.getAmount() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        String refNumber = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Withdraw from source — inter-service call
        webClientBuilder.build()
                .post()
                .uri("http://account-service/api/accounts/" + request.getFromAccountId() + "/withdraw")
                .bodyValue(Map.of("amount", request.getAmount()))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        // Deposit to destination — inter-service call
        webClientBuilder.build()
                .post()
                .uri("http://account-service/api/accounts/" + request.getToAccountId() + "/deposit")
                .bodyValue(Map.of("amount", request.getAmount()))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        // Record outgoing transaction
        Transaction txOut = Transaction.builder()
                .accountId(request.getFromAccountId())
                .transactionType("TRANSFER_OUT")
                .amount(request.getAmount())
                .description(request.getDescription() != null ? request.getDescription() : "Fund transfer")
                .referenceNumber(refNumber)
                .transactionDate(LocalDateTime.now())
                .build();
        transactionRepository.save(txOut);

        // Record incoming transaction
        Transaction txIn = Transaction.builder()
                .accountId(request.getToAccountId())
                .transactionType("TRANSFER_IN")
                .amount(request.getAmount())
                .description(request.getDescription() != null ? request.getDescription() : "Fund transfer received")
                .referenceNumber(refNumber)
                .transactionDate(LocalDateTime.now())
                .build();
        transactionRepository.save(txIn);

        // Create audit log — mirrors PL/SQL LogTransaction trigger
        auditLogRepository.save(AuditLog.builder()
                .transactionId(txOut.getId())
                .actionDate(LocalDateTime.now())
                .description("Transfer of " + request.getAmount() + " from account " +
                        request.getFromAccountId() + " to account " + request.getToAccountId())
                .build());

        log.info("Transfer completed: {} (ref: {})", request.getAmount(), refNumber);

        return Map.of(
                "referenceNumber", refNumber,
                "amount", request.getAmount(),
                "status", "COMPLETED",
                "message", "Fund transfer successful"
        );
    }

    @Transactional
    public Transaction recordTransaction(Transaction transaction) {
        Transaction saved = transactionRepository.save(transaction);

        // Auto audit log — mimics PL/SQL trigger behavior
        auditLogRepository.save(AuditLog.builder()
                .transactionId(saved.getId())
                .actionDate(LocalDateTime.now())
                .description("Transaction of " + saved.getAmount() + " (" + saved.getTransactionType() + ") recorded")
                .build());

        log.info("Transaction recorded: {} {} on account {}",
                saved.getTransactionType(), saved.getAmount(), saved.getAccountId());
        return saved;
    }
}
