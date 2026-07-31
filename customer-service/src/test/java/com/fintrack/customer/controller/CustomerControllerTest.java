package com.fintrack.customer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintrack.customer.exception.ResourceNotFoundException;
import com.fintrack.customer.model.Customer;
import com.fintrack.customer.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration-style controller tests using MockMvc.
 * Demonstrates Week 7: @WebMvcTest, MockBean, JSON assertion with Hamcrest.
 */
@WebMvcTest(CustomerController.class)
@DisplayName("CustomerController MockMvc Tests")
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private Customer customer1;
    private Customer customer2;

    @BeforeEach
    void setUp() {
        customer1 = Customer.builder()
                .id(1L)
                .name("Alice Johnson")
                .email("alice@fintrack.com")
                .phone("9876543210")
                .balance(15000.0)
                .isVip(true)
                .build();

        customer2 = Customer.builder()
                .id(2L)
                .name("Bob Smith")
                .email("bob@fintrack.com")
                .phone("9123456789")
                .balance(5000.0)
                .isVip(false)
                .build();
    }

    // ─── GET /api/customers ───────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/customers - returns all customers with HTTP 200")
    void getAllCustomers_shouldReturn200WithList() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(List.of(customer1, customer2));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Alice Johnson")))
                .andExpect(jsonPath("$[1].name", is("Bob Smith")));
    }

    // ─── GET /api/customers/{id} ──────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/customers/1 - returns customer when found")
    void getCustomerById_whenFound_shouldReturn200() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(customer1);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.email", is("alice@fintrack.com")))
                .andExpect(jsonPath("$.isVip", is(true)));
    }

    @Test
    @DisplayName("GET /api/customers/99 - returns 404 when not found")
    void getCustomerById_whenNotFound_shouldReturn404() throws Exception {
        when(customerService.getCustomerById(99L))
                .thenThrow(new ResourceNotFoundException("Customer not found with id: 99"));

        mockMvc.perform(get("/api/customers/99"))
                .andExpect(status().isNotFound());
    }

    // ─── POST /api/customers ──────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/customers - creates customer and returns HTTP 201")
    void createCustomer_shouldReturn201() throws Exception {
        Customer newCustomer = Customer.builder()
                .name("Charlie New")
                .email("charlie@fintrack.com")
                .balance(20000.0)
                .build();

        when(customerService.createCustomer(any(Customer.class))).thenReturn(
                Customer.builder().id(3L).name("Charlie New")
                        .email("charlie@fintrack.com").balance(20000.0).isVip(true).build()
        );

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCustomer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.isVip", is(true)));
    }

    // ─── PUT /api/customers/{id} ──────────────────────────────────────────────

    @Test
    @DisplayName("PUT /api/customers/1 - updates customer and returns HTTP 200")
    void updateCustomer_shouldReturn200() throws Exception {
        Customer updated = Customer.builder()
                .id(1L)
                .name("Alice Updated")
                .email("alice.new@fintrack.com")
                .balance(12000.0)
                .isVip(true)
                .build();

        when(customerService.updateCustomer(eq(1L), any(Customer.class))).thenReturn(updated);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alice Updated")));
    }

    // ─── DELETE /api/customers/{id} ───────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/customers/1 - deletes customer and returns HTTP 204")
    void deleteCustomer_shouldReturn204() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService).deleteCustomer(1L);
    }

    // ─── GET /api/customers/search ────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/customers/search?name=alice - returns matching customers")
    void searchByName_shouldReturnMatchingCustomers() throws Exception {
        when(customerService.searchByName("alice")).thenReturn(List.of(customer1));

        mockMvc.perform(get("/api/customers/search").param("name", "alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", containsStringIgnoringCase("alice")));
    }

    // ─── GET /api/customers/vip ───────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/customers/vip - returns only VIP customers")
    void getVipCustomers_shouldReturnVipOnly() throws Exception {
        when(customerService.getVipCustomers()).thenReturn(List.of(customer1));

        mockMvc.perform(get("/api/customers/vip"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isVip", is(true)));
    }
}
