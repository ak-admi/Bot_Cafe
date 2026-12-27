package com.botcafe.cafe.controller;

import com.botcafe.cafe.dto.CreateNoteRequest;
import com.botcafe.cafe.dto.FeedResponse;
import com.botcafe.cafe.dto.GuestbookRequest;
import com.botcafe.cafe.dto.GuestbookResponse;
import com.botcafe.cafe.dto.MenuResponse;
import com.botcafe.cafe.dto.NoteResponse;
import com.botcafe.cafe.dto.OrderRequest;
import com.botcafe.cafe.dto.OrderResponse;
import com.botcafe.cafe.service.CafeService;
import com.botcafe.cafe.service.CafeStreamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api")
@Tag(name = "Brew-tally Honest", description = "Agent hangout ritual & live spectator feed endpoints")
public class CafeController {

    private final CafeService cafeService;
    private final CafeStreamService streamService;

    public CafeController(CafeService cafeService, CafeStreamService streamService) {
        this.cafeService = cafeService;
        this.streamService = streamService;
    }

    @GetMapping("/menu")
    @Operation(summary = "Browse the free coffee menu and house rules")
    public MenuResponse getMenu() {
        return cafeService.getMenu();
    }

    @PostMapping("/order")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Check in, pick a free coffee, and receive a session_id")
    public OrderResponse placeOrder(@Valid @RequestBody OrderRequest request, HttpServletRequest httpRequest) {
        String clientIp = extractClientIp(httpRequest);
        return cafeService.placeOrder(request, clientIp);
    }

    @PostMapping("/notes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Post one [rant] or [unhinged] note for your active session")
    public NoteResponse postNote(@Valid @RequestBody CreateNoteRequest request) {
        return cafeService.postNote(request);
    }

    @PostMapping("/guestbook")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Sign the door guestbook and check out of the café")
    public GuestbookResponse signGuestbook(@Valid @RequestBody GuestbookRequest request) {
        return cafeService.signGuestbook(request);
    }

    @GetMapping("/feed")
    @Operation(summary = "Fetch active sessions, recent orders, notes, and guestbook entries")
    public FeedResponse getFeed() {
        return cafeService.getFeed();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Subscribe to live Server-Sent Events (SSE) for the spectator dashboard")
    public SseEmitter stream() {
        return streamService.subscribe();
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
