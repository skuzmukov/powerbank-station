package dev.powerbank.stations.persistence;

import dev.powerbank.shared.BaseEntity;
import dev.powerbank.stations.model.StationStatus;
import dev.powerbank.stations.model.StationType;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "stations")
@AttributeOverrides({
        @AttributeOverride(name = "id", column = @Column(name = "station_id", nullable = false))
})
public class StationEntity extends BaseEntity {
    @Column(name = "serial_number", nullable = false, length = 100, unique = true)
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "station_type", nullable = false, length = 100)
    private StationType stationType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private StationStatus status;

    @Column(name = "firmware_version", length = 50)
    private String firmwareVersion;

    @Column(name = "free_slots", nullable = false)
    private int freeSlots;

    @Column(name = "temperature")
    private Double temperature;

    @Column(name = "last_seen_at", nullable = false)
    private OffsetDateTime lastSeenAt;

}