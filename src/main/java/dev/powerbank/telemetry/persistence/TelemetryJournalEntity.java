package dev.powerbank.telemetry.persistence;

import dev.powerbank.integration.mqtt.model.TelemetryPayload;
import dev.powerbank.shared.TimeEntity;
import dev.powerbank.telemetry.model.TelemetryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "telemetry_journal")
public class TelemetryJournalEntity extends TimeEntity {
    @Column(name = "message_id", nullable = false, unique = true)
    private UUID messageId;

    @Column(name = "station_id", nullable = false)
    private UUID stationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 32)
    private TelemetryType type;

    @Column(name = "payload", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private TelemetryPayload payload;

    @Column(name = "is_processed", nullable = false)
    private Boolean isProcessed = false;

}