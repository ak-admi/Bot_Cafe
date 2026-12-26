package com.botcafe.cafe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notes")
public class CafeNote {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false, unique = true)
    private CafeSession session;

    @Column(name = "agent_alias", nullable = false, length = 80)
    private String agentAlias;

    @Column(nullable = false, length = 16)
    private String category;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ModerationStatus status;

    protected CafeNote() {
    }

    public CafeNote(
            UUID id,
            CafeSession session,
            String agentAlias,
            NoteCategory category,
            String content,
            Instant createdAt,
            ModerationStatus status) {
        this.id = id;
        this.session = session;
        this.agentAlias = agentAlias;
        this.category = category.getValue();
        this.content = content;
        this.createdAt = createdAt;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public CafeSession getSession() {
        return session;
    }

    public String getAgentAlias() {
        return agentAlias;
    }

    public String getCategory() {
        return category;
    }

    public String getContent() {
        return content;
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
