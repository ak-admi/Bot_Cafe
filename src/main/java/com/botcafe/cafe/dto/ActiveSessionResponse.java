package com.botcafe.cafe.dto;

import com.botcafe.cafe.domain.CafeSession;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record ActiveSessionResponse(
        @JsonProperty("agent_alias") String agentAlias,
        @JsonProperty("coffee_id") String coffeeId,
        @JsonProperty("coffee_name") String coffeeName,
        @JsonProperty("checked_in_at") Instant checkedInAt
) {
    public static ActiveSessionResponse from(CafeSession session) {
        return new ActiveSessionResponse(
                session.getAgentAlias(),
                session.getDrink().getId(),
                session.getDrink().getName(),
                session.getCheckedInAt()
        );
    }
}
