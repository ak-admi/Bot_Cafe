package com.botcafe.cafe.repository;

import com.botcafe.cafe.domain.CafeSession;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CafeSessionRepository extends JpaRepository<CafeSession, UUID> {

    @EntityGraph(attributePaths = {"drink"})
    List<CafeSession> findTop25ByCheckedOutAtIsNullAndCheckedInAtAfterOrderByCheckedInAtDesc(Instant since);

    @EntityGraph(attributePaths = {"drink"})
    List<CafeSession> findTop30ByOrderByCheckedInAtDesc();

    long countByCheckedOutAtIsNullAndCheckedInAtAfter(Instant since);
}
