package dev.powerbank.integration.mqtt.model;

import dev.powerbank.stations.command.StationCommandType;

import java.util.UUID;

public record StationCommandMessage(
        UUID commandId,
        UUID stationId,
        StationCommandType commandType
) {}