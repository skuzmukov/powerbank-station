package dev.powerbank.stations.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StationRepository extends JpaRepository<StationEntity, UUID> {

    Optional<StationEntity> findBySerialNumber(String serialNumber);
}