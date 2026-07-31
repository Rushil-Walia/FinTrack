package com.fintrack.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Fallback controller for circuit breaker responses.
 * Returns graceful degradation messages when downstream services are unavailable.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/loans")
    public Mono<Map<String, String>> loanFallback() {
        return Mono.just(Map.of(
                "status", "SERVICE_UNAVAILABLE",
                "message", "Loan Service is currently unavailable. Please try again later."
        ));
    }
}
