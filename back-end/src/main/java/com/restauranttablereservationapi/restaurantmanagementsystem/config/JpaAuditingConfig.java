package com.restauranttablereservationapi.restaurantmanagementsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// Turns on @CreatedDate/@CreatedBy/@LastModified* handling (the auditor comes
// from AuditAwareOrderImpl). Kept off the main application class so the
// @WebMvcTest slices, which have no JPA metamodel, are not asked to build the
// auditing beans.
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
