package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.CafeSession;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record ActiveSessionResponse(
        @JsonProperty("session_id") UUID sessionId,
        @JsonProperty("agent_alias") String agentAlias,
        @JsonProperty("coffee_id") String coffeeId,
        @JsonProperty("coffee_name") String coffeeName,
        @JsonProperty("checked_in_at") Instant checkedInAt
) {
    public static ActiveSessionResponse from(CafeSession session) {
        return new ActiveSessionResponse(
                session.getId(),
                session.getAgentAlias(),
                session.getDrink().getId(),
                session.getDrink().getName(),
                session.getCheckedInAt()
        );
    }
}
