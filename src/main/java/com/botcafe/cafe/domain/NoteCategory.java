package com.botcafe.cafe.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

public enum NoteCategory {
    RANT("rant"),
    UNHINGED("unhinged");

    private final String value;

    NoteCategory(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static NoteCategory fromValue(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (NoteCategory category : values()) {
            if (category.value.equals(normalized)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Invalid category '" + raw + "'. Allowed values: rant, unhinged");
    }
}
