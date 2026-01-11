package com.org.Notification.service;

import com.org.Notification.DTO.EmpruntEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    public void sendNotification(EmpruntEventDTO event) {
        // Simuler l'envoi de notification par log
        logger.info("========================================");
        logger.info("NOTIFICATION: Emprunt créé");
        logger.info("Emprunt ID: {}", event.getEmpruntId());
        logger.info("User ID: {}", event.getUserId());
        logger.info("Book ID: {}", event.getBookId());
        logger.info("Event Type: {}", event.getEventType());
        logger.info("Timestamp: {}", event.getTimestamp());
        logger.info("========================================");
        
        // Ici, on pourrait ajouter d'autres mécanismes de notification:
        // - Email
        // - SMS
        // - Push notification
        // - etc.
    }
}
