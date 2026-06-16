package dev.powerbank.telemetry.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "telemetry.worker")
public class TelemetryWorkerConfig {

    private int batchSize;
}
