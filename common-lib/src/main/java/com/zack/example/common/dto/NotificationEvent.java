package com.zack.example.common.dto;

import java.io.Serializable;
import java.time.Instant;

import lombok.Data;

@Data
public class NotificationEvent implements Serializable {
    private String id;

    private String message;
    
    private String to;

    private Instant createdAt;

    private NotificationType type;
}
