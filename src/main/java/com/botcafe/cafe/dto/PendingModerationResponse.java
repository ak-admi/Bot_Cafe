package com.botcafe.cafe.dto;

import java.util.List;

public record PendingModerationResponse(
        List<NoteResponse> notes,
        List<GuestbookResponse> guestbook
) {
}
