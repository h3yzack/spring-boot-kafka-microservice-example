package com.example.notification.dispatcher.handler;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.zack.example.common.dto.NotificationType;


@Component
public class NotificationHandlerRegistry {

    private final Map<NotificationType, NotificationHandler> handlers = new EnumMap<>(NotificationType.class);

    public NotificationHandlerRegistry(
            EmailNotificationHandler emailHandler,
            WebNotificationHandler webHandler,
            PushNotificationHandler pushHandler
    ) {
        handlers.put(NotificationType.EMAIL, emailHandler);
        handlers.put(NotificationType.WEB, webHandler);
        handlers.put(NotificationType.PUSH, pushHandler);
    }

    public NotificationHandler getHandler(NotificationType type) {
        return handlers.getOrDefault(type, event -> {
            throw new IllegalArgumentException("Unsupported notification type: " + type);
        });
    }
}
