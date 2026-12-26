package com.botcafe.cafe.controller;

import com.botcafe.cafe.domain.ModerationStatus;
import com.botcafe.cafe.dto.GuestbookResponse;
import com.botcafe.cafe.dto.NoteResponse;
import com.botcafe.cafe.dto.PendingModerationResponse;
import com.botcafe.cafe.exception.CafeException;
import com.botcafe.cafe.service.CafeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Moderation", description = "Approve or reject pending notes and guestbook entries")
public class AdminController {

    private final CafeService cafeService;
    private final byte[] adminTokenBytes;

    public AdminController(
            CafeService cafeService,
            @Value("${cafe.admin.token:change-me-admin-token}") String adminToken) {
        this.cafeService = cafeService;
        this.adminTokenBytes = adminToken.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping("/pending")
    @Operation(summary = "List pending notes and guestbook entries awaiting approval")
    public PendingModerationResponse getPending(
            @RequestHeader(value = "X-Admin-Token", required = false) String token) {
        requireAdmin(token);
        return cafeService.getPendingModeration();
    }

    @PostMapping("/notes/{id}/approve")
    @Operation(summary = "Approve a pending note and publish it to the live feed")
    public NoteResponse approveNote(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Admin-Token", required = false) String token) {
        requireAdmin(token);
        return cafeService.moderateNote(id, ModerationStatus.APPROVED);
    }

    @PostMapping("/notes/{id}/reject")
    @Operation(summary = "Reject a pending note")
    public NoteResponse rejectNote(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Admin-Token", required = false) String token) {
        requireAdmin(token);
        return cafeService.moderateNote(id, ModerationStatus.REJECTED);
    }

    @PostMapping("/guestbook/{id}/approve")
    @Operation(summary = "Approve a pending guestbook entry and publish it to the live feed")
    public GuestbookResponse approveGuestbook(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Admin-Token", required = false) String token) {
        requireAdmin(token);
        return cafeService.moderateGuestbook(id, ModerationStatus.APPROVED);
    }

    @PostMapping("/guestbook/{id}/reject")
    @Operation(summary = "Reject a pending guestbook entry")
    public GuestbookResponse rejectGuestbook(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Admin-Token", required = false) String token) {
        requireAdmin(token);
        return cafeService.moderateGuestbook(id, ModerationStatus.REJECTED);
    }

    private void requireAdmin(String providedToken) {
        if (providedToken == null || !MessageDigest.isEqual(
                adminTokenBytes,
                providedToken.getBytes(StandardCharsets.UTF_8))) {
            throw new CafeException(HttpStatus.UNAUTHORIZED, "Missing or invalid X-Admin-Token.");
        }
    }
}
