package com.netbanking.account_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netbanking.account_service.dto.NotificationPayload;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public NotificationProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendNotification(Long accountNo, String type, String message) {
        NotificationPayload payload = new NotificationPayload();
        payload.setAccountNo(accountNo);
        payload.setType(type);
        payload.setMessage(message);
        payload.setTimestamp(LocalDateTime.now().toString());

        try {
            String jsonMessage = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send("notification-events", jsonMessage);
            System.out.printf("Notification sent: %s%n", jsonMessage);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to serialize notification: " + e.getMessage());
        }
    }
}

