package com.example.notification.dispatcher.handler;

import com.zack.example.common.dto.NotificationEvent;

public interface NotificationHandler {

    void handle(NotificationEvent event);

}
