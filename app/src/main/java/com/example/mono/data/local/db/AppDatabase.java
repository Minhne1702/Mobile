package com.example.mono.data.local.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.mono.data.local.dao.CategoryDao;
import com.example.mono.data.local.dao.FeedbackDao;
import com.example.mono.data.local.dao.NotificationDao;
import com.example.mono.data.local.dao.RecurringTransactionDao;
import com.example.mono.data.local.dao.SavingGoalDao;
import com.example.mono.data.local.dao.TransactionDao;
import com.example.mono.data.local.dao.UserDao;
import com.example.mono.data.model.AppNotification;
import com.example.mono.data.model.Category;
import com.example.mono.data.model.Feedback;
import com.example.mono.data.model.NotificationRecipient;
import com.example.mono.data.model.RecurringTransaction;
import com.example.mono.data.model.SavingGoal;
import com.example.mono.data.model.Transaction;
import com.example.mono.data.model.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {User.class, Category.class, Transaction.class, Feedback.class, AppNotification.class, NotificationRecipient.class, SavingGoal.class, RecurringTransaction.class}, version = 8, exportSchema = false) // TĂNG VERSION LÊN 8
@TypeConverters({DateConverter.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract CategoryDao categoryDao();
    public abstract TransactionDao transactionDao();
    public abstract FeedbackDao feedbackDao();
    public abstract NotificationDao notificationDao();
    public abstract SavingGoalDao savingGoalDao();
    public abstract RecurringTransactionDao recurringTransactionDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Hằng số đại diện cho danh mục mặc định
    public static final long DEFAULT_CATEGORY_USER_ID = 0L;

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "mono_database")
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                if (INSTANCE != null) {
                    CategoryDao dao = INSTANCE.categoryDao();
                    // Sử dụng 0L (DEFAULT_CATEGORY_USER_ID) cho danh mục mặc định
                    dao.insertCategory(new Category("Không xác định", "ic_uncategorized", DEFAULT_CATEGORY_USER_ID));
                    dao.insertCategory(new Category("Salary", "ic_salary", DEFAULT_CATEGORY_USER_ID));
                    dao.insertCategory(new Category("Food", "ic_food", DEFAULT_CATEGORY_USER_ID));
                    dao.insertCategory(new Category("Transport", "ic_transport", DEFAULT_CATEGORY_USER_ID));
                    dao.insertCategory(new Category("Shopping", "ic_shopping", DEFAULT_CATEGORY_USER_ID));
                    dao.insertCategory(new Category("Bills", "ic_bills", DEFAULT_CATEGORY_USER_ID));
                    dao.insertCategory(new Category("Tiết kiệm", "ic_saving", DEFAULT_CATEGORY_USER_ID));
                }
            });
        }
    };
}

