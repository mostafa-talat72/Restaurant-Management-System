package com.restauranttablereservationapi.restaurantmanagementsystem;

import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Locale;

class LocaleProbeTest {

    private void show(String header) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (header != null) {
            request.addHeader("Accept-Language", header);
        }
        Locale resolved = new AcceptHeaderLocaleResolver().resolveLocale(request);
        System.out.println("PROBE header=" + header + " -> resolved=" + resolved +
                " | languageTag=" + resolved.toLanguageTag() +
                " | JVM default=" + Locale.getDefault() +
                " | LocaleContextHolder(no request)=" + LocaleContextHolder.getLocale());
    }

    @Test
    void probe() {
        show(null);
        show("ar");
        show("en-US");
        show("fr");
        show("ar-EG,en;q=0.9,fr;q=0.8");
        show("ar;q=0.3,en;q=0.9");
    }
}
