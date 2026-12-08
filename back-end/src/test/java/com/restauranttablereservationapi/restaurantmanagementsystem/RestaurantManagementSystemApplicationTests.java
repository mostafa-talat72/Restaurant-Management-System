package com.restauranttablereservationapi.restaurantmanagementsystem;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// WARNING: boots the full context, which means a real Oracle connection plus
// ddl-auto. Never point this at the shared EWALLET schema without a backup.
@SpringBootTest
class RestaurantManagementSystemApplicationTests {

    @Test
    void contextLoads() {
    }

}
