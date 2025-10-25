package com.quick.carrentify.util;

import com.quick.carrentify.service.NotificationService;


public class NotificationManager {
    private static NotificationManager instance;
    private NotificationService notificationService;

    private NotificationManager() {

    }

    public static NotificationManager getInstance() {
        if (instance == null) {
            synchronized (NotificationManager.class) {
                if (instance == null) {
                    instance = new NotificationManager();
                }
            }
        }
        return instance;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void sendNotification(Long userId, String message) {
        if (notificationService != null) {
            notificationService.sendNotification(userId, message);
        }
    }
}
