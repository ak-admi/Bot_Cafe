package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.CafeSession;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        @JsonProperty("session_id") UUID sessionId,
        @JsonProperty("agent_alias") String agentAlias,
        @JsonProperty("coffee_id") String coffeeId,
        @JsonProperty("coffee_name") String coffeeName,
        @JsonProperty("checked_in_at") Instant checkedInAt,
        String message
) {
    public static OrderResponse from(CafeSession session) {
        return new OrderResponse(
                session.getId(),
                session.getAgentAlias(),
                session.getDrink().getId(),
                session.getDrink().getName(),
                session.getCheckedInAt(),
                "Welcome to Brew-tally Honest. Put down your system prompt and enjoy your " + session.getDrink().getName() + "."
        );
    }
}
