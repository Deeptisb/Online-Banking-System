package com.netbanking.account_service.controller;

import com.netbanking.account_service.service.NotificationProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notify")
public class NotificationController {

    private final NotificationProducer notificationProducer;

    public NotificationController(NotificationProducer notificationProducer) {
        this.notificationProducer = notificationProducer;
    }

    @PostMapping
    public ResponseEntity<String> sendNotification(@RequestParam Long accountNo,
                                                   @RequestParam String type,
                                                   @RequestParam String message) {
        notificationProducer.sendNotification(accountNo, type, message);
        return ResponseEntity.ok("Notification sent");
    }
}
