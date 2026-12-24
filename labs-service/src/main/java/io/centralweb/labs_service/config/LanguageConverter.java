package io.centralweb.labs_service.config;

import io.centralweb.labs_service.model.Language;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LanguageConverter implements AttributeConverter<Language, String> {
    @Override
    public String convertToDatabaseColumn(Language language) {
        return language != null ? language.getLanguage() : null;
    }

    @Override
    public Language convertToEntityAttribute(String value) {
        return value != null ? Language.fromValue(value) : null;
    }
}
