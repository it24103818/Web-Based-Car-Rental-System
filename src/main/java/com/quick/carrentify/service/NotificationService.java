package com.quick.carrentify.service;

import com.quick.carrentify.dto.NotificationDTO;

import java.util.List;

public interface NotificationService {
    List<NotificationDTO> getAllNotifications();
    void markAsRead(Long id);
    void sendNotification(Long userId, String message);
}
