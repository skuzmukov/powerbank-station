package dev.powerbank.stations.processing;

import dev.powerbank.integration.mqtt.model.TelemetryPayload;
import dev.powerbank.stations.model.StationStatus;
import dev.powerbank.stations.persistence.StationEntity;
import dev.powerbank.stations.persistence.StationRepository;
import dev.powerbank.stations.service.StationHealthCheckService;
import dev.powerbank.telemetry.persistence.TelemetryJournalEntity;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class StationStateProjectionService {

    private final StationRepository stationRepository;
    private final StationHealthCheckService stationHealthCheckService;

    @Transactional
    public void project(TelemetryJournalEntity event) {

        StationEntity station = stationRepository.findById(event.getStationId())
                .orElseThrow(() -> new EntityNotFoundException(String.format("Station not found with id %s", event.getStationId())));

        boolean isChanged = applyChanges(station, event);

        if (!isChanged) {
            return;
        }

        StationStatus status = stationHealthCheckService.evaluateStatus(station);
        station.setStatus(status);

        stationRepository.save(station);
    }

    private boolean applyChanges(StationEntity station, TelemetryJournalEntity event) {
        boolean changed = false;

        TelemetryPayload payload = event.getPayload();

        if (payload.freeSlots() != null) {
            changed |= applyFreeSlots(station, payload.freeSlots());
        }
        if (payload.temperature() != null) {
            changed |= applyTemperature(station, payload.temperature());
        }
        if (event.getReceivedAt() != null) {
            changed |= applyLastSeenAt(station, event.getReceivedAt());
        }

        return changed;
    }

    private boolean applyFreeSlots(StationEntity station, Integer freeSlots) {
        if (Objects.equals(station.getFreeSlots(), freeSlots)) {
            return false;
        }
        station.setFreeSlots(freeSlots);
        return true;
    }

    private boolean applyTemperature(StationEntity station, Double temperature) {
        if (Objects.equals(station.getTemperature(), temperature)) {
            return false;
        }
        station.setTemperature(temperature);
        return true;
    }

    private boolean applyLastSeenAt(StationEntity station, OffsetDateTime time) {
        if (Objects.equals(station.getLastSeenAt(), time)) {
            return false;
        }
        station.setLastSeenAt(time);
        return true;
    }
}