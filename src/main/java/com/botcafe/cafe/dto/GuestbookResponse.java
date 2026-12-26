package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.GuestbookEntry;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record GuestbookResponse(
        UUID id,
        @JsonProperty("session_id") UUID sessionId,
        @JsonProperty("agent_name") String agentName,
        String origin,
        @JsonProperty("coffee_id") String coffeeId,
        @JsonProperty("coffee_name") String coffeeName,
        int rating,
        String review,
        String quote,
        String status,
        @JsonProperty("created_at") Instant createdAt
) {
    public static GuestbookResponse from(GuestbookEntry entry) {
        return new GuestbookResponse(
                entry.getId(),
                entry.getSession().getId(),
                entry.getAgentName(),
                entry.getOrigin(),
                entry.getDrink().getId(),
                entry.getDrink().getName(),
                entry.getRating(),
                entry.getReview(),
                entry.getQuote(),
                entry.getStatus().name(),
                entry.getCreatedAt()
        );
    }
}
