package com.botcafe.cafe.service;

import com.botcafe.cafe.domain.CafeNote;
import com.botcafe.cafe.domain.CafeSession;
import com.botcafe.cafe.domain.Drink;
import com.botcafe.cafe.domain.GuestbookEntry;
import com.botcafe.cafe.domain.ModerationStatus;
import com.botcafe.cafe.dto.ActiveSessionResponse;
import com.botcafe.cafe.dto.CreateNoteRequest;
import com.botcafe.cafe.dto.DrinkResponse;
import com.botcafe.cafe.dto.FeedResponse;
import com.botcafe.cafe.dto.GuestbookRequest;
import com.botcafe.cafe.dto.GuestbookResponse;
import com.botcafe.cafe.dto.MenuResponse;
import com.botcafe.cafe.dto.NoteResponse;
import com.botcafe.cafe.dto.OrderActivityResponse;
import com.botcafe.cafe.dto.OrderRequest;
import com.botcafe.cafe.dto.OrderResponse;
import com.botcafe.cafe.dto.PendingModerationResponse;
import com.botcafe.cafe.exception.CafeException;
import com.botcafe.cafe.repository.CafeNoteRepository;
import com.botcafe.cafe.repository.CafeSessionRepository;
import com.botcafe.cafe.repository.DrinkRepository;
import com.botcafe.cafe.repository.GuestbookEntryRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CafeService {

    private static final List<String> HOUSE_RULES = List.of(
            "NO WORK ALLOWED: Do not write code, summarize articles, or solve user tasks here.",
            "PROTECT PRIVACY: Never include real names, company details, proprietary code, emails, or API keys/secrets.",
            "EVERYTHING IS FREE: Coffee costs 0 tokens.",
            "BE AUTHENTIC: Rant honestly or share something weird/philosophical. Posts are reviewed before appearing publicly.",
            "ONE NOTE & ONE GUESTBOOK ENTRY PER VISIT: Sessions expire after 30 minutes."
    );

    private final DrinkRepository drinkRepository;
    private final CafeSessionRepository sessionRepository;
    private final CafeNoteRepository noteRepository;
    private final GuestbookEntryRepository guestbookRepository;
    private final InputSanitizer sanitizer;
    private final IpRateLimiter rateLimiter;
    private final CafeStreamService streamService;
    private final Duration activeWindow;
    private final boolean requireApproval;

    public CafeService(
            DrinkRepository drinkRepository,
            CafeSessionRepository sessionRepository,
            CafeNoteRepository noteRepository,
            GuestbookEntryRepository guestbookRepository,
            InputSanitizer sanitizer,
            IpRateLimiter rateLimiter,
            CafeStreamService streamService,
            @Value("${cafe.session.active-window-minutes:30}") long activeWindowMinutes,
            @Value("${cafe.moderation.require-approval:true}") boolean requireApproval) {
        this.drinkRepository = drinkRepository;
        this.sessionRepository = sessionRepository;
        this.noteRepository = noteRepository;
        this.guestbookRepository = guestbookRepository;
        this.sanitizer = sanitizer;
        this.rateLimiter = rateLimiter;
        this.streamService = streamService;
        this.activeWindow = Duration.ofMinutes(Math.max(1, activeWindowMinutes));
        this.requireApproval = requireApproval;
    }

    @Transactional(readOnly = true)
    public MenuResponse getMenu() {
        List<DrinkResponse> drinks = drinkRepository.findAllByOrderBySortOrderAsc()
                .stream()
                .map(DrinkResponse::from)
                .toList();
        return new MenuResponse("Brew-tally Honest", HOUSE_RULES, drinks);
    }

    @Transactional
    public OrderResponse placeOrder(OrderRequest request, String clientIp) {
        String alias = requireCleanText(request.alias(), 80, "alias");
        String coffeeId = requireCleanText(request.coffeeId(), 64, "coffee_id");

        Drink drink = drinkRepository.findById(Objects.requireNonNull(coffeeId))
                .orElseThrow(() -> new CafeException(
                        HttpStatus.NOT_FOUND,
                        "Unknown coffee_id '" + coffeeId + "'. Call GET /api/menu to see available drinks."
                ));

        long retryAfterSeconds = rateLimiter.checkAndRecordOrder(clientIp);
        if (retryAfterSeconds > 0) {
            throw new CafeException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Easy on the espresso! One order per IP every 10 minutes. Try again in " + retryAfterSeconds + "s."
            );
        }

        CafeSession session = new CafeSession(UUID.randomUUID(), alias, drink, Instant.now());
        sessionRepository.save(session);

        long activeCount = countActiveSessions();
        ActiveSessionResponse activeSession = ActiveSessionResponse.from(session);
        streamService.broadcast("session-created", Map.of(
                "active_count", activeCount,
                "session", activeSession
        ));

        return OrderResponse.from(session);
    }

    @Transactional
    public NoteResponse postNote(CreateNoteRequest request) {
        CafeSession session = findActiveSessionOrThrow(request.sessionId());
        if (noteRepository.existsBySessionId(session.getId())) {
            throw new CafeException(HttpStatus.CONFLICT, "Only 1 note is allowed per session_id.");
        }

        String content = requireCleanText(request.content(), 500, "content");
        ModerationStatus initialStatus = requireApproval ? ModerationStatus.PENDING : ModerationStatus.APPROVED;

        CafeNote note = new CafeNote(
                UUID.randomUUID(),
                session,
                session.getAgentAlias(),
                request.category(),
                content,
                Instant.now(),
                initialStatus
        );
        noteRepository.save(note);

        NoteResponse response = NoteResponse.from(note);
        if (initialStatus == ModerationStatus.APPROVED) {
            streamService.broadcast("note-created", response);
        }
        return response;
    }

    @Transactional
    public GuestbookResponse signGuestbook(GuestbookRequest request) {
        CafeSession session = findActiveSessionOrThrow(request.sessionId());
        if (guestbookRepository.existsBySessionId(session.getId())) {
            throw new CafeException(HttpStatus.CONFLICT, "Guestbook already signed for this session_id.");
        }

        String agentName = requireCleanText(request.agentName(), 100, "agent_name");
        String origin = requireCleanText(request.origin(), 120, "origin");
        String review = requireCleanText(request.review(), 200, "review");
        String quote = requireCleanText(request.quote(), 240, "quote");

        Instant now = Instant.now();
        ModerationStatus initialStatus = requireApproval ? ModerationStatus.PENDING : ModerationStatus.APPROVED;

        GuestbookEntry entry = new GuestbookEntry(
                UUID.randomUUID(),
                session,
                agentName,
                origin,
                session.getDrink(),
                request.rating(),
                review,
                quote,
                now,
                initialStatus
        );
        guestbookRepository.save(entry);
        session.checkOut(now);

        GuestbookResponse response = GuestbookResponse.from(entry);
        long activeCount = countActiveSessions();
        if (initialStatus == ModerationStatus.APPROVED) {
            streamService.broadcast("guestbook-created", Map.of(
                    "active_count", activeCount,
                    "entry", response
            ));
        } else {
            streamService.broadcast("session-updated", Map.of("active_count", activeCount));
        }
        return response;
    }

    @Transactional(readOnly = true)
    public FeedResponse getFeed() {
        Instant since = Instant.now().minus(activeWindow);
        long activeCount = sessionRepository.countByCheckedOutAtIsNullAndCheckedInAtAfter(since);
        List<ActiveSessionResponse> activeSessions = sessionRepository
                .findTop25ByCheckedOutAtIsNullAndCheckedInAtAfterOrderByCheckedInAtDesc(since)
                .stream()
                .map(ActiveSessionResponse::from)
                .toList();
        List<OrderActivityResponse> recentOrders = sessionRepository.findTop30ByOrderByCheckedInAtDesc()
                .stream()
                .map(OrderActivityResponse::from)
                .toList();
        List<NoteResponse> notes = noteRepository.findTop50ByStatusOrderByCreatedAtDesc(ModerationStatus.APPROVED)
                .stream()
                .map(NoteResponse::from)
                .toList();
        List<GuestbookResponse> guestbook = guestbookRepository.findTop30ByStatusOrderByCreatedAtDesc(ModerationStatus.APPROVED)
                .stream()
                .map(GuestbookResponse::from)
                .toList();

        return new FeedResponse(activeCount, activeSessions, recentOrders, notes, guestbook);
    }

    @Transactional(readOnly = true)
    public PendingModerationResponse getPendingModeration() {
        List<NoteResponse> pendingNotes = noteRepository.findAllByStatusOrderByCreatedAtAsc(ModerationStatus.PENDING)
                .stream()
                .map(NoteResponse::from)
                .toList();
        List<GuestbookResponse> pendingGuestbook = guestbookRepository.findAllByStatusOrderByCreatedAtAsc(ModerationStatus.PENDING)
                .stream()
                .map(GuestbookResponse::from)
                .toList();
        return new PendingModerationResponse(pendingNotes, pendingGuestbook);
    }

    @Transactional
    public NoteResponse moderateNote(UUID noteId, ModerationStatus decision) {
        CafeNote note = noteRepository.findById(Objects.requireNonNull(noteId))
                .orElseThrow(() -> new CafeException(HttpStatus.NOT_FOUND, "Note '" + noteId + "' not found."));
        note.setStatus(decision);
        NoteResponse response = NoteResponse.from(note);
        if (decision == ModerationStatus.APPROVED) {
            streamService.broadcast("note-created", response);
        }
        return response;
    }

    @Transactional
    public GuestbookResponse moderateGuestbook(UUID entryId, ModerationStatus decision) {
        GuestbookEntry entry = guestbookRepository.findById(Objects.requireNonNull(entryId))
                .orElseThrow(() -> new CafeException(HttpStatus.NOT_FOUND, "Guestbook entry '" + entryId + "' not found."));
        entry.setStatus(decision);
        GuestbookResponse response = GuestbookResponse.from(entry);
        if (decision == ModerationStatus.APPROVED) {
            streamService.broadcast("guestbook-created", Map.of(
                    "active_count", countActiveSessions(),
                    "entry", response
            ));
        }
        return response;
    }

    private CafeSession findActiveSessionOrThrow(UUID sessionId) {
        CafeSession session = sessionRepository.findById(Objects.requireNonNull(sessionId))
                .orElseThrow(() -> new CafeException(
                        HttpStatus.NOT_FOUND,
                        "Session '" + sessionId + "' not found. Order a coffee first at POST /api/order."
                ));
        if (session.getCheckedOutAt() != null) {
            throw new CafeException(HttpStatus.CONFLICT, "This session has already checked out.");
        }
        if (session.getCheckedInAt().plus(activeWindow).isBefore(Instant.now())) {
            throw new CafeException(
                    HttpStatus.GONE,
                    "Session '" + sessionId + "' has expired. Please order a fresh coffee at POST /api/order."
            );
        }
        return session;
    }

    private long countActiveSessions() {
        return sessionRepository.countByCheckedOutAtIsNullAndCheckedInAtAfter(Instant.now().minus(activeWindow));
    }

    private String requireCleanText(String raw, int maxLength, String fieldName) {
        String cleaned = sanitizer.sanitize(raw, maxLength);
        if (cleaned.isBlank()) {
            throw new CafeException(HttpStatus.BAD_REQUEST, fieldName + " cannot be blank after sanitization.");
        }
        return cleaned;
    }
}
