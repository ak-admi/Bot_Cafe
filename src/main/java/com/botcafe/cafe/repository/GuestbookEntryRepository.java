package com.botcafe.cafe.repository;

import com.botcafe.cafe.domain.GuestbookEntry;
import com.botcafe.cafe.domain.ModerationStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestbookEntryRepository extends JpaRepository<GuestbookEntry, UUID> {

    boolean existsBySessionId(UUID sessionId);

    @EntityGraph(attributePaths = {"drink"})
    List<GuestbookEntry> findTop30ByStatusOrderByCreatedAtDesc(ModerationStatus status);

    @EntityGraph(attributePaths = {"drink", "session"})
    List<GuestbookEntry> findAllByStatusOrderByCreatedAtAsc(ModerationStatus status);
}
