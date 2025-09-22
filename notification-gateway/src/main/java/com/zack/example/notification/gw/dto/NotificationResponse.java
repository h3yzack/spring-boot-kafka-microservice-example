package com.zack.example.notification.gw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Response after queuing a notification")
public class NotificationResponse {

    @Schema(
        description = "Unique identifier of the queued notification",
        example = "123e4567-e89b-12d3-a456-426614174000"
    )
    private String notificationId;
    
    @Schema(
        description = "Status of the notification request",
        example = "QUEUED"
    )
    private String status;
    
    @Schema(
        description = "Message about the operation",
        example = "Notification queued successfully"
    )
    private String message;
    
    public NotificationResponse(String notificationId, String status, String message) {
        this.notificationId = notificationId;
        this.status = status;
        this.message = message;
    }
}