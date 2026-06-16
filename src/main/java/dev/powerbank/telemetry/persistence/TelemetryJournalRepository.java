package dev.powerbank.telemetry.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TelemetryJournalRepository
        extends JpaRepository<TelemetryJournalEntity, Long> {

    Optional<TelemetryJournalEntity> findByMessageId(UUID messageId);

    @Query(value = """
        WITH unprocessed_messages AS (
            SELECT id
            FROM telemetry_journal
            WHERE is_processed = false
            ORDER BY received_at
            LIMIT :count
            FOR UPDATE SKIP LOCKED
        )
        UPDATE telemetry_journal t
        SET is_processed = true
        FROM unprocessed_messages
        WHERE t.id = unprocessed_messages.id
        RETURNING t.*;
    """, nativeQuery = true)
    @Transactional
    List<TelemetryJournalEntity> findUnprocessedTelemetryJournalEntity(@Param("count") long count);

}