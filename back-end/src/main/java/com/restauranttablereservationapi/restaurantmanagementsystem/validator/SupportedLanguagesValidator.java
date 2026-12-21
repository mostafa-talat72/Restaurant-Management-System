package com.restauranttablereservationapi.restaurantmanagementsystem.validator;

import com.restauranttablereservationapi.restaurantmanagementsystem.annotation.ValidLanguages;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Map;
import java.util.Set;

public class SupportedLanguagesValidator
        implements ConstraintValidator<ValidLanguages, Map<String, String>> {

    private static final Set<String> SUPPORTED_LANGUAGES =
            Set.of("ar", "en");

    @Override
    public boolean isValid(
            Map<String, String> value,
            ConstraintValidatorContext context) {

        if (value == null || value.isEmpty()) {
            return true;
        }

        return value.keySet().stream()
                .allMatch(language -> language != null
                        && SUPPORTED_LANGUAGES.contains(language));
    }
}
