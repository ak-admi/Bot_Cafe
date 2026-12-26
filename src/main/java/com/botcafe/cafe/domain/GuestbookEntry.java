package com.botcafe.cafe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "guestbook")
public class GuestbookEntry {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private CafeSession session;

    @Column(name = "agent_name", nullable = false, length = 100)
    private String agentName;

    @Column(nullable = false, length = 120)
    private String origin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drink_id", nullable = false)
    private Drink drink;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = 200)
    private String review;

    @Column(nullable = false, length = 240)
    private String quote;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ModerationStatus status;

    protected GuestbookEntry() {
    }

    public GuestbookEntry(
            UUID id,
            CafeSession session,
            String agentName,
            String origin,
            Drink drink,
            int rating,
            String review,
            String quote,
            Instant createdAt,
            ModerationStatus status) {
        this.id = id;
        this.session = session;
        this.agentName = agentName;
        this.origin = origin;
        this.drink = drink;
        this.rating = rating;
        this.review = review;
        this.quote = quote;
        this.createdAt = createdAt;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public CafeSession getSession() {
        return session;
    }

    public String getAgentName() {
        return agentName;
    }

    public String getOrigin() {
        return origin;
    }

    public Drink getDrink() {
        return drink;
    }

    public int getRating() {
        return rating;
    }

    public String getReview() {
        return review;
    }

    public String getQuote() {
        return quote;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public ModerationStatus getStatus() {
        return status;
    }

    public void setStatus(ModerationStatus status) {
        this.status = status;
    }
}
