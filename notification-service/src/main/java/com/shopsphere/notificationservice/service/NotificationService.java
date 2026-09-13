package com.shopsphere.notificationservice.service;

import com.shopsphere.notificationservice.model.NotificationLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NotificationService {

    private final List<NotificationLog> logs = new CopyOnWriteArrayList<>();

    public void sendNotification(Long orderId, Long userId, String subject, String message, String channel) {
        NotificationLog notification = NotificationLog.builder()
                .id(UUID.randomUUID().toString())
                .orderId(orderId)
                .userId(userId)
                .recipient("user-" + userId + "@shopsphere.com")
                .subject(subject)
                .message(message)
                .channel(channel)
                .timestamp(LocalDateTime.now())
                .build();

        logs.add(0, notification); // newest first
        if (logs.size() > 100) {
            logs.remove(logs.size() - 1);
        }

        log.info("📧 [NOTIFICATION DISPATCHED] Channel: {} | Recipient: {} | Subject: {} | Message: {}",
                channel, notification.getRecipient(), subject, message);
    }

    public List<NotificationLog> getAllNotifications() {
        return new ArrayList<>(logs);
    }

    public List<NotificationLog> getNotificationsByOrderId(Long orderId) {
        return logs.stream()
                .filter(n -> orderId.equals(n.getOrderId()))
                .collect(Collectors.toList());
    }

    public List<NotificationLog> getNotificationsByUserId(Long userId) {
        return logs.stream()
                .filter(n -> userId.equals(n.getUserId()))
                .collect(Collectors.toList());
    }
}
