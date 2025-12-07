package com.datn.servicesv2.service;

import com.datn.servicesv2.config.KafkaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendUserCreatedEvent(String username) {
        String message = String.format("User created: %s", username);
        log.info("Sending Kafka message: {}", message);
        kafkaTemplate.send(KafkaConfig.EXAMPLE_TOPIC, message);
    }

    public void sendNotification(String notification) {
        log.info("Sending notification: {}", notification);
        kafkaTemplate.send(KafkaConfig.NOTIFICATION_TOPIC, notification);
    }

    public void sendMessage(String topic, String message) {
        log.info("Sending message to topic {}: {}", topic, message);
        kafkaTemplate.send(topic, message);
    }
}
