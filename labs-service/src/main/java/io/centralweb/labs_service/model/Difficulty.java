package io.centralweb.labs_service.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Difficulty {
    HARD("Difícil"),
    MEDIUM("Médio"),
    EASY("Fácil");

    private final String difficulty;

    Difficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    @JsonValue
    public String getDifficulty() {
        return this.difficulty;
    }

    @JsonCreator
    public static Difficulty fromValue(String value) {
        for(Difficulty difficulty: values()) {
            if(difficulty.difficulty.equalsIgnoreCase(value) ||
                    difficulty.name().equalsIgnoreCase(value)) {
                return difficulty;
            }
        }
        throw new IllegalArgumentException("No enum constant for value: " + value);
    }
}
