package com.shopsphere.notificationservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {
    private String id;
    private Long orderId;
    private Long userId;
    private String recipient;
    private String subject;
    private String message;
    private String channel; // EMAIL, SMS, PUSH
    private LocalDateTime timestamp;
}
