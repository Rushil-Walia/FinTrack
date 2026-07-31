package com.fintrack.customer.service;

import com.fintrack.customer.exception.ResourceNotFoundException;
import com.fintrack.customer.model.Customer;
import com.fintrack.customer.repository.CustomerRepository;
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
 * Unit tests for CustomerService.
 * Demonstrates Week 7 testing patterns: Mockito, @ExtendWith, AssertJ.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService Unit Tests")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer sampleCustomer;

    @BeforeEach
    void setUp() {
        sampleCustomer = Customer.builder()
                .id(1L)
                .name("Alice Johnson")
                .email("alice@fintrack.com")
                .phone("9876543210")
                .balance(15000.0)
                .isVip(true)
                .build();
    }

    // ─── getAllCustomers ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllCustomers - returns list of all customers")
    void getAllCustomers_shouldReturnAllCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(sampleCustomer));

        List<Customer> result = customerService.getAllCustomers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alice Johnson");
        verify(customerRepository, times(1)).findAll();
    }

    // ─── getCustomerById ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getCustomerById - returns customer when found")
    void getCustomerById_whenExists_shouldReturnCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));

        Customer result = customerService.getCustomerById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("alice@fintrack.com");
    }

    @Test
    @DisplayName("getCustomerById - throws ResourceNotFoundException when not found")
    void getCustomerById_whenNotFound_shouldThrowException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ─── createCustomer ───────────────────────────────────────────────────────

    @Test
    @DisplayName("createCustomer - automatically sets VIP flag for balance > 10000")
    void createCustomer_withHighBalance_shouldSetVipTrue() {
        Customer newCustomer = Customer.builder()
                .name("Bob VIP")
                .email("bob@fintrack.com")
                .balance(25000.0)
                .isVip(false)
                .build();

        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer result = customerService.createCustomer(newCustomer);

        assertThat(result.getIsVip()).isTrue();
        verify(customerRepository).save(newCustomer);
    }

    @Test
    @DisplayName("createCustomer - does NOT set VIP for balance <= 10000")
    void createCustomer_withLowBalance_shouldNotSetVip() {
        Customer newCustomer = Customer.builder()
                .name("Charlie Regular")
                .email("charlie@fintrack.com")
                .balance(5000.0)
                .isVip(false)
                .build();

        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer result = customerService.createCustomer(newCustomer);

        assertThat(result.getIsVip()).isFalse();
    }

    // ─── updateCustomer ───────────────────────────────────────────────────────

    @Test
    @DisplayName("updateCustomer - updates fields and recalculates VIP status")
    void updateCustomer_shouldUpdateAndRecalculateVip() {
        Customer updatedDetails = Customer.builder()
                .name("Alice Updated")
                .email("alice.new@fintrack.com")
                .phone("1234567890")
                .address("New Address")
                .balance(8000.0)  // below VIP threshold
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer result = customerService.updateCustomer(1L, updatedDetails);

        assertThat(result.getName()).isEqualTo("Alice Updated");
        assertThat(result.getIsVip()).isFalse(); // balance 8000 < 10000
        verify(customerRepository).save(any());
    }

    // ─── deleteCustomer ───────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteCustomer - deletes existing customer")
    void deleteCustomer_whenExists_shouldDelete() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(sampleCustomer);
    }

    @Test
    @DisplayName("deleteCustomer - throws exception for non-existent customer")
    void deleteCustomer_whenNotFound_shouldThrowException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.deleteCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ─── searchByName ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("searchByName - returns matching customers case-insensitively")
    void searchByName_shouldReturnMatchingCustomers() {
        when(customerRepository.findByNameContainingIgnoreCase("alice"))
                .thenReturn(List.of(sampleCustomer));

        List<Customer> result = customerService.searchByName("alice");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).containsIgnoringCase("alice");
    }

    // ─── getVipCustomers ─────────────────────────────────────────────────────

    @Test
    @DisplayName("getVipCustomers - returns only VIP customers")
    void getVipCustomers_shouldReturnVipOnly() {
        when(customerRepository.findByIsVipTrue()).thenReturn(List.of(sampleCustomer));

        List<Customer> result = customerService.getVipCustomers();

        assertThat(result).allMatch(Customer::getIsVip);
    }

    // ─── getHighValueCustomers ────────────────────────────────────────────────

    @Test
    @DisplayName("getHighValueCustomers - returns customers above minimum balance")
    void getHighValueCustomers_shouldFilterByMinBalance() {
        when(customerRepository.findHighValueCustomers(10000.0)).thenReturn(List.of(sampleCustomer));

        List<Customer> result = customerService.getHighValueCustomers(10000.0);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getBalance()).isGreaterThan(10000.0);
    }
}
