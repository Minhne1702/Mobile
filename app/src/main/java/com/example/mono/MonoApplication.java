package com.example.mono;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.preference.PreferenceManager;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.mono.background.BillReminderWorker;
import com.example.mono.utils.LocaleHelper; // Import LocaleHelper
import com.example.mono.utils.NotificationHelper;
import com.example.mono.utils.ThemeHelper;

import java.util.concurrent.TimeUnit;

public class MonoApplication extends Application implements SharedPreferences.OnSharedPreferenceChangeListener {

    @Override
    public void onCreate() {
        super.onCreate();

        // 1. Áp dụng Giao diện (Theme) ngay khi khởi động
        ThemeHelper.applyTheme(this);

        // 2. Đăng ký listener để lắng nghe thay đổi
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        prefs.registerOnSharedPreferenceChangeListener(this);

        // 3. Tạo Kênh Thông báo
        NotificationHelper.createNotificationChannel(this);

        // 4. Lên lịch cho tác vụ chạy hàng ngày
        setupRecurringWork();

        // 5. Áp dụng Ngôn ngữ khi khởi động (chủ yếu cho các tiến trình nền)
        LocaleHelper.applyLanguage(this);
    }

    private void setupRecurringWork() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest reminderRequest =
                new PeriodicWorkRequest.Builder(BillReminderWorker.class, 24, TimeUnit.HOURS)
                        .setConstraints(constraints)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "BillReminderWork",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderRequest
        );
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        String themeKey = getString(R.string.settings_theme_key);
        String langKey = getString(R.string.settings_language_key);

        if (key != null) {
            if (key.equals(themeKey)) {
                ThemeHelper.applyTheme(this);
            } else if (key.equals(langKey)) {
                // Áp dụng thay đổi ngôn ngữ
                LocaleHelper.applyLanguage(this);
            }
        }
    }
}

