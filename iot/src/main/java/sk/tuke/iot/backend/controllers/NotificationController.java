package sk.tuke.iot.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sk.tuke.iot.backend.models.Notification;
import sk.tuke.iot.backend.services.NotificationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")  // Allow requests from frontend
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // GET /api/notifications - all notifications
    @GetMapping
    public List<Notification> getAllNotifications() {
        return notificationService.calculateNotifications();
    }

    // GET /api/notifications/unread - only unread notifications
    @GetMapping("/unread")
    public List<Notification> getUnreadNotifications() {
        return notificationService.getUnreadNotifications();
    }

    // GET /api/notifications/stats - dashboard statistics
    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        return notificationService.getDashboardStats();
    }
}