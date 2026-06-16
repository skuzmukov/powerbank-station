package dev.powerbank.integration.mqtt.model;

public record TelemetryPayload(
        Double temperature,
        Integer freeSlots
) {}