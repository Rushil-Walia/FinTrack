package com.fintrack.customer.service;

import com.fintrack.customer.exception.ResourceNotFoundException;
import com.fintrack.customer.model.Customer;
import com.fintrack.customer.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        log.info("Fetching all customers");
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Customer> getAllCustomers(Pageable pageable) {
        log.info("Fetching customers page: {}", pageable);
        return customerRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        log.info("Fetching customer with id: {}", id);
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    @Transactional
    public Customer createCustomer(Customer customer) {
        // Auto-set VIP status based on balance (mirrors PL/SQL Exercise 1 Scenario 2)
        if (customer.getBalance() != null && customer.getBalance() > 10000) {
            customer.setIsVip(true);
        }
        Customer saved = customerRepository.save(customer);
        log.info("Created customer: {} (id={})", saved.getName(), saved.getId());
        return saved;
    }

    @Transactional
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = getCustomerById(id);
        customer.setName(customerDetails.getName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhone(customerDetails.getPhone());
        customer.setAddress(customerDetails.getAddress());
        customer.setDateOfBirth(customerDetails.getDateOfBirth());
        if (customerDetails.getBalance() != null) {
            customer.setBalance(customerDetails.getBalance());
            customer.setIsVip(customerDetails.getBalance() > 10000);
        }
        Customer updated = customerRepository.save(customer);
        log.info("Updated customer: {} (id={})", updated.getName(), updated.getId());
        return updated;
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
        log.info("Deleted customer with id: {}", id);
    }

    @Transactional(readOnly = true)
    public List<Customer> searchByName(String name) {
        log.info("Searching customers by name: {}", name);
        return customerRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Customer> getVipCustomers() {
        log.info("Fetching VIP customers");
        return customerRepository.findByIsVipTrue();
    }

    @Transactional(readOnly = true)
    public List<Customer> getHighValueCustomers(Double minBalance) {
        log.info("Fetching customers with balance > {}", minBalance);
        return customerRepository.findHighValueCustomers(minBalance);
    }
}
