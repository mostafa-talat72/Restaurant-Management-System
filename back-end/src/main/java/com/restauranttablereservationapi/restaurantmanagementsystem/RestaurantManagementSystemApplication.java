package com.restauranttablereservationapi.restaurantmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point. Everything under this package (model, repo, service, controller,
// helper, config, exception) is picked up by component scanning.
@SpringBootApplication
public class RestaurantManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantManagementSystemApplication.class, args);
    }

}
