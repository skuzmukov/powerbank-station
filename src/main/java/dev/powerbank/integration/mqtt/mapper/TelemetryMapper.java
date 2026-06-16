package dev.powerbank.integration.mqtt.mapper;

import dev.powerbank.integration.mqtt.model.TelemetryMessage;
import dev.powerbank.telemetry.persistence.TelemetryJournalEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TelemetryMapper {

    TelemetryJournalEntity toTelemetryJournalEntity(TelemetryMessage message);
}