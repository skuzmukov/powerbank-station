package dev.powerbank.integration.mqtt.conf;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class MqttConfig {

    @Bean
    public MqttClient mqttClient(@Value("${mqtt.broker-url}") String brokerUrl,  @Value("${mqtt.client-id}") String clientId) throws Exception {
        String effectiveClientId = clientId + "-" + UUID.randomUUID();
        MqttClient client = new MqttClient(brokerUrl, effectiveClientId);
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);

        client.connect(options);

        return client;
    }
}