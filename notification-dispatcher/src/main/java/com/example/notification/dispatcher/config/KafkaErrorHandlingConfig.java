package com.example.notification.dispatcher.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class KafkaErrorHandlingConfig {

    @Value("${notification.kafka.retry.attempts:3}")
    private int retryAttempts;

    @Value("${notification.kafka.retry.backoff-delay:1000}")
    private long backoffDelay;

    @Value("${notification.kafka.retry.max-delay:10000}")
    private long maxDelay;

    @Value("${notification.kafka.dead-letter.topic:notifications-dlt}")
    private String deadLetterTopic;

    /**
     * Error handler with retry logic and dead letter topic publishing
     */
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        
        // Create exponential backoff strategy
        ExponentialBackOffWithMaxRetries backOff = new ExponentialBackOffWithMaxRetries(retryAttempts);
        backOff.setInitialInterval(backoffDelay);
        backOff.setMaxInterval(maxDelay);
        backOff.setMultiplier(2.0);

        // Create dead letter topic recoverer
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
            kafkaTemplate,
            (consumerRecord, exception) -> {
                log.error("Message failed after {} retries. Sending to DLT: {}", 
                    retryAttempts, deadLetterTopic, exception);
                return new TopicPartition(deadLetterTopic, consumerRecord.partition());
            }
        );

        // Create and configure error handler
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);
        
        // Add exception classifications (optional)
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        errorHandler.addRetryableExceptions(RuntimeException.class);

        return errorHandler;
    }

    /**
     * Alternative: Custom recoverer for more control over DLT logic
     */
    @Bean
    public ConsumerRecordRecoverer customRecoverer() {
        return (consumerRecord, exception) -> {
            log.error("Processing failed for record: {} from topic: {} partition: {} offset: {}", 
                consumerRecord.value(), 
                consumerRecord.topic(), 
                consumerRecord.partition(), 
                consumerRecord.offset(), 
                exception);
            
            // Custom logic: could save to database, send alert, etc.
            // For now, just log the failure
        };
    }
}