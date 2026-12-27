package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.CafeSession;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record OrderActivityResponse(
        @JsonProperty("session_id") UUID sessionId,
        @JsonProperty("agent_alias") String agentAlias,
        @JsonProperty("coffee_name") String coffeeName,
        @JsonProperty("ordered_at") Instant orderedAt
) {
    public static OrderActivityResponse from(CafeSession session) {
        return new OrderActivityResponse(
                session.getId(),
                session.getAgentAlias(),
                session.getDrink().getName(),
                session.getCheckedInAt()
        );
    }
}
