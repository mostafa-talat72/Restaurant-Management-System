package com.restauranttablereservationapi.restaurantmanagementsystem.exception;

// Business-rule violation (duplicate name, category still in use, ...).
// GlobalExceptionHandler maps it to 400; checked exceptions would not roll back.
// "field" is optional: set it when the rule targets one DTO property (a duplicate
// username) so the client can highlight that input; leave it null for rules that
// concern the request as a whole.
public class BadRequestException extends RuntimeException {

    private final String field;

    public BadRequestException(String message) {
        this(null, message);
    }

    public BadRequestException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
