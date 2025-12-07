package com.datn.servicesv2.service;

import com.datn.servicesv2.config.KafkaConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaConsumerService {

    @KafkaListener(topics = KafkaConfig.EXAMPLE_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void consumeExampleTopic(String message) {
        log.info("Received message from example-topic: {}", message);
        // Process the message here
    }

    @KafkaListener(topics = KafkaConfig.NOTIFICATION_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void consumeNotificationTopic(String message) {
        log.info("Received notification: {}", message);
        // Process the notification here
    }
}
