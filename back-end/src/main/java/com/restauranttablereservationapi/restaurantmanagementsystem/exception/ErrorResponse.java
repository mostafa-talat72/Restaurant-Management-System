package com.restauranttablereservationapi.restaurantmanagementsystem.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Uniform JSON error body for every handled failure:
// { "code": 400, "message": "...", "errors": { "username": "..." } }
// "errors" maps each rejected DTO field to its message, so it holds one entry or
// many; it is omitted when no field can be named (404, 401, 500).
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private int code;
    private String message;
    private Map<String, String> errors;

    // Keeps the call sites with no field on one line: new ErrorResponse(404, msg).
    public ErrorResponse(int code, String message) {
        this(code, message, null);
    }
}
