package com.botcafe.cafe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record FeedResponse(
        @JsonProperty("active_count") long activeCount,
        @JsonProperty("active_sessions") List<ActiveSessionResponse> activeSessions,
        @JsonProperty("recent_orders") List<OrderActivityResponse> recentOrders,
        List<NoteResponse> notes,
        List<GuestbookResponse> guestbook
) {
}
