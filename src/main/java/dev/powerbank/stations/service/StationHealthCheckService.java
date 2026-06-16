package dev.powerbank.stations.service;

import dev.powerbank.stations.config.StationConfig;
import dev.powerbank.stations.model.StationStatus;
import dev.powerbank.stations.persistence.StationEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StationHealthCheckService {

    private final StationConfig stationConfig;

    public StationStatus evaluateStatus(StationEntity station) {

        StationConfig.TypeConfig config = stationConfig.config().get(station.getStationType().name());

        if (config == null) {
            throw new IllegalStateException("Configuration not found for station type: " + station.getStationType());
        }

        if (station.getTemperature() > config.maxTemperature()) {
            return StationStatus.ERROR;
        }

        return StationStatus.ONLINE;
    }
}
