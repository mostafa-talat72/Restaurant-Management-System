package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// Response DTOs expose one String per localized field, so the translation is
// picked here from the request language (Accept-Language, held by
// LocaleContextHolder) with en -> ar fallback. Request DTOs keep the full Map.
// The reverse method ("localizedMap") exists for RoleDTO, which is also turned
// back into a Role entity when attaching roles to a user.
@Mapper(componentModel = "spring")
public abstract class LocalizedTextMapper {

    @Named("localized")
    public String resolve(Map<String, String> localized) {
        if (localized == null || localized.isEmpty()) {
            return "";
        }

        Locale locale = LocaleContextHolder.getLocale();
        String lang = locale.getLanguage();

        return localized.getOrDefault(lang,
                localized.getOrDefault("en",
                        localized.getOrDefault("ar", "")));
    }

    @Named("localizedMap")
    public Map<String, String> toLocalizedMap(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        Locale locale = LocaleContextHolder.getLocale();
        String lang = locale.getLanguage();

        Map<String, String> localized = new LinkedHashMap<>();
        localized.put(lang, value);
        return localized;
    }
}
