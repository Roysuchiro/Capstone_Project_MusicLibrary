package com.example.musiclibrary.notification.repository;

import com.example.musiclibrary.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Integer userId);
    List<Notification> findByUserIdAndIsReadOrderByCreatedAtDesc(Integer userId, Boolean isRead);
    long countByUserIdAndIsRead(Integer userId, Boolean isRead);
    
    @Modifying
    @Transactional
    void deleteByUserId(Integer userId);
	List<Notification> findByUserIdAndIsReadFalse(Integer userId);
}
