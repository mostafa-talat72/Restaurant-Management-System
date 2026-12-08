package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Standalone table for "contact us" entries. Email is a unique column, so the
// service checks it before insert to answer 400 instead of letting ORA-00001
// surface as a 500.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "CONTACT_INFO")
public class ContactInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{contact.name.required}")
    @Size(max = 100, message = "{contact.name.size}")
    @Column(nullable = false)
    private String name;

    @Email(message = "{contact.email.invalid}")
    @Size(max = 255, message = "{contact.email.size}")
    @Column(unique = true)
    private String email;

    @Size(max = 255, message = "{contact.subject.size}")
    private String subject;

    // 1000 like Product.description: the default varchar(255) truncates real
    // messages with ORA-12899.
    @Size(max = 1000, message = "{contact.message.size}")
    @Column(length = 1000)
    private String message;

}
