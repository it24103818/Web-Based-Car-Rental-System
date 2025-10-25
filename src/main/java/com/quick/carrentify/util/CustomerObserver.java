package com.quick.carrentify.util;

import com.quick.carrentify.service.NotificationService;

public class CustomerObserver implements UserObserver {
    private final NotificationService notificationService;

    public CustomerObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void update(Long userId, String message) {
        notificationService.sendNotification(userId, message);
    }
}
