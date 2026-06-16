package dev.powerbank.outbox.persistance;

import dev.powerbank.outbox.model.CommandStatus;
import dev.powerbank.shared.BaseEntity;
import dev.powerbank.stations.command.StationCommandType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "command_outbox")
public class CommandOutboxEntity extends BaseEntity {
    @Column(name = "station_id", nullable = false)
    private UUID stationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "command_type", nullable = false, length = 64)
    private StationCommandType commandType;

    @Column(name = "command_id", nullable = false, unique = true)
    private UUID commandId;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "payload")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private CommandStatus status;

    @Column(name = "sent_at")
    private OffsetDateTime sentAt;

    @Column(name = "acked_at")
    private OffsetDateTime ackedAt;

}