package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import com.restauranttablereservationapi.restaurantmanagementsystem.converter.LanguageConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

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

    @Email(message = "{contact.email.invalid}")
    @Size(max = 255, message = "{contact.email.size}")
    @Column(unique = true)
    private String email;

    @Convert(converter = LanguageConverter.class)
    @ValidLanguages
    private Map<String, @Size(max = 255, message = "{contact.subject.size}") String> subject;

    // 1000 like Product.description: the default varchar(255) truncates real
    // messages with ORA-12899.
    @Convert(converter = LanguageConverter.class)
    @ValidLanguages
    @Column(length = 1000)
    private Map<String, @Size(max = 1000, message = "{contact.message.size}") String> message;

}
