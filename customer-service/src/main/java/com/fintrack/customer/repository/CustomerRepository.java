package com.fintrack.customer.repository;

import com.fintrack.customer.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Customer repository demonstrating Spring Data JPA query methods,
 * custom @Query HQL, and pagination (Week 2 exercises).
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Derived query method
    List<Customer> findByNameContainingIgnoreCase(String name);

    Optional<Customer> findByEmail(String email);

    // VIP customers (balance > 10000) — mirrors PL/SQL Exercise 1 Scenario 2
    List<Customer> findByIsVipTrue();

    // Custom HQL query — mirrors OrmLearn exercises
    @Query("SELECT c FROM Customer c WHERE c.balance > :minBalance ORDER BY c.balance DESC")
    List<Customer> findHighValueCustomers(@Param("minBalance") Double minBalance);

    // Pagination support — mirrors Week 2 EmployeeController
    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Native query — mirrors OrmLearn Hands-on 5
    @Query(value = "SELECT * FROM customers WHERE balance > 10000", nativeQuery = true)
    List<Customer> findVipCustomersNative();
}
