package com.zack.example.notification.gw.controller;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zack.example.common.dto.NotificationEvent;
import com.zack.example.notification.gw.dto.NotificationRequest;
import com.zack.example.notification.gw.dto.NotificationResponse;
import com.zack.example.notification.gw.mapper.NotificationMapper;

import io.micrometer.observation.annotation.Observed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@Observed(name = "notification.controller")
@Tag(name = "Notifications", description = "API for sending notifications to Kafka topics")
public class NotificationController {

    @Value("${app.kafka.topic:notifications}")
    private String topic;

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    public NotificationController(KafkaTemplate<String, NotificationEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping
    @Observed(name = "notification.send", contextualName = "send-notification")
    @Operation(summary = "Send notification", description = "Queues a notification event to Kafka")
    public Mono<ResponseEntity<NotificationResponse>> sendNotification(@Valid @RequestBody Mono<NotificationRequest> requestMono) {
        return requestMono
            .map(request -> {
                log.info("Current MDC traceId={}, spanId={}", MDC.get("traceId"), MDC.get("spanId"));
                log.info("Received notification request: type={}, recipient={}", request.getType(), request.getTo());
                
                // Map to domain DTO
                NotificationEvent event = NotificationMapper.toEvent(request);

                log.info("Sending notification event to Kafka: id={}, type={}, topic={}", event.getId(), event.getType(), topic);
                
                // Send to Kafka
                kafkaTemplate.send(topic, event.getId(), event);

                // Return API response
                NotificationResponse response = NotificationMapper.toResponse(
                    event, "QUEUED", "Notification queued successfully"
                );
                return ResponseEntity.accepted().body(response);
            })
            .onErrorResume(IllegalArgumentException.class, ex -> {
                log.warn("Validation error in notification request: {}", ex.getMessage());
                return Mono.just(ResponseEntity.badRequest()
                    .body(new NotificationResponse(null, "VALIDATION_ERROR", ex.getMessage())));
            })
            .onErrorResume(Exception.class, ex -> {
                log.error("Unexpected error processing notification: {}", ex.getMessage(), ex);
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new NotificationResponse(null, "INTERNAL_ERROR", 
                        "An unexpected error occurred while processing the notification")));
            });
    }

}
