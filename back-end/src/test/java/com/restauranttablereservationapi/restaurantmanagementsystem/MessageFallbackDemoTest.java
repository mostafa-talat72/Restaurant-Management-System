package com.restauranttablereservationapi.restaurantmanagementsystem;

import com.restauranttablereservationapi.restaurantmanagementsystem.config.BundleMessageConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Locale;

// Scratch demo: compares the two resolve() styles. Delete freely.
class MessageFallbackDemoTest {

    private ResourceBundleMessageSource ms;

    @BeforeEach
    void setUp() {
        BundleMessageConfig config = new BundleMessageConfig();
        ReflectionTestUtils.setField(config, "baseName", "i18n/messages");
        ms = config.messageSource();
    }

    private String styleA(String code, Locale locale, Object... args) {
        return ms.getMessage(code, args, code, locale);
    }

    private String styleB(String code, Locale locale, Object... args) {
        String text = ms.getMessage(code, args, null, locale);
        if (text == null) {
            System.out.println("      [log.warn] Missing message key '" + code + "' for locale " + locale);
            return ms.getMessage("error.internal", null, "Internal server error", locale);
        }
        return text;
    }

    private void row(String label, String code, Locale locale, Object... args) {
        System.out.println("    - " + label);
        System.out.println("        code=" + code + " args=" + java.util.Arrays.toString(args)
                + " locale=" + locale);
        System.out.println("        A(one-liner) : [" + styleA(code, locale, args) + "]");
        System.out.println("        B(warn+fallback): [" + styleB(code, locale, args) + "]");
    }

    @Test
    void showTheTwoStyles() {
        Locale en = Locale.forLanguageTag("en");
        Locale ar = Locale.forLanguageTag("ar");

        System.out.println("  1) key found, args supplied");
        row("", "error.type.mismatch", en, "id", "abc");
        row("", "error.type.mismatch", ar, "id", "abc");

        System.out.println("  2) key found, args forgotten");
        row("", "error.type.mismatch", en);
        row("", "error.missing.param", en);

        System.out.println("  3) key typoed (the whole point)");
        row("", "error.malforme.body", en);
        row("", "error.malforme.body", ar);
        row("", "error.internal", ar);
    }
}
