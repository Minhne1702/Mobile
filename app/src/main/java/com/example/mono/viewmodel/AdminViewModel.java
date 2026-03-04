package com.example.mono.viewmodel;

import android.app.Application;
import android.os.AsyncTask;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.mono.data.local.db.AppDatabase;
import com.example.mono.data.model.Category;
import com.example.mono.data.model.Feedback;
import com.example.mono.data.model.User;
import com.example.mono.data.repository.CategoryRepository;
import com.example.mono.data.repository.FeedbackRepository;
import com.example.mono.data.repository.NotificationRepository;
import com.example.mono.data.repository.SavingGoalRepository;
import com.example.mono.data.repository.TransactionRepository;
import com.example.mono.data.repository.UserRepository;
import com.example.mono.utils.ExcelGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class AdminViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final FeedbackRepository feedbackRepository;
    private final NotificationRepository notificationRepository;
    private final TransactionRepository transactionRepository;
    private final SavingGoalRepository savingGoalRepository;

    private final MutableLiveData<List<User>> allUsers = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> defaultCategories = new MutableLiveData<>();
    private final MutableLiveData<List<Feedback>> allFeedbacks = new MutableLiveData<>();
    private final MutableLiveData<String> reportGeneratedPath = new MutableLiveData<>();

    public AdminViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        userRepository = new UserRepository(database.userDao());
        categoryRepository = new CategoryRepository(database.categoryDao());
        feedbackRepository = new FeedbackRepository(database.feedbackDao());
        notificationRepository = new NotificationRepository(database.notificationDao(), database.userDao());
        transactionRepository = new TransactionRepository(database.transactionDao());
        savingGoalRepository = new SavingGoalRepository(database.savingGoalDao());
    }

    // --- User Management ---
    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }

    public void loadAllUsers() {
        new GetAllUsersAsyncTask(userRepository).execute();
    }

    public void updateUser(User user) {
        new UpdateUserAsyncTask(userRepository).execute(user);
    }

    // --- Category Management ---
    public LiveData<List<Category>> getDefaultCategories() {
        return defaultCategories;
    }

    public void loadDefaultCategories() {
        new GetDefaultCategoriesAsyncTask(categoryRepository).execute();
    }

    public void insertCategory(Category category) {
        new InsertCategoryAsyncTask(categoryRepository).execute(category);
    }

    public void updateCategory(Category category) {
        new UpdateCategoryAsyncTask(categoryRepository).execute(category);
    }

    public void deleteCategory(Category category) {
        new DeleteCategoryAsyncTask(categoryRepository).execute(category);
    }

    // --- Feedback Management ---
    public LiveData<List<Feedback>> getAllFeedbacks() {
        return allFeedbacks;
    }

    public void loadAllFeedbacks() {
        new GetAllFeedbacksAsyncTask(feedbackRepository).execute();
    }

    public void markFeedbackAsRead(Feedback feedback) {
        new UpdateFeedbackStatusAsyncTask(feedbackRepository).execute(feedback);
    }

    // --- Notification Management ---
    public void sendNotificationToAllUsers(String title, String message) {
        new SendNotificationAsyncTask(notificationRepository, userRepository, true, -1).execute(title, message);
    }

    public void sendReplyToUser(long userId, String title, String message) {
        new SendNotificationAsyncTask(notificationRepository, userRepository, false, userId).execute(title, message);
    }

    // --- Report Management ---
    public LiveData<String> getReportGeneratedPath() {
        return reportGeneratedPath;
    }

    public void generateUserReport(List<User> users, Date startDate, Date endDate) {
        new GenerateUserReportAsyncTask(transactionRepository, categoryRepository, savingGoalRepository)
                .execute(new UserReportRequest(users, startDate, endDate));
    }


    // --- AsyncTasks ---

    private class UpdateFeedbackStatusAsyncTask extends AsyncTask<Feedback, Void, Void> {
        private final FeedbackRepository repository;
        UpdateFeedbackStatusAsyncTask(FeedbackRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Feedback... feedbacks) {
            Feedback feedback = feedbacks[0];
            if ("New".equals(feedback.getStatus())) {
                repository.updateFeedbackStatus(feedback.getId(), "Read");
            }
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) {
            loadAllFeedbacks();
        }
    }

    private class UpdateUserAsyncTask extends AsyncTask<User, Void, Void> {
        private final UserRepository repository;
        UpdateUserAsyncTask(UserRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(User... users) {
            repository.updateUser(users[0]);
            return null;
        }
    }

    private class GetAllUsersAsyncTask extends AsyncTask<Void, Void, List<User>> {
        private final UserRepository repository;
        GetAllUsersAsyncTask(UserRepository repository) { this.repository = repository; }
        @Override
        protected List<User> doInBackground(Void... voids) {
            return repository.getAllUsers();
        }
        @Override
        protected void onPostExecute(List<User> users) {
            allUsers.setValue(users);
        }
    }

    private class GetDefaultCategoriesAsyncTask extends AsyncTask<Void, Void, List<Category>> {
        private final CategoryRepository repository;
        GetDefaultCategoriesAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected List<Category> doInBackground(Void... voids) {
            return repository.getDefaultCategories();
        }
        @Override
        protected void onPostExecute(List<Category> categories) {
            defaultCategories.setValue(categories);
        }
    }

    private class InsertCategoryAsyncTask extends AsyncTask<Category, Void, Void> {
        private final CategoryRepository repository;
        InsertCategoryAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Category... categories) {
            repository.insertCategory(categories[0]);
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) {
            loadDefaultCategories();
        }
    }

    private class UpdateCategoryAsyncTask extends AsyncTask<Category, Void, Void> {
        private final CategoryRepository repository;
        UpdateCategoryAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Category... categories) {
            repository.updateCategory(categories[0]);
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) {
            loadDefaultCategories();
        }
    }

    private class DeleteCategoryAsyncTask extends AsyncTask<Category, Void, Void> {
        private final CategoryRepository repository;
        DeleteCategoryAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Category... categories) {
            repository.deleteCategory(categories[0]);
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) {
            loadDefaultCategories();
        }
    }

    private class GetAllFeedbacksAsyncTask extends AsyncTask<Void, Void, List<Feedback>> {
        private final FeedbackRepository repository;
        GetAllFeedbacksAsyncTask(FeedbackRepository repository) { this.repository = repository; }
        @Override
        protected List<Feedback> doInBackground(Void... voids) {
            return repository.getAllFeedbacks();
        }
        @Override
        protected void onPostExecute(List<Feedback> feedbacks) {
            allFeedbacks.setValue(feedbacks);
        }
    }

    private class SendNotificationAsyncTask extends AsyncTask<String, Void, Void> {
        private final NotificationRepository notificationRepo;
        private final UserRepository userRepo;
        private final boolean sendToAll;
        private final long specificUserId;

        SendNotificationAsyncTask(NotificationRepository notificationRepo, UserRepository userRepo, boolean sendToAll, long specificUserId) {
            this.notificationRepo = notificationRepo;
            this.userRepo = userRepo;
            this.sendToAll = sendToAll;
            this.specificUserId = specificUserId;
        }
        @Override
        protected Void doInBackground(String... strings) {
            String title = strings[0];
            String message = strings[1];
            List<User> targetUsers;

            if (sendToAll) {
                targetUsers = userRepo.getAllUsers();
            } else {
                User user = userRepo.getUserById(specificUserId);
                if (user != null) {
                    targetUsers = Collections.singletonList(user);
                } else {
                    targetUsers = Collections.emptyList();
                }
            }

            if (targetUsers != null && !targetUsers.isEmpty()) {
                notificationRepo.sendNotificationToUsers(targetUsers, title, message);
            }
            return null;
        }
    }

    // --- AsyncTask for Generating User Report ---
    private static class UserReportRequest {
        final List<User> users;
        final Date startDate;
        final Date endDate;

        UserReportRequest(List<User> users, Date startDate, Date endDate) {
            this.users = users;
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }

    private class GenerateUserReportAsyncTask extends AsyncTask<UserReportRequest, Void, String> {
        private final TransactionRepository transRepo;
        private final CategoryRepository catRepo;
        private final SavingGoalRepository goalRepo;

        GenerateUserReportAsyncTask(TransactionRepository transRepo, CategoryRepository catRepo, SavingGoalRepository goalRepo) {
            this.transRepo = transRepo;
            this.catRepo = catRepo;
            this.goalRepo = goalRepo;
        }

        @Override
        protected String doInBackground(UserReportRequest... requests) {
            UserReportRequest request = requests[0];
            List<ExcelGenerator.UserReportData> reportDataList = new ArrayList<>();

            for (User user : request.users) {
                ExcelGenerator.UserReportData data = new ExcelGenerator.UserReportData(user);
                data.incomeTxnCount = transRepo.getTxnCountByUserAndDate(user.getId(), "INCOME", request.startDate, request.endDate);
                data.expenseTxnCount = transRepo.getTxnCountByUserAndDate(user.getId(), "EXPENSE", request.startDate, request.endDate);
                data.totalTxnCount = data.incomeTxnCount + data.expenseTxnCount;
                data.customCategoryCount = catRepo.getUserCreatedCategoryCount(user.getId());
                data.savingGoalCount = goalRepo.getSavingGoalCountByUser(user.getId());
                reportDataList.add(data);
            }

            try {
                ExcelGenerator generator = new ExcelGenerator(getApplication());
                String startDateStr = new java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault()).format(request.startDate);
                String endDateStr = new java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault()).format(request.endDate);

                generator.createUserReport(reportDataList, startDateStr, endDateStr);
                return "Report generated successfully in Downloads folder.";
            } catch (Exception e) {
                e.printStackTrace();
                return "Failed to generate report: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String resultMessage) {
            reportGeneratedPath.postValue(resultMessage);
        }
    }
}

