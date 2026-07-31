package com.fintrack.loan.controller;

import com.fintrack.loan.dto.EmiResponse;
import com.fintrack.loan.dto.LoanApplicationRequest;
import com.fintrack.loan.model.Loan;
import com.fintrack.loan.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @GetMapping
    public ResponseEntity<List<Loan>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Loan> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Loan>> getLoansByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(loanService.getLoansByCustomerId(customerId));
    }

    @PostMapping
    public ResponseEntity<Loan> applyForLoan(@RequestBody LoanApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.applyForLoan(request));
    }

    @GetMapping("/calculate-emi")
    public ResponseEntity<EmiResponse> calculateEmi(
            @RequestParam Double amount,
            @RequestParam Double rate,
            @RequestParam Integer tenure) {
        return ResponseEntity.ok(loanService.calculateEmi(amount, rate, tenure));
    }

    @GetMapping("/due-soon")
    public ResponseEntity<List<Loan>> getLoansDueSoon() {
        return ResponseEntity.ok(loanService.getLoansDueSoon());
    }
}
