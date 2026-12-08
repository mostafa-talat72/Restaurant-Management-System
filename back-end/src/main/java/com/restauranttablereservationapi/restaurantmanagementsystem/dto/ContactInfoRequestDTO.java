package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Payload for POST /contacts. The id is database generated, never sent by the client.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfoRequestDTO {

    @NotBlank(message = "{contact.name.required}")
    @Size(max = 100, message = "{contact.name.size}")
    private String name;

    // Nullable: @Email accepts a missing value, but rejects a malformed one.
    @Email(message = "{contact.email.invalid}")
    @Size(max = 255, message = "{contact.email.size}")
    private String email;

    @Size(max = 255, message = "{contact.subject.size}")
    private String subject;

    @Size(max = 1000, message = "{contact.message.size}")
    private String message;
}
