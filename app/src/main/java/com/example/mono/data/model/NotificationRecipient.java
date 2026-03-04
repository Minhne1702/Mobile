package com.example.mono.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;

@Entity(tableName = "notification_recipients",
        primaryKeys = {"notificationId", "userId"},
        foreignKeys = {
                @ForeignKey(entity = AppNotification.class, parentColumns = "id", childColumns = "notificationId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE)
        },
        indices = {@Index("userId")} // Add this line to create an index
)
public class NotificationRecipient {
    private long notificationId;
    private long userId;
    private boolean isRead;

    public NotificationRecipient() {}

    @Ignore
    public NotificationRecipient(long notificationId, long userId, boolean isRead) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.isRead = isRead;
    }

    // Getters and Setters...
    public long getNotificationId() { return notificationId; }
    public void setNotificationId(long notificationId) { this.notificationId = notificationId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}

