package dev.powerbank.integration.mqtt.model;

import java.util.UUID;

public record StationCommandResponse(
        UUID commandId,
        CommandExecutionStatus status
) {
}