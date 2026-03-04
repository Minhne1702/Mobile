package com.example.mono.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.mono.R;
import com.example.mono.data.model.RecurringTransaction;
import com.example.mono.ui.user.activity.SplashActivity;

public class NotificationHelper {

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = context.getString(R.string.notification_channel_reminders_id);
            CharSequence name = context.getString(R.string.notification_channel_reminders_name);
            String description = context.getString(R.string.notification_channel_reminders_desc);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(channelId, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public static void sendBillReminderNotification(Context context, RecurringTransaction bill, long daysUntilDue) {
        String channelId = context.getString(R.string.notification_channel_reminders_id);

        // Tạo Intent để mở ứng dụng khi nhấn vào thông báo
        Intent intent = new Intent(context, SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        // Tạo nội dung thông báo
        String contentText;
        if (daysUntilDue == 0) {
            contentText = String.format(context.getString(R.string.notification_bill_reminder_content_today), bill.getName());
        } else {
            contentText = String.format(context.getString(R.string.notification_bill_reminder_content), bill.getName(), daysUntilDue);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification) // Đảm bảo bạn có icon này
                .setContentTitle(context.getString(R.string.notification_bill_reminder_title))
                .setContentText(contentText)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // Cần xin quyền POST_NOTIFICATIONS trong AndroidManifest
        try {
            notificationManager.notify((int) bill.getId(), builder.build());
        } catch (SecurityException e) {
            // Xảy ra nếu chưa cấp quyền POST_NOTIFICATIONS trên Android 13+
            e.printStackTrace();
        }
    }
}
