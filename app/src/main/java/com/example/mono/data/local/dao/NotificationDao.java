package com.example.mono.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.mono.data.model.AppNotification;
import com.example.mono.data.model.NotificationRecipient;

import java.util.List;

@Dao
public interface NotificationDao {

    @Insert
    long insertNotification(AppNotification notification);

    @Insert
    void insertRecipients(List<NotificationRecipient> recipients);

    /**
     * Lấy tất cả thông báo dành cho một người dùng cụ thể.
     */
    @Query("SELECT n.* FROM notifications n INNER JOIN notification_recipients nr ON n.id = nr.notificationId WHERE nr.userId = :userId ORDER BY n.sentAt DESC")
    List<AppNotification> getNotificationsForUser(long userId);

    @Query("UPDATE notification_recipients SET isRead = 1 WHERE userId = :userId AND notificationId = :notificationId")
    void markAsRead(long userId, long notificationId);
}

