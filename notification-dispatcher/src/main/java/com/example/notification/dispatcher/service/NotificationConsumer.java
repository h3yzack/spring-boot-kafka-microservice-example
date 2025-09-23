package com.example.notification.dispatcher.service;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import com.example.notification.dispatcher.handler.NotificationHandlerRegistry;
import com.zack.example.common.dto.NotificationEvent;
import com.zack.example.common.dto.NotificationType;

import io.micrometer.observation.annotation.Observed;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NotificationConsumer {

    private final NotificationHandlerRegistry handlerRegistry;

    public NotificationConsumer(NotificationHandlerRegistry handlerRegistry) {
        this.handlerRegistry = handlerRegistry;
    }

    @KafkaListener(topics = "${notification.kafka.topic:notifications}", groupId = "notification-dispatcher")
    @Observed(name = "kafka.consumer", contextualName = "notification-consumer")
    public void consume(
            ConsumerRecord<String, NotificationEvent> record,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        NotificationEvent event = record.value();
        NotificationType type = event.getType();
        
        try {
            log.info("Processing event id={} type={} to={} from topic={} partition={} offset={}", 
                event.getId(), type, event.getTo(), topic, partition, offset);

            // Process the notification through handler registry
            handlerRegistry.getHandler(type).handle(event);
            
            // Manual acknowledgment - commit the offset only on success
            acknowledgment.acknowledge();
            
            log.info("Successfully processed event id={} type={}", event.getId(), type);
            
        } catch (Exception e) {
            log.error("Failed to process event id={} type={} - will retry. Error: {}", 
                event.getId(), type, e.getMessage(), e);
            
            // Don't acknowledge - this will trigger the retry mechanism
            throw e; // Re-throw to trigger error handler
        }
    }
}
