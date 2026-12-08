package com.restauranttablereservationapi.restaurantmanagementsystem.exception;

// Missing row for an id the client supplied; GlobalExceptionHandler maps it to 404.
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
