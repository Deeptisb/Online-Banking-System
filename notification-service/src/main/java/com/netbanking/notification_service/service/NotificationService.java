package com.netbanking.notification_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.netbanking.notification_service.dto.TransactionEvent;
import com.netbanking.notification_service.model.Notification;
import com.netbanking.notification_service.repository.NotificationRepository;
import com.netbanking.notification_service.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepo;

    @Autowired
    private EmailService emailService;

    @KafkaListener(topics = "notification-events", groupId = "notification-group")
    public void processNotification(String message) {
        System.out.println("📩 Kafka message received: " + message);

        try {
            ObjectMapper mapper = new ObjectMapper();
            TransactionEvent event = mapper.readValue(message, TransactionEvent.class);

            if (event.getAccountNo() == null || event.getAmount() == null || event.getType() == null) {
                System.err.println("⚠️ Incomplete transaction data. Skipping notification.");
                return;
            }

            // Compose dynamic message
            String action = switch (event.getType().toUpperCase()) {
                case "DEPOSIT" -> "deposited to";
                case "WITHDRAW" -> "withdrawn from";
                case "TRANSFER" -> "transferred from";
                default -> "processed on";
            };

            String content = "₹" + event.getAmount() + " has been " + action + " your account " + event.getAccountNo();

            // Save notification
            Notification notification = new Notification();
            notification.setTransactionId(event.getTransactionId());
            notification.setUserId(event.getUserId());
            notification.setEmail(event.getEmail());
            notification.setMessage(content);
            notification.setType(event.getType());
            notification.setTimestamp(LocalDateTime.now());
            notification.setRead(false);
            notificationRepo.save(notification);

            // Send email if available
            if (event.getEmail() != null && !event.getEmail().isBlank()) {
                emailService.sendEmail(event.getEmail(), "Transaction Alert", content);
                System.out.println("Notification saved and email sent to " + event.getEmail());
            } else {
                System.out.println("Notification saved, but no email sent (email not provided).");
            }

        } catch (Exception e) {
            System.err.println("Failed to process Kafka message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
