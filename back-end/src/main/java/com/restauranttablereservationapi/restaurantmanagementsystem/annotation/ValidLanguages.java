package com.restauranttablereservationapi.restaurantmanagementsystem.annotation;

import com.restauranttablereservationapi.restaurantmanagementsystem.validator.SupportedLanguagesValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Rejects a localized map that contains a key outside the supported set
// (currently "ar" and "en"). A null/empty map is accepted here; required
// fields add @NotEmpty on top.
@Constraint(validatedBy = SupportedLanguagesValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidLanguages {

    String message() default "{unsupported.language.key}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
