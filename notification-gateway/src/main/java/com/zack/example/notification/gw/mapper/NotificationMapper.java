package com.zack.example.notification.gw.mapper;

import java.time.Instant;
import java.util.UUID;

import com.zack.example.common.dto.NotificationEvent;
import com.zack.example.common.dto.NotificationType;
import com.zack.example.notification.gw.dto.NotificationRequest;
import com.zack.example.notification.gw.dto.NotificationResponse;


public class NotificationMapper {

    public static NotificationEvent toEvent(NotificationRequest request) {
        NotificationEvent event = new NotificationEvent();
        event.setId(UUID.randomUUID().toString());
        event.setMessage(request.getMessage());
        event.setTo(request.getTo());
        event.setCreatedAt(Instant.now());
        event.setType(NotificationType.valueOf(request.getType().toUpperCase()));
        return event;
    }

    public static NotificationResponse toResponse(NotificationEvent event, String status, String message) {
        return new NotificationResponse(event.getId(), status, message);
    }
}