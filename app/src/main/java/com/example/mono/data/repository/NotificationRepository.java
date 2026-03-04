package com.example.mono.data.repository;

import com.example.mono.data.local.dao.NotificationDao;
import com.example.mono.data.local.dao.UserDao;
import com.example.mono.data.model.AppNotification;
import com.example.mono.data.model.NotificationRecipient;
import com.example.mono.data.model.User;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NotificationRepository {
    private final NotificationDao notificationDao;
    private final UserDao userDao; // Cần để lấy danh sách user

    public NotificationRepository(NotificationDao notificationDao, UserDao userDao) {
        this.notificationDao = notificationDao;
        this.userDao = userDao;
    }

    public void sendNotificationToUsers(List<User> users, String title, String message) {
        if (users == null || users.isEmpty()) {
            return;
        }

        // 1. Tạo thông báo
        AppNotification notification = new AppNotification(title, message, new Date());
        long notificationId = notificationDao.insertNotification(notification);

        // 2. Tạo danh sách người nhận
        List<NotificationRecipient> recipients = new ArrayList<>();
        for (User user : users) {
            recipients.add(new NotificationRecipient(notificationId, user.getId(), false));
        }

        // 3. Lưu danh sách người nhận
        if (!recipients.isEmpty()) {
            notificationDao.insertRecipients(recipients);
        }
    }

    public List<AppNotification> getNotificationsForUser(long userId) {
        return notificationDao.getNotificationsForUser(userId);
    }
}

