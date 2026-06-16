package dev.powerbank.integration.mqtt.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.powerbank.integration.mqtt.model.StationCommandMessage;
import dev.powerbank.outbox.persistance.CommandOutboxEntity;
import lombok.RequiredArgsConstructor;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MqttCommandPublisher {

    private final ObjectMapper objectMapper;
    private final MqttClient mqttClient;

    private static final String TOPIC_TEMPLATE = "station/%s/command";

    public void publish(CommandOutboxEntity command) {

        try {
            StationCommandMessage message = new StationCommandMessage(command.getId(), command.getStationId(), command.getCommandType());
            String topic = buildTopic(command.getStationId());
            String payload = objectMapper.writeValueAsString(message);
            mqttClient.publish(topic, payload.getBytes(), 1, false);
        } catch (Exception ex) {
            throw new RuntimeException("MQTT publish failed", ex);
        }
    }

    private String buildTopic(UUID stationId) {
        return TOPIC_TEMPLATE.formatted(stationId);
    }
}