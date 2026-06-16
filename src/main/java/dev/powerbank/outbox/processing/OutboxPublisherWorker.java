package dev.powerbank.outbox.processing;

import dev.powerbank.outbox.config.OutboxWorkerConfig;
import dev.powerbank.outbox.persistance.CommandOutboxEntity;
import dev.powerbank.outbox.persistance.CommandOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxPublisherWorker {

    private final CommandOutboxRepository commandOutboxRepository;
    private final OutboxWorkerConfig config;
    private final CommandOutboxProcessor processor;

    @Scheduled(fixedDelayString = "${outbox.worker.fixed-delay-ms}")
    public void processCommands() {
        List<CommandOutboxEntity> commandOutboxEntities = commandOutboxRepository.findPendingCommandOutboxEntities(config.batchSize(), config.maxRetries());

        for (CommandOutboxEntity command : commandOutboxEntities) {
            processor.publishCommand(command);
        }
    }
}