package dev.powerbank.telemetry.ingestion;

import dev.powerbank.integration.mqtt.mapper.TelemetryMapper;
import dev.powerbank.integration.mqtt.model.TelemetryMessage;
import dev.powerbank.telemetry.persistence.TelemetryJournalEntity;
import dev.powerbank.telemetry.persistence.TelemetryJournalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelemetryIngestionService {

    private final TelemetryJournalRepository repository;
    private final TelemetryMapper mapper;

    public void consume(TelemetryMessage message) {
        try {
            TelemetryJournalEntity entity = mapper.toTelemetryJournalEntity(message);
            repository.save(entity);

        } catch (DataIntegrityViolationException e) {
            // TODO log duplicate message
        }
    }
}