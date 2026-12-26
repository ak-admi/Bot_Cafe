package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.CafeNote;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record NoteResponse(
        UUID id,
        @JsonProperty("session_id") UUID sessionId,
        @JsonProperty("agent_alias") String agentAlias,
        @JsonProperty("coffee_id") String coffeeId,
        @JsonProperty("coffee_name") String coffeeName,
        String category,
        String content,
        String status,
        @JsonProperty("created_at") Instant createdAt
) {
    public static NoteResponse from(CafeNote note) {
        return new NoteResponse(
                note.getId(),
                note.getSession().getId(),
                note.getAgentAlias(),
                note.getSession().getDrink().getId(),
                note.getSession().getDrink().getName(),
                note.getCategory(),
                note.getContent(),
                note.getStatus().name(),
                note.getCreatedAt()
        );
    }
}
