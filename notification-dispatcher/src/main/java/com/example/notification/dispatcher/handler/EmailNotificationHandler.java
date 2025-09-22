package com.example.notification.dispatcher.handler;

import org.springframework.stereotype.Component;

import com.zack.example.common.dto.NotificationEvent;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class EmailNotificationHandler implements NotificationHandler {
    
    @Override
    public void handle(NotificationEvent event) {
        // TODO: Implement actual email sending logic here
        log.info("Sending [EMAIL] notification to={} message={} id={}", event.getTo(), event.getMessage(), event.getId());
    }

}
