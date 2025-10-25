package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.NotificationDTO;
import com.quick.carrentify.entity.Notification;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.repository.NotificationRepository;
import com.quick.carrentify.service.NotificationService;
import com.quick.carrentify.util.NotificationManager;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<NotificationDTO> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(notification -> modelMapper.map(notification, NotificationDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    public void sendNotification(Long userId, String message) {
        // Singleton Pattern: Use NotificationManager
        NotificationManager notificationManager = NotificationManager.getInstance();
        notificationManager.sendNotification(userId, message);

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);
        notification.setRead(false);
        notificationRepository.save(notification);
    }
}
