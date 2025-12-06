package com.example.musiclibrary.notification.service;

import com.example.musiclibrary.notification.client.UserClient;
import com.example.musiclibrary.notification.model.Notification;
import com.example.musiclibrary.notification.model.UsersView;
import com.example.musiclibrary.notification.repository.NotificationRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final UserClient userClient;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository,
                               SimpMessagingTemplate messagingTemplate,
                               UserClient userClient) {
        this.notificationRepository = notificationRepository;
        this.messagingTemplate = messagingTemplate;
        this.userClient = userClient;
    }

    // ---------------------------------------------------
    // BROADCAST TO ALL USERS  (Option A - MULTI INSERT)
    // ---------------------------------------------------
    public void broadcast(String message) {

        // fetch all users from user-service
        UsersView[] users = userClient.getAllUsers(null);

        if (users == null || users.length == 0) {
            System.out.println("❌ No users found — cannot broadcast");
            return;
        }

        System.out.println("📢 Broadcasting to " + users.length + " users");

        for (UsersView user : users) {

            Notification notif = new Notification();
            notif.setUserId(user.getUserId());  // 👈 THIS IS IMPORTANT
            notif.setMessage(message);
            notif.setIsRead(false);

            notificationRepository.save(notif);

            messagingTemplate.convertAndSend(
                    "/topic/notifications/" + user.getUserId(),
                    notif
            );

            System.out.println("✔ Delivered to user: " + user.getUserId());
        }
    }


    // ---------------------------------------------------
    // SEND NOTIFICATION TO A SINGLE USER
    // ---------------------------------------------------
    public void notifyUser(Integer userId, String message) {

        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setMessage(message);
        notif.setIsRead(false);

        notificationRepository.save(notif);

        messagingTemplate.convertAndSend(
                "/topic/notifications/" + userId, notif);
    }

    // ---------------------------------------------------
    // GET NOTIFICATIONS FOR USER
    // ---------------------------------------------------
    public List<Notification> getUserNotifications(Integer userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // ---------------------------------------------------
    // GET UNREAD COUNT
    // ---------------------------------------------------
    public int getUnreadCount(Integer userId) {

        if (!userClient.userExists(userId)) {
            throw new EntityNotFoundException("USER_NOT_FOUND");
        }

        return notificationRepository.findByUserIdAndIsReadFalse(userId).size();
    }


    // ---------------------------------------------------
    // MARK ALL AS READ
    // ---------------------------------------------------
    public void markAllAsRead(Integer userId) {

        List<Notification> list =
                notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);

        for (Notification n : list) {
            n.setIsRead(true);
        }

        notificationRepository.saveAll(list);
    }

    // ---------------------------------------------------
    // CLEAR ALL NOTIFICATIONS
    // ---------------------------------------------------
    public void clearAll(Integer userId) {
        notificationRepository.deleteByUserId(userId);
    }
}


