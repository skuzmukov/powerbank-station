package dev.powerbank.integration.mqtt.listener;


import com.fasterxml.jackson.databind.ObjectMapper;
import dev.powerbank.integration.mqtt.model.StationCommandResponse;
import dev.powerbank.stations.command.StationCommandAckService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StationResponseListener {

    private final MqttClient mqttClient;
    private final ObjectMapper objectMapper;
    private final StationCommandAckService stationCommandAckService;

    @PostConstruct
    public void subscribe() throws Exception {

        mqttClient.subscribe("station/+/response", (topic, message) -> {
                StationCommandResponse response = objectMapper.readValue(message.getPayload(), StationCommandResponse.class);
            stationCommandAckService.processAck(response.commandId(), response.status());
            }
        );
    }
}