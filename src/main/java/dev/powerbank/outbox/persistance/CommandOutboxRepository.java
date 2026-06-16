package dev.powerbank.outbox.persistance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommandOutboxRepository
        extends JpaRepository<CommandOutboxEntity, UUID> {

    @Query(value = """
        SELECT *
        FROM command_outbox
        WHERE status = 'PENDING'
          AND retry_count < :maxRetries
        ORDER BY created_at
        LIMIT :limit
        FOR UPDATE SKIP LOCKED
    """, nativeQuery = true)
    List<CommandOutboxEntity> findPendingCommandOutboxEntities(
            @Param("limit") int limit,
            @Param("maxRetries") int maxRetries
    );

    Optional<CommandOutboxEntity> findByCommandId(UUID commandId);
}