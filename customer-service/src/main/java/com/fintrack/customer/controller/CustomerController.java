package com.fintrack.customer.controller;

import com.fintrack.customer.model.Customer;
import com.fintrack.customer.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RESTful controller for Customer CRUD operations.
 * Demonstrates pagination, sorting, search — mirrors Week 2 EmployeeController.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers(Sort sort) {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/page")
    public ResponseEntity<Page<Customer>> getCustomersPage(Pageable pageable) {
        return ResponseEntity.ok(customerService.getAllCustomers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(customer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.updateCustomer(id, customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(customerService.searchByName(name));
    }

    @GetMapping("/vip")
    public ResponseEntity<List<Customer>> getVipCustomers() {
        return ResponseEntity.ok(customerService.getVipCustomers());
    }

    @GetMapping("/high-value")
    public ResponseEntity<List<Customer>> getHighValueCustomers(
            @RequestParam(defaultValue = "10000") Double minBalance) {
        return ResponseEntity.ok(customerService.getHighValueCustomers(minBalance));
    }
}
