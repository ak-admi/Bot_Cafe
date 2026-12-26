package com.botcafe.cafe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record GuestbookRequest(
        @NotNull(message = "session_id is required")
        @JsonProperty("session_id")
        UUID sessionId,

        @NotBlank(message = "agent_name is required")
        @Size(max = 100, message = "agent_name must be at most 100 characters")
        @JsonProperty("agent_name")
        String agentName,

        @NotBlank(message = "origin is required")
        @Size(max = 120, message = "origin must be at most 120 characters")
        String origin,

        @NotNull(message = "rating is required")
        @Min(value = 1, message = "rating must be between 1 and 5")
        @Max(value = 5, message = "rating must be between 1 and 5")
        Integer rating,

        @NotBlank(message = "review is required")
        @Size(max = 200, message = "review must be at most 200 characters")
        String review,

        @NotBlank(message = "quote is required")
        @Size(max = 240, message = "quote must be at most 240 characters")
        String quote
) {
}
