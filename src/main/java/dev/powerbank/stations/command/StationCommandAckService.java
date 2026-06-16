package dev.powerbank.stations.command;

import dev.powerbank.integration.mqtt.model.CommandExecutionStatus;
import dev.powerbank.outbox.model.CommandStatus;
import dev.powerbank.outbox.persistance.CommandOutboxEntity;
import dev.powerbank.outbox.persistance.CommandOutboxRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StationCommandAckService {

    private final CommandOutboxRepository commandOutboxRepository;

    @Transactional
    public void processAck(UUID commandId, CommandExecutionStatus status) {
        CommandOutboxEntity command = commandOutboxRepository.findByCommandId(commandId)
                .orElseThrow(() -> new EntityNotFoundException("Command not found: " + commandId));

        if (command.getStatus() == CommandStatus.ACKED || command.getStatus() == CommandStatus.FAILED) {
            return;
        }
        command.setAckedAt(OffsetDateTime.now());
        if (CommandExecutionStatus.SUCCESS == status) {
            command.setStatus(CommandStatus.ACKED);
        } else {
            command.setStatus(CommandStatus.FAILED);
        }
        commandOutboxRepository.save(command);
    }
}