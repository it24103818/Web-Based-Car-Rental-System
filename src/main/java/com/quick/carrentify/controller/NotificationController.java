// src/main/java/com/quick/carrentify/controller/NotificationController.java
package com.quick.carrentify.controller;

import com.quick.carrentify.dto.NotificationDTO;
import com.quick.carrentify.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public String listNotifications(Model model) {
        List<NotificationDTO> notifications = notificationService.getAllNotifications();
        model.addAttribute("notifications", notifications);
        return "notifications/list";
    }

    @GetMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/notifications/list";
    }
}