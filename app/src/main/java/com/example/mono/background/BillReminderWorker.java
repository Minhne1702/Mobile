package com.example.mono.background;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.mono.data.local.db.AppDatabase;
import com.example.mono.data.local.dao.RecurringTransactionDao;
import com.example.mono.data.local.dao.UserDao;
import com.example.mono.data.model.RecurringTransaction;
import com.example.mono.data.model.User;
import com.example.mono.utils.NotificationHelper;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BillReminderWorker extends Worker {

    public BillReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d("BillReminderWorker", "Worker is running...");
        try {
            AppDatabase database = AppDatabase.getInstance(getApplicationContext());
            UserDao userDao = database.userDao();
            RecurringTransactionDao recurringDao = database.recurringTransactionDao();

            Calendar todayCal = Calendar.getInstance();
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);
            Date todayStart = todayCal.getTime();

            List<User> users = userDao.getAllUsers();
            if (users == null) {
                return Result.success();
            }

            for (User user : users) {
                List<RecurringTransaction> bills = recurringDao.getRecurringForUser(user.getId());
                if (bills == null) continue;

                for (RecurringTransaction bill : bills) {
                    // Chỉ nhắc nhở nếu chưa thanh toán
                    if (!bill.isPaidForCurrentPeriod()) {
                        long diffInMillis = bill.getNextDueDate().getTime() - todayStart.getTime();
                        long daysUntilDue = TimeUnit.MILLISECONDS.toDays(diffInMillis);

                        // Gửi thông báo nếu tới hạn trong 7 ngày tới (hoặc đã quá hạn)
                        if (daysUntilDue >= 0 && daysUntilDue <= 7) {
                            Log.d("BillReminderWorker", "Sending notification for bill: " + bill.getName());
                            NotificationHelper.sendBillReminderNotification(getApplicationContext(), bill, daysUntilDue);
                        }
                    }
                }
            }
            Log.d("BillReminderWorker", "Worker finished.");
            return Result.success();
        } catch (Exception e) {
            Log.e("BillReminderWorker", "Error in worker", e);
            return Result.failure();
        }
    }
}
