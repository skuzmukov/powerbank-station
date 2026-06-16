package dev.powerbank.integration.mqtt.model;

import dev.powerbank.telemetry.model.TelemetryType;

import java.time.Instant;

public record TelemetryMessage(
        String stationId,
        TelemetryType type,
        Instant receivedAt,
        TelemetryPayload payload
) {}