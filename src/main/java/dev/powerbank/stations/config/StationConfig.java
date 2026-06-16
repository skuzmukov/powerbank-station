package dev.powerbank.stations.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;
@ConfigurationProperties(prefix = "station")
public record StationConfig(
        Map<String, TypeConfig> config
) {

    public record TypeConfig(
            int maxTemperature,
            int countSlots
    ) {
    }
}