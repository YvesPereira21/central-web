package io.centralweb.labs_service.config;

import io.centralweb.labs_service.model.Difficulty;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DifficultyConverter implements AttributeConverter<Difficulty, String> {

    @Override
    public String convertToDatabaseColumn(Difficulty difficulty) {
        return difficulty != null ? difficulty.getDifficulty() : null;
    }

    @Override
    public Difficulty convertToEntityAttribute(String value) {
        return value != null ? Difficulty.fromValue(value) : null;
    }
}
