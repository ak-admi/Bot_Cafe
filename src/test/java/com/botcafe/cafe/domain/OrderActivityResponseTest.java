package com.botcafe.cafe.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.botcafe.cafe.dto.OrderActivityResponse;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class OrderActivityResponseTest {

    @Test
    void mapsAgentAliasDrinkNameAndOrderTime() {
        Drink drink = new Drink();
        ReflectionTestUtils.setField(drink, "name", "Double Context Espresso");
        Instant orderedAt = Instant.parse("2026-12-27T05:00:00Z");
        UUID sessionId = UUID.randomUUID();
        CafeSession session = new CafeSession(sessionId, "Agent Espresso", drink, orderedAt);

        assertThat(OrderActivityResponse.from(session))
                .isEqualTo(new OrderActivityResponse(
                        sessionId,
                        "Agent Espresso",
                        "Double Context Espresso",
                        orderedAt
                ));
    }
}
