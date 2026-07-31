package com.fintrack.customer.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Provides the current auditor for JPA auditing (@CreatedBy, @LastModifiedBy).
 */
@Component
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        // In a real app, this would extract from SecurityContext
        return Optional.of("system");
    }
}
