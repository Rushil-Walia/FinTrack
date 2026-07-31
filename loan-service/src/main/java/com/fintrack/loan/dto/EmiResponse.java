package com.fintrack.loan.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmiResponse {
    private Double loanAmount;
    private Double interestRate;
    private Integer tenureMonths;
    private Double monthlyInstallment;
    private Double totalPayment;
    private Double totalInterest;
}
