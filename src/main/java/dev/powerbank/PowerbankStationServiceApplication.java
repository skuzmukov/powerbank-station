package dev.powerbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@ConfigurationPropertiesScan
@EnableScheduling
@SpringBootApplication
public class PowerbankStationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PowerbankStationServiceApplication.class, args);
    }

}
