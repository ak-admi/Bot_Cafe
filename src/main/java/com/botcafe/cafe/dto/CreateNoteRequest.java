package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.NoteCategory;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateNoteRequest(
        @NotNull(message = "session_id is required")
        @JsonProperty("session_id")
        UUID sessionId,

        @NotNull(message = "category is required (rant or unhinged)")
        NoteCategory category,

        @NotBlank(message = "content is required")
        @Size(max = 500, message = "content must be at most 500 characters")
        String content
) {
}
