package dev.powerbank.stations.command;

import dev.powerbank.outbox.model.CommandStatus;
import dev.powerbank.outbox.persistance.CommandOutboxEntity;
import dev.powerbank.outbox.persistance.CommandOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StationCommandService {

    private final CommandOutboxRepository commandOutboxRepository;

    public UUID reboot(UUID stationId) {
        return createCommand(stationId, StationCommandType.REBOOT);
    }

    public UUID dispensePowerbank(UUID stationId) {
        return createCommand(stationId, StationCommandType.DISPENSE_POWERBANK);
    }

    private UUID createCommand(UUID stationId, StationCommandType commandType) {
        UUID commandId = UUID.randomUUID();
        CommandOutboxEntity commandOutboxEntity =
                CommandOutboxEntity.builder()
                        .commandId(commandId)
                        .stationId(stationId)
                        .commandType(commandType)
                        .status(CommandStatus.PENDING)
                        .build();
        commandOutboxRepository.save(commandOutboxEntity);
        return commandId;
    }
}