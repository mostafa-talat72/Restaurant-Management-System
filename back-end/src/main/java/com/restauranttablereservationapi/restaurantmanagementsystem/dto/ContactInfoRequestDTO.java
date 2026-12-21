package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Payload for POST /contacts. The id is database generated, never sent by the
// client, and there is no sender name here on purpose: the name belongs to the
// user profile (UserDetails), not to a contact message.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfoRequestDTO {

    // Nullable: @Email accepts a missing value, but rejects a malformed one.
    @Email(message = "{contact.email.invalid}")
    @Size(max = 255, message = "{contact.email.size}")
    private String email;

    @ValidLanguages
    private Map<String, @Size(max = 255, message = "{contact.subject.size}") String> subject;

    @ValidLanguages
    private Map<String, @Size(max = 1000, message = "{contact.message.size}") String> message;
}
