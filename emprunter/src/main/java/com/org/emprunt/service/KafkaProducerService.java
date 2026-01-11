package com.org.emprunt.service;

import com.org.emprunt.DTO.EmpruntEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "emprunt-created";

    private final KafkaTemplate<String, EmpruntEventDTO> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, EmpruntEventDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishEmpruntCreatedEvent(Long empruntId, Long userId, Long bookId) {
        EmpruntEventDTO event = new EmpruntEventDTO(
                empruntId,
                userId,
                bookId,
                "EMPRUNT_CREATED",
                LocalDateTime.now()
        );

        CompletableFuture<SendResult<String, EmpruntEventDTO>> future = 
                kafkaTemplate.send(TOPIC, event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("Sent emprunt event: {} with offset=[{}]", 
                        event, result.getRecordMetadata().offset());
            } else {
                logger.error("Unable to send emprunt event: {} due to: {}", 
                        event, ex.getMessage());
            }
        });
    }
}
