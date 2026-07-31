package com.fintrack.loan.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationRequest {
    private Long customerId;
    private Double loanAmount;
    private Double interestRate;
    private Integer tenureMonths;
    private String loanType;
}

