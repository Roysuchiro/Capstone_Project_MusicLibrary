package com.example.musiclibrary.notification.controller;

import com.example.musiclibrary.notification.model.Notification;
import com.example.musiclibrary.notification.service.NotificationService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:8080")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ---------------------------------------------------
    // BROADCAST NOTIFICATION (called by admin-service)
    // ---------------------------------------------------
    @PostMapping("/broadcast")
    public ResponseEntity<?> broadcast(@RequestBody Notification message) {
        notificationService.broadcast(message.getMessage());
        return ResponseEntity.ok("NOTIFICATION_BROADCASTED");
    }

    // ---------------------------------------------------
    // GET NOTIFICATIONS FOR ONE USER
    // ---------------------------------------------------
    @GetMapping("/user/{userId}")
    public List<Notification> getUserNotifications(@PathVariable Integer userId) {
        return notificationService.getUserNotifications(userId);
    }

    // ---------------------------------------------------
    // GET UNREAD NOTIFICATIONS COUNT
    // ---------------------------------------------------
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<?> getUnreadCount(@PathVariable Integer userId) {

        try {
            int count = notificationService.getUnreadCount(userId);
            return ResponseEntity.ok(count);
        }
        catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body("USER_NOT_FOUND");
        }
    }


    // ---------------------------------------------------
    // MARK ALL AS READ
    // ---------------------------------------------------
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllRead(@PathVariable Integer userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok("MARKED_ALL_READ");
    }

    // ---------------------------------------------------
    // DELETE ALL NOTIFICATIONS
    // ---------------------------------------------------
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<?> clearAll(@PathVariable Integer userId) {
        notificationService.clearAll(userId);
        return ResponseEntity.ok("CLEARED_ALL_NOTIFICATIONS");
    }
}

