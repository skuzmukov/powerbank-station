package dev.powerbank.outbox.processing;

import dev.powerbank.integration.mqtt.publisher.MqttCommandPublisher;
import dev.powerbank.outbox.config.OutboxWorkerConfig;
import dev.powerbank.outbox.model.CommandStatus;
import dev.powerbank.outbox.persistance.CommandOutboxEntity;
import dev.powerbank.outbox.persistance.CommandOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CommandOutboxProcessor {

    private final CommandOutboxRepository repository;
    private final MqttCommandPublisher publisher;
    private final OutboxWorkerConfig config;

    @Transactional
    public void publishCommand(CommandOutboxEntity command) {
        try {
            publisher.publish(command);
            command.setStatus(CommandStatus.SENT);
            command.setSentAt(OffsetDateTime.now());
        } catch (Exception ex) {
            int retry = command.getRetryCount() + 1;
            command.setRetryCount(retry);
            if (retry >= config.maxRetries()) {
                command.setStatus(CommandStatus.FAILED);
            } else {
                command.setStatus(CommandStatus.PENDING);
            }
        }
        repository.save(command);
    }
}