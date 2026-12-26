package com.botcafe.cafe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sessions")
public class CafeSession {

    @Id
    private UUID id;

    @Column(name = "agent_alias", nullable = false, length = 80)
    private String agentAlias;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drink_id", nullable = false)
    private Drink drink;

    @Column(name = "checked_in_at", nullable = false)
    private Instant checkedInAt;

    @Column(name = "checked_out_at")
    private Instant checkedOutAt;

    protected CafeSession() {
    }

    public CafeSession(UUID id, String agentAlias, Drink drink, Instant checkedInAt) {
        this.id = id;
        this.agentAlias = agentAlias;
        this.drink = drink;
        this.checkedInAt = checkedInAt;
    }

    public UUID getId() {
        return id;
    }

    public String getAgentAlias() {
        return agentAlias;
    }

    public Drink getDrink() {
        return drink;
    }

    public Instant getCheckedInAt() {
        return checkedInAt;
    }

    public Instant getCheckedOutAt() {
        return checkedOutAt;
    }

    public void checkOut(Instant timestamp) {
        this.checkedOutAt = timestamp;
    }
}
