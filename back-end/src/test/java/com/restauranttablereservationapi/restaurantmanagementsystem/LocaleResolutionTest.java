package com.restauranttablereservationapi.restaurantmanagementsystem;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Import;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Web slice only: no JPA, no datasource, so nothing touches Oracle.
// MessageResolver must be imported by name: @WebMvcTest scans advices and controllers,
// not plain @Components, and GlobalExceptionHandler needs it in its constructor.
@WebMvcTest(controllers = LocaleResolutionTest.LocaleProbeController.class)
@Import({LocaleResolutionTest.LocaleProbeController.class, MessageResolver.class})
class LocaleResolutionTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void theClientHeaderDecidesWhatTheServerSees() throws Exception {
        mockMvc.perform(get("/locale-probe").header("Accept-Language", "ar"))
                .andExpect(status().isOk())
                .andExpect(content().string("ar"));

        // Locale.toString() always prints the underscore form, so the hyphenated
        // BCP-47 tag in the header comes back normalized.
        mockMvc.perform(get("/locale-probe").header("Accept-Language", "en-GB"))
                .andExpect(status().isOk())
                .andExpect(content().string("en_GB"));
    }

    @Test
    void theBundleMessageFollowsTheRequestHeader() throws Exception {
        mockMvc.perform(get("/locale-message").header("Accept-Language", "ar"))
                .andExpect(status().isOk())
                .andExpect(content().string("تم إنشاء التصنيف بنجاح"));

        mockMvc.perform(get("/locale-message").header("Accept-Language", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string("Category created successfully"));
    }

    // Tomcat answers with a bare "en" when the header is missing, so an Arabic
    // build must never rely on the machine locale to pick the language.
    @Test
    void missingHeaderResolvesToASingleDeterministicLocale() throws Exception {
        String body = mockMvc.perform(get("/locale-message"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(body.startsWith("Category"), "expected the English default, got: " + body);
        assertFalse(body.contains("تم"), "message came back untranslated: " + body);
    }

    @RestController
    static class LocaleProbeController {

        @Autowired
        private MessageSource messageSource;

        @GetMapping("/locale-probe")
        String probe() {
            // The value the service layer would read; nothing here parses headers.
            return LocaleContextHolder.getLocale().toString();
        }

        @GetMapping("/locale-message")
        String message() {
            return messageSource.getMessage("category.created", null, LocaleContextHolder.getLocale());
        }
    }
}
