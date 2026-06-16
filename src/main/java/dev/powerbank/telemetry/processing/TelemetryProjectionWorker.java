package dev.powerbank.telemetry.processing;

import dev.powerbank.stations.processing.StationStateProjectionService;
import dev.powerbank.telemetry.config.TelemetryWorkerConfig;
import dev.powerbank.telemetry.persistence.TelemetryJournalEntity;
import dev.powerbank.telemetry.persistence.TelemetryJournalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class TelemetryProjectionWorker {

    private final TelemetryJournalRepository telemetryJournalRepository;
    private final TelemetryWorkerConfig telemetryWorkerConfig;
    private final StationStateProjectionService stationStateProjectionService;

    @Scheduled(fixedDelayString = "${telemetry.worker.fixed-delay-ms}")
    public void processTelemetry() {
        List<TelemetryJournalEntity> unprocessedTelemetryJournalEntities =
                telemetryJournalRepository.findUnprocessedTelemetryJournalEntity(telemetryWorkerConfig.getBatchSize());

        if (unprocessedTelemetryJournalEntities.isEmpty()) {
            return;
        }

        for (TelemetryJournalEntity entity : unprocessedTelemetryJournalEntities) {
            try {
                stationStateProjectionService.project(entity);
            } catch (Exception e) {
                // todo log debug
            }
        }
    }
}
