package com.restauranttablereservationapi.restaurantmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

// Entry point. Everything under this package (model, repo, service, controller,
// helper, config, exception) is picked up by component scanning. JPA auditing
// is enabled separately in JpaAuditingConfig (config package).
@SpringBootApplication
public class RestaurantManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantManagementSystemApplication.class, args);
    }

}
