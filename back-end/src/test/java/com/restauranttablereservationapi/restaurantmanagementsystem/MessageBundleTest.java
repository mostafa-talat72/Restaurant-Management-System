package com.restauranttablereservationapi.restaurantmanagementsystem;

import com.restauranttablereservationapi.restaurantmanagementsystem.config.BundleMessageConfig;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Covers the two bundle paths LocaleResolutionTest does not: the {key}
// interpolation inside bean validation, and Arabic/English key parity.
class MessageBundleTest {

    private static final Locale AR = Locale.forLanguageTag("ar");
    private static final Locale EN = Locale.forLanguageTag("en");

    private ResourceBundleMessageSource messageSource;

    @BeforeEach
    void setUp() {
        BundleMessageConfig config = new BundleMessageConfig();
        ReflectionTestUtils.setField(config, "baseName", "i18n/messages");
        messageSource = config.messageSource();
    }

    @AfterEach
    void tearDown() {
        LocaleContextHolder.resetLocaleContext();
    }

    // A key translated in only one file makes getMessage throw for the other
    // language, which fails whole requests at runtime.
    @Test
    void everyEnglishKeyHasAnArabicTwin() throws Exception {
        Set<String> english = keysOf("i18n/messages_en.properties");
        Set<String> arabic = keysOf("i18n/messages_ar.properties");

        english.removeAll(arabic);
        assertEquals(Set.of(), english, "keys missing from messages_ar.properties");
    }

    @Test
    void resolvesBothLanguagesFromTheSameCode() {
        assertEquals("Category created successfully",
                messageSource.getMessage("category.created", null, EN));
        assertEquals("تم إنشاء المنتج بنجاح",
                messageSource.getMessage("product.created", null, AR));
        assertEquals("Category 7 was not found",
                messageSource.getMessage("category.not.found", new Object[]{7L}, EN));
    }

    // Annotation messages are resolved by the validator, not by the service, so
    // they need the same MessageSource wired in to follow the request locale.
    @Test
    void validationMessagesResolveFromTheBundle() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setValidationMessageSource(messageSource);
        validator.afterPropertiesSet();

        // LocalValidatorFactoryBean wraps the interpolator with
        // LocaleContextMessageInterpolator once a MessageSource is set, so the
        // language comes from LocaleContextHolder rather than a validate() argument.
        LocaleContextHolder.setLocale(AR);
        String arabic = firstViolationMessage(validator);

        LocaleContextHolder.setLocale(EN);
        String english = firstViolationMessage(validator);

        assertEquals("اسم التصنيف مطلوب", arabic);
        assertEquals("Category name is required", english);
    }

    private String firstViolationMessage(LocalValidatorFactoryBean validator) {
        Set<ConstraintViolation<NameHolder>> violations = validator.validate(new NameHolder(""));
        assertEquals(1, violations.size());
        return violations.iterator().next().getMessage();
    }

    // A mistyped code fails loudly instead of silently returning the code.
    @Test
    void unknownCodeThrows() {
        assertThrows(NoSuchMessageException.class,
                () -> messageSource.getMessage("category.this.key.is.missing", null, EN));
    }

    private Set<String> keysOf(String classpathLocation) throws Exception {
        Properties properties = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(classpathLocation)) {
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        Set<String> keys = new HashSet<>();
        properties.stringPropertyNames().forEach(keys::add);
        return keys;
    }

    @Getter
    @AllArgsConstructor
    static class NameHolder {

        @NotBlank(message = "{category.name.required}")
        private final String name;
    }
}
