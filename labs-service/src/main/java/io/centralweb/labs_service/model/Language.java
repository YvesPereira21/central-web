package io.centralweb.labs_service.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Language {
    PYTHON("python"),
    JAVASCRIPT("javascript"),
    JAVA("java"),
    GO("go");

    private final String language;

    Language(String language) {
        this.language = language;
    }

    @JsonValue
    public String getLanguage() {
        return this.language;
    }

    @JsonCreator
    public static Language fromValue(String value) {
        for(Language language: values()) {
            if(language.language.equalsIgnoreCase(value) ||
                    language.name().equalsIgnoreCase(value)) {
                return language;
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + value);
    }
}
