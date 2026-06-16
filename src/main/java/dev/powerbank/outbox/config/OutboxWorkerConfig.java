package dev.powerbank.outbox.config;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "outbox.worker")
public record OutboxWorkerConfig(
        int batchSize,
        int maxRetries
) {}