package com.example.notification.dispatcher;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.kafka.consumer.bootstrap-servers=localhost:9092",
    "spring.kafka.producer.bootstrap-servers=localhost:9092"
})
class NotificationDispatcherApplicationTests {

    @Test
    void applicationStartsSuccessfully() {
    }
}
