package com.restauranttablereservationapi.restaurantmanagementsystem.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

@Converter
public class LanguageConverter implements AttributeConverter<Map<String, String>, String> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final TypeReference<Map<String, String>> MAP_TYPE  = new TypeReference<>(){};

    @Override
    public String convertToDatabaseColumn(Map<String, String> attribute) {
        if(Objects.isNull(attribute))
            return null;
        return OBJECT_MAPPER.writeValueAsString(new TreeMap<>(attribute));
    }

    @Override
    public Map<String, String> convertToEntityAttribute(String dbData) {
        if(Objects.isNull(dbData))
            return null;

        String value = dbData.trim();

        if(!value.startsWith("{")){
            Map<String, String> oldValue = new LinkedHashMap<>();

            oldValue.put("en", value);
            return oldValue;
        }

        return OBJECT_MAPPER.readValue(value, MAP_TYPE);
    }
}
