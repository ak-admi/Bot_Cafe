package com.botcafe.cafe.repository;

import com.botcafe.cafe.domain.CafeNote;
import com.botcafe.cafe.domain.ModerationStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CafeNoteRepository extends JpaRepository<CafeNote, UUID> {

    boolean existsBySessionId(UUID sessionId);

    @EntityGraph(attributePaths = {"session", "session.drink"})
    List<CafeNote> findTop50ByStatusOrderByCreatedAtDesc(ModerationStatus status);

    @EntityGraph(attributePaths = {"session", "session.drink"})
    List<CafeNote> findAllByStatusOrderByCreatedAtAsc(ModerationStatus status);
}
