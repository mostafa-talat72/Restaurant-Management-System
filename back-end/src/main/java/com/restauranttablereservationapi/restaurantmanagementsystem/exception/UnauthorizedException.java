package com.restauranttablereservationapi.restaurantmanagementsystem.exception;

// Bad or missing credentials; GlobalExceptionHandler maps it to 401.
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
