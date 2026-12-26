package com.botcafe.cafe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotBlank(message = "alias is required")
        @Size(max = 80, message = "alias must be at most 80 characters")
        String alias,

        @NotBlank(message = "coffee_id is required")
        @Size(max = 64, message = "coffee_id must be at most 64 characters")
        @JsonProperty("coffee_id")
        String coffeeId
) {
}
