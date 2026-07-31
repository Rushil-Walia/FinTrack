package com.fintrack.transaction.service;

import com.fintrack.transaction.dto.TransferRequest;
import com.fintrack.transaction.model.AuditLog;
import com.fintrack.transaction.model.Transaction;
import com.fintrack.transaction.repository.AuditLogRepository;
import com.fintrack.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TransactionService.
 * Demonstrates WebClient mocking and audit log verification.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService Unit Tests")
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction sampleTransaction;

    @BeforeEach
    void setUp() {
        sampleTransaction = Transaction.builder()
                .id(1L)
                .accountId(100L)
                .transactionType("DEPOSIT")
                .amount(5000.0)
                .description("Initial deposit")
                .referenceNumber("TXN-REF-001")
                .transactionDate(LocalDateTime.now())
                .build();
    }

    // ─── getAllTransactions ────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllTransactions - returns full transaction list")
    void getAllTransactions_shouldReturnAll() {
        when(transactionRepository.findAll()).thenReturn(List.of(sampleTransaction));

        List<Transaction> result = transactionService.getAllTransactions();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTransactionType()).isEqualTo("DEPOSIT");
        verify(transactionRepository).findAll();
    }

    // ─── getTransactionsByAccountId ───────────────────────────────────────────

    @Test
    @DisplayName("getTransactionsByAccountId - returns transactions for given account")
    void getTransactionsByAccountId_shouldReturnForAccount() {
        when(transactionRepository.findByAccountIdOrderByTransactionDateDesc(100L))
                .thenReturn(List.of(sampleTransaction));

        List<Transaction> result = transactionService.getTransactionsByAccountId(100L);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getAccountId()).isEqualTo(100L);
    }

    // ─── recordTransaction ────────────────────────────────────────────────────

    @Test
    @DisplayName("recordTransaction - saves transaction and creates audit log")
    void recordTransaction_shouldSaveAndAudit() {
        when(transactionRepository.save(any(Transaction.class))).thenReturn(sampleTransaction);
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(
                AuditLog.builder().id(1L).transactionId(1L).build()
        );

        Transaction result = transactionService.recordTransaction(sampleTransaction);

        assertThat(result.getId()).isEqualTo(1L);
        verify(transactionRepository).save(sampleTransaction);
        // Audit log must be created after each transaction (PL/SQL trigger equivalent)
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    // ─── getMonthlyStatement ──────────────────────────────────────────────────

    @Test
    @DisplayName("getMonthlyStatement - queries transactions for given month/year")
    void getMonthlyStatement_shouldQueryByDateRange() {
        when(transactionRepository.findMonthlyStatement(eq(100L), any(), any()))
                .thenReturn(List.of(sampleTransaction));

        List<Transaction> result = transactionService.getMonthlyStatement(100L, 2026, 7);

        assertThat(result).hasSize(1);
        verify(transactionRepository).findMonthlyStatement(
                eq(100L),
                eq(LocalDateTime.of(2026, 7, 1, 0, 0)),
                any(LocalDateTime.class)
        );
    }

    // ─── transferFunds — validation ────────────────────────────────────────────

    @Test
    @DisplayName("transferFunds - throws exception for zero or negative amount")
    void transferFunds_withInvalidAmount_shouldThrow() {
        TransferRequest req = TransferRequest.builder()
                .fromAccountId(1L)
                .toAccountId(2L)
                .amount(0.0)
                .build();

        assertThatThrownBy(() -> transactionService.transferFunds(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    @DisplayName("transferFunds - throws exception for negative amount")
    void transferFunds_withNegativeAmount_shouldThrow() {
        TransferRequest req = TransferRequest.builder()
                .fromAccountId(1L)
                .toAccountId(2L)
                .amount(-500.0)
                .build();

        assertThatThrownBy(() -> transactionService.transferFunds(req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ─── transferFunds — successful flow ──────────────────────────────────────

    @Test
    @DisplayName("transferFunds - records two transactions and one audit log")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void transferFunds_withValidRequest_shouldRecordBothTransactions() {
        TransferRequest req = TransferRequest.builder()
                .fromAccountId(1L)
                .toAccountId(2L)
                .amount(1000.0)
                .description("Test transfer")
                .build();

        // Mock WebClient chain
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.just(java.util.Map.of()));

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(System.nanoTime());
            return t;
        });
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(
                AuditLog.builder().id(1L).build()
        );

        var result = transactionService.transferFunds(req);

        assertThat(result).containsKey("referenceNumber");
        assertThat(result.get("status")).isEqualTo("COMPLETED");
        assertThat(result.get("amount")).isEqualTo(1000.0);

        // Two transactions (TRANSFER_OUT + TRANSFER_IN) + one audit log
        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }
}
