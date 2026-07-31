package com.fintrack.loan.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "loans")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Double loanAmount;

    @Column(nullable = false)
    private Double interestRate;

    @Column(nullable = false)
    private Integer tenureMonths;

    private Double monthlyInstallment;

    @Column(nullable = false)
    private String loanType; // HOME, CAR, PERSONAL, EDUCATION

    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, CLOSED, DEFAULTED

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDate createdDate;
}
