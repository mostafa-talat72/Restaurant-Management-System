package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Component;

// One call site for bundle lookups. The locale comes from LocaleContextHolder
// (filled from Accept-Language), never from the JVM default.
@Component
@RequiredArgsConstructor
public class MessageResolver {

    private final ResourceBundleMessageSource messageSource;

    // The 4-arg getMessage never throws for an unknown code: it returns the
    // default message as-is, so a typo in a key shows up as the raw code in the
    // response instead of failing the request.
    public String resolve(String code, Object... args){
        return messageSource.getMessage(code,args,code, LocaleContextHolder.getLocale());
    }
}
