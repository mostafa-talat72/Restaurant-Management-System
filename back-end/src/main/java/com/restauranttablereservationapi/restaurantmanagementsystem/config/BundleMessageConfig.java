package com.restauranttablereservationapi.restaurantmanagementsystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;

@Configuration
public class BundleMessageConfig {

    @Value("${spring.messages.basename}")
    private String baseName;

    // Single MessageSource for both MessageResolver and bean-validation
    // interpolation, so {key} messages and service messages share one set of files.
    @Bean
    public ResourceBundleMessageSource messageSource(){

        ResourceBundleMessageSource source = new ResourceBundleMessageSource();

        source.setBasename(baseName);
        source.setDefaultEncoding("UTF-8");
        // Without this, a key missing from messages_<requested locale> silently
        // falls back to the JVM's locale bundle instead of the English default.
        source.setFallbackToSystemLocale(false);

        return source;
    }
}
