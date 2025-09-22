package com.zack.example.notification.gw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@Schema(description = "Request payload for sending notifications")
public class NotificationRequest {

    @NotNull(message = "Notification type is required")
    @NotBlank(message = "Notification type cannot be empty")
    @Pattern(regexp = "^(EMAIL|WEB|PUSH)$", 
             message = "Invalid notification type. Valid types are: EMAIL, WEB, PUSH",
             flags = Pattern.Flag.CASE_INSENSITIVE)
    @Schema(
        description = "Type of notification to send",
        example = "EMAIL",
        allowableValues = {"EMAIL", "WEB", "PUSH"},
        required = true
    )
    private String type;
    
    @NotNull(message = "Recipient is required")
    @NotBlank(message = "Recipient cannot be empty")
    @Size(min = 3, max = 255, message = "Recipient must be between 3 and 255 characters")
    @Schema(
        description = """
            Recipient of the notification:
            • EMAIL: email address (e.g., user@example.com)
            • WEB: browser subscription ID or session token
            • PUSH: mobile device token or user ID
            """,
        example = "user@example.com",
        required = true
    )
    private String to;
    
    @NotNull(message = "Message is required")
    @NotBlank(message = "Message cannot be empty")
    @Size(min = 1, max = 1000, message = "Message must be between 1 and 1000 characters")
    @Schema(
        description = """
            The message content to be sent. Examples:
            • Email: "Welcome! Please verify your account: https://example.com/verify"
            • Web: "New message from John: Hello there!"
            • Push: "Order #12345 shipped - Track: https://track.example.com/12345"
            """,
        example = "Welcome to our platform!",
        required = true
    )
    private String message;
}