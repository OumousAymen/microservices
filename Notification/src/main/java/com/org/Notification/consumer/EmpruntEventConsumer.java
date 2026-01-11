package com.org.Notification.consumer;

import com.org.Notification.DTO.EmpruntEventDTO;
import com.org.Notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmpruntEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(EmpruntEventConsumer.class);
    private final NotificationService notificationService;

    public EmpruntEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "emprunt-created", groupId = "notification-service-group")
    public void consumeEmpruntCreatedEvent(EmpruntEventDTO event) {
        logger.info("Received emprunt event: {}", event);
        try {
            notificationService.sendNotification(event);
        } catch (Exception e) {
            logger.error("Error processing emprunt event: {}", e.getMessage(), e);
        }
    }
}
