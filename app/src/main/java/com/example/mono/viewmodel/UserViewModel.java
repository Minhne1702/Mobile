package com.example.mono.viewmodel;

import android.app.Application;
import android.os.AsyncTask;
import android.util.Pair;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.mono.data.local.db.AppDatabase;
import com.example.mono.data.model.AppNotification;
import com.example.mono.data.model.Category;
import com.example.mono.data.model.Feedback;
import com.example.mono.data.model.FinancialSummary;
import com.example.mono.data.model.RecurringTransaction;
import com.example.mono.data.model.SavingGoal;
import com.example.mono.data.model.Transaction;
import com.example.mono.data.model.User;
import com.example.mono.data.repository.CategoryRepository;
import com.example.mono.data.repository.FeedbackRepository;
import com.example.mono.data.repository.NotificationRepository;
import com.example.mono.data.repository.RecurringTransactionRepository;
import com.example.mono.data.repository.SavingGoalRepository;
import com.example.mono.data.repository.TransactionRepository;
import com.example.mono.data.repository.UserRepository;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final FeedbackRepository feedbackRepository;
    private final NotificationRepository notificationRepository;
    private final SavingGoalRepository savingGoalRepository;
    private final RecurringTransactionRepository recurringTransactionRepository;

    private final MutableLiveData<User> loggedInUser = new MutableLiveData<>();
    private final MutableLiveData<String> loginError = new MutableLiveData<>();
    private final MutableLiveData<List<Transaction>> userTransactions = new MutableLiveData<>();
    private final MutableLiveData<Transaction> selectedTransaction = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> userCategories = new MutableLiveData<>();
    private final MutableLiveData<Integer> registrationStatus = new MutableLiveData<>();
    private final MutableLiveData<FinancialSummary> financialSummary = new MutableLiveData<>();
    private final MutableLiveData<List<AppNotification>> userNotifications = new MutableLiveData<>();
    private final MutableLiveData<Category> categoryDeletionWarning = new MutableLiveData<>();
    private final MutableLiveData<List<SavingGoal>> savingGoals = new MutableLiveData<>();
    private final MutableLiveData<List<RecurringTransaction>> recurringTransactions = new MutableLiveData<>();
    private final MutableLiveData<Category> selectedCategory = new MutableLiveData<>();

    private long currentUserId = -1;

    public UserViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        userRepository = new UserRepository(database.userDao());
        transactionRepository = new TransactionRepository(database.transactionDao());
        categoryRepository = new CategoryRepository(database.categoryDao());
        feedbackRepository = new FeedbackRepository(database.feedbackDao());
        notificationRepository = new NotificationRepository(database.notificationDao(), database.userDao());
        savingGoalRepository = new SavingGoalRepository(database.savingGoalDao());
        recurringTransactionRepository = new RecurringTransactionRepository(database.recurringTransactionDao());
    }

    // --- User Management ---
    public LiveData<User> getLoggedInUser() { return loggedInUser; }
    public LiveData<String> getLoginError() { return loginError; }
    public void loginUser(String email, String password) { new LoginUserAsyncTask(userRepository).execute(email, password); }
    public void loadUserById(long userId) { this.currentUserId = userId; new GetUserByIdAsyncTask(userRepository).execute(userId); }
    public LiveData<Integer> getRegistrationStatus() { return registrationStatus; }
    public void register(User user) { new RegisterUserAsyncTask(userRepository).execute(user); }
    public void updateUser(User user) { new UpdateUserAsyncTask(userRepository).execute(user); }

    // --- Transaction Management ---
    public LiveData<List<Transaction>> getUserTransactions() { return userTransactions; }
    public void loadTransactions(long userId) { this.currentUserId = userId; new LoadTransactionsAsyncTask(transactionRepository).execute(userId); }
    public LiveData<Transaction> getSelectedTransaction() { return selectedTransaction; }
    public void getTransactionById(long transactionId) { new GetTransactionByIdAsyncTask(transactionRepository).execute(transactionId); }
    public void insertTransaction(Transaction transaction) { new InsertTransactionAsyncTask(transactionRepository, savingGoalRepository).execute(transaction); }
    public void updateTransaction(Transaction transaction) { new UpdateTransactionAsyncTask(transactionRepository).execute(transaction); }
    public void deleteTransaction(Transaction transaction) { new DeleteTransactionAsyncTask(transactionRepository).execute(transaction); }

    // --- Recurring Transaction Management ---
    public LiveData<List<RecurringTransaction>> getRecurringTransactions() { return recurringTransactions; }
    public void loadRecurringTransactions(long userId) { this.currentUserId = userId; new LoadRecurringTransactionsAsyncTask(recurringTransactionRepository).execute(userId); }
    public void insertRecurringTransaction(RecurringTransaction recurring) { new InsertRecurringTransactionAsyncTask(recurringTransactionRepository).execute(recurring); }
    public void updateRecurringTransaction(RecurringTransaction recurring) { new UpdateRecurringTransactionAsyncTask(recurringTransactionRepository).execute(recurring); }
    public void deleteRecurringTransaction(RecurringTransaction recurring) { new DeleteRecurringTransactionAsyncTask(recurringTransactionRepository).execute(recurring); }
    public void markRecurringAsPaid(RecurringTransaction recurring) { new MarkRecurringAsPaidAsyncTask(transactionRepository, recurringTransactionRepository, savingGoalRepository).execute(recurring); }

    // --- Financial Summary ---
    public LiveData<FinancialSummary> getFinancialSummary() { return financialSummary; }
    public void loadFinancialSummary(long userId) { this.currentUserId = userId; new LoadFinancialSummaryAsyncTask(transactionRepository).execute(userId); }

    // --- Category Management ---
    public LiveData<List<Category>> getUserCategories() { return userCategories; }
    public LiveData<Category> getCategoryDeletionWarning() { return categoryDeletionWarning; }
    public LiveData<Category> getSelectedCategory() { return selectedCategory; }
    public void loadUserCategories(long userId) { this.currentUserId = userId; new LoadUserCategoriesAsyncTask(categoryRepository, true).execute(userId); }
    public void loadUserCreatedCategories(long userId) { this.currentUserId = userId; new LoadUserCategoriesAsyncTask(categoryRepository, false).execute(userId); }
    public void insertCategory(Category category) { new InsertCategoryAsyncTask(categoryRepository).execute(category); }
    public void updateCategory(Category category) { new UpdateCategoryAsyncTask(categoryRepository).execute(category); }
    public void deleteCategory(Category category) { new DeleteCategoryCheckAsyncTask(categoryRepository, transactionRepository).execute(category); }
    public void forceDeleteCategory(Category category) { new ForceDeleteCategoryAsyncTask(categoryRepository, transactionRepository).execute(category); }
    public void loadCategoryById(long categoryId) { new GetCategoryByIdAsyncTask(categoryRepository).execute(categoryId); }

    // --- Saving Goal Management ---
    public LiveData<List<SavingGoal>> getSavingGoals() { return savingGoals; }
    public void loadSavingGoals(long userId) { this.currentUserId = userId; new LoadSavingGoalsAsyncTask(savingGoalRepository).execute(userId); }
    public void insertSavingGoal(SavingGoal goal) { new InsertSavingGoalAsyncTask(savingGoalRepository).execute(goal); }

    // --- Feedback ---
    public void sendFeedback(Feedback feedback) { new SendFeedbackAsyncTask(feedbackRepository).execute(feedback); }

    // --- Notification Management ---
    public LiveData<List<AppNotification>> getUserNotifications() { return userNotifications; }
    public void loadUserNotifications(long userId) { this.currentUserId = userId; new LoadUserNotificationsAsyncTask(notificationRepository).execute(userId); }


    // --- AsyncTasks ---
    private class LoginUserAsyncTask extends AsyncTask<String, Void, User> {
        private final UserRepository repository;
        LoginUserAsyncTask(UserRepository repository) { this.repository = repository; }
        @Override
        protected User doInBackground(String... credentials) {
            User user = repository.loginUser(credentials[0], credentials[1]);
            if (user == null) { loginError.postValue("Invalid credentials"); return null; }
            if (!user.isActive()) { loginError.postValue("Account locked"); return null; }
            return user;
        }
        @Override
        protected void onPostExecute(User user) { if (user != null) { loggedInUser.setValue(user); } }
    }

    private class GetUserByIdAsyncTask extends AsyncTask<Long, Void, User> {
        private final UserRepository repository;
        GetUserByIdAsyncTask(UserRepository repository) { this.repository = repository; }
        @Override
        protected User doInBackground(Long... userIds) { return repository.getUserById(userIds[0]); }
        @Override
        protected void onPostExecute(User user) { loggedInUser.setValue(user); }
    }

    private class UpdateUserAsyncTask extends AsyncTask<User, Void, Void> {
        private final UserRepository repository;
        UpdateUserAsyncTask(UserRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(User... users) { repository.updateUser(users[0]); return null; }
    }

    private class RegisterUserAsyncTask extends AsyncTask<User, Void, Long> {
        private final UserRepository repository;
        RegisterUserAsyncTask(UserRepository repository) { this.repository = repository; }
        @Override
        protected Long doInBackground(User... users) { return repository.registerUser(users[0]); }
        @Override
        protected void onPostExecute(Long result) { registrationStatus.setValue(result.intValue()); }
    }

    private class LoadTransactionsAsyncTask extends AsyncTask<Long, Void, List<Transaction>> {
        private final TransactionRepository repository;
        LoadTransactionsAsyncTask(TransactionRepository repository) { this.repository = repository; }
        @Override
        protected List<Transaction> doInBackground(Long... userIds) { return repository.getTransactionsForUser(userIds[0]); }
        @Override
        protected void onPostExecute(List<Transaction> transactions) { userTransactions.setValue(transactions); }
    }

    private class GetTransactionByIdAsyncTask extends AsyncTask<Long, Void, Transaction> {
        private final TransactionRepository repository;
        GetTransactionByIdAsyncTask(TransactionRepository repository) { this.repository = repository; }
        @Override
        protected Transaction doInBackground(Long... transactionIds) { return repository.getTransactionById(transactionIds[0]); }
        @Override
        protected void onPostExecute(Transaction transaction) { selectedTransaction.setValue(transaction); }
    }

    private class InsertTransactionAsyncTask extends AsyncTask<Transaction, Void, Void> {
        private final TransactionRepository transRepo;
        private final SavingGoalRepository goalRepo;
        InsertTransactionAsyncTask(TransactionRepository transRepo, SavingGoalRepository goalRepo) {
            this.transRepo = transRepo;
            this.goalRepo = goalRepo;
        }
        @Override
        protected Void doInBackground(Transaction... transactions) {
            Transaction transaction = transactions[0];
            transRepo.insertTransaction(transaction);
            if (transaction.getSavingGoalId() != null) {
                SavingGoal goal = goalRepo.getGoalById(transaction.getSavingGoalId());
                if (goal != null) {
                    if ("INCOME".equalsIgnoreCase(transaction.getType())) {
                        goal.setCurrentAmount(goal.getCurrentAmount() + transaction.getAmount());
                    } else {
                        goal.setCurrentAmount(goal.getCurrentAmount() - transaction.getAmount());
                        if (goal.getCurrentAmount() < 0) { goal.setCurrentAmount(0); }
                    }
                    goalRepo.updateGoal(goal);
                }
            }
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) {
            if (currentUserId != -1) {
                loadTransactions(currentUserId);
                loadFinancialSummary(currentUserId);
                loadSavingGoals(currentUserId);
            }
        }
    }

    private class UpdateTransactionAsyncTask extends AsyncTask<Transaction, Void, Void> {
        private final TransactionRepository repository;
        UpdateTransactionAsyncTask(TransactionRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Transaction... transactions) { repository.updateTransaction(transactions[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) {
            if (currentUserId != -1) {
                loadTransactions(currentUserId);
                loadFinancialSummary(currentUserId);
                loadSavingGoals(currentUserId);
            }
        }
    }

    private class DeleteTransactionAsyncTask extends AsyncTask<Transaction, Void, Void> {
        private final TransactionRepository repository;
        DeleteTransactionAsyncTask(TransactionRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Transaction... transactions) { repository.deleteTransaction(transactions[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) {
            if (currentUserId != -1) {
                loadTransactions(currentUserId);
                loadFinancialSummary(currentUserId);
                loadSavingGoals(currentUserId);
            }
        }
    }

    // --- RECURRING TRANSACTION ASYNCTASKS ---
    private class LoadRecurringTransactionsAsyncTask extends AsyncTask<Long, Void, List<RecurringTransaction>> {
        private final RecurringTransactionRepository repository;
        LoadRecurringTransactionsAsyncTask(RecurringTransactionRepository repository) { this.repository = repository; }
        @Override
        protected List<RecurringTransaction> doInBackground(Long... userIds) { return repository.getRecurringForUser(userIds[0]); }
        @Override
        protected void onPostExecute(List<RecurringTransaction> recurrings) { recurringTransactions.setValue(recurrings); }
    }

    private class InsertRecurringTransactionAsyncTask extends AsyncTask<RecurringTransaction, Void, Void> {
        private final RecurringTransactionRepository repository;
        InsertRecurringTransactionAsyncTask(RecurringTransactionRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(RecurringTransaction... recurrings) { repository.insertRecurring(recurrings[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) loadRecurringTransactions(currentUserId); }
    }

    private class UpdateRecurringTransactionAsyncTask extends AsyncTask<RecurringTransaction, Void, Void> {
        private final RecurringTransactionRepository repository;
        UpdateRecurringTransactionAsyncTask(RecurringTransactionRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(RecurringTransaction... recurrings) { repository.updateRecurring(recurrings[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) loadRecurringTransactions(currentUserId); }
    }

    private class DeleteRecurringTransactionAsyncTask extends AsyncTask<RecurringTransaction, Void, Void> {
        private final RecurringTransactionRepository repository;
        DeleteRecurringTransactionAsyncTask(RecurringTransactionRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(RecurringTransaction... recurrings) { repository.deleteRecurring(recurrings[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) loadRecurringTransactions(currentUserId); }
    }

    private class MarkRecurringAsPaidAsyncTask extends AsyncTask<RecurringTransaction, Void, Void> {
        private final TransactionRepository transRepo;
        private final RecurringTransactionRepository recurringRepo;
        private final SavingGoalRepository goalRepo;

        MarkRecurringAsPaidAsyncTask(TransactionRepository transRepo, RecurringTransactionRepository recurringRepo, SavingGoalRepository goalRepo) {
            this.transRepo = transRepo;
            this.recurringRepo = recurringRepo;
            this.goalRepo = goalRepo;
        }

        @Override
        protected Void doInBackground(RecurringTransaction... recurrings) {
            RecurringTransaction recurring = recurrings[0];

            // SỬA LỖI Ở ĐÂY: Loại bỏ đối số cuối cùng (invoicePath)
            Transaction transaction = new Transaction(
                    recurring.getUserId(),
                    recurring.getCategoryId(),
                    recurring.getType(),
                    recurring.getAmount(),
                    new Date(), // Mark as paid today
                    recurring.getName() // Use recurring name as note
            );
            transaction.setSavingGoalId(recurring.getSavingGoalId());
            transRepo.insertTransaction(transaction);

            if (transaction.getSavingGoalId() != null) {
                SavingGoal goal = goalRepo.getGoalById(transaction.getSavingGoalId());
                if (goal != null) {
                    if ("INCOME".equalsIgnoreCase(transaction.getType())) {
                        goal.setCurrentAmount(goal.getCurrentAmount() + transaction.getAmount());
                    } else {
                        goal.setCurrentAmount(goal.getCurrentAmount() - transaction.getAmount());
                        if (goal.getCurrentAmount() < 0) { goal.setCurrentAmount(0); }
                    }
                    goalRepo.updateGoal(goal);
                }
            }

            recurring.setPaidForCurrentPeriod(true);
            recurring.setNextDueDate(calculateNextDueDate(recurring.getNextDueDate(), recurring.getFrequency()));
            recurringRepo.updateRecurring(recurring);

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (currentUserId != -1) {
                loadTransactions(currentUserId);
                loadRecurringTransactions(currentUserId);
                loadFinancialSummary(currentUserId);
                loadSavingGoals(currentUserId);
            }
        }

        private Date calculateNextDueDate(Date currentDueDate, String frequency) {
            Calendar c = Calendar.getInstance();
            c.setTime(currentDueDate);
            switch (frequency.toLowerCase()) {
                case "weekly": c.add(Calendar.WEEK_OF_YEAR, 1); break;
                case "yearly": c.add(Calendar.YEAR, 1); break;
                case "monthly":
                default: c.add(Calendar.MONTH, 1); break;
            }
            return c.getTime();
        }
    }


    // --- Other AsyncTasks ---
    private class LoadFinancialSummaryAsyncTask extends AsyncTask<Long, Void, FinancialSummary> {
        private final TransactionRepository repository;
        LoadFinancialSummaryAsyncTask(TransactionRepository repository) { this.repository = repository; }
        @Override
        protected FinancialSummary doInBackground(Long... userIds) { return repository.getFinancialSummary(userIds[0]); }
        @Override
        protected void onPostExecute(FinancialSummary summary) { financialSummary.setValue(summary); }
    }

    private class LoadUserCategoriesAsyncTask extends AsyncTask<Long, Void, List<Category>> {
        private final CategoryRepository repository;
        private final boolean includeDefaults;
        LoadUserCategoriesAsyncTask(CategoryRepository repository, boolean includeDefaults) { this.repository = repository; this.includeDefaults = includeDefaults; }
        @Override
        protected List<Category> doInBackground(Long... userIds) {
            return includeDefaults ? repository.getAllCategoriesForUser(userIds[0]) : repository.getUserCreatedCategories(userIds[0]);
        }
        @Override
        protected void onPostExecute(List<Category> categories) { userCategories.setValue(categories); }
    }

    private class InsertCategoryAsyncTask extends AsyncTask<Category, Void, Void> {
        private final CategoryRepository repository;
        InsertCategoryAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Category... categories) { repository.insertCategory(categories[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) { loadUserCreatedCategories(currentUserId); } }
    }

    private class UpdateCategoryAsyncTask extends AsyncTask<Category, Void, Void> {
        private final CategoryRepository repository;
        UpdateCategoryAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Category... categories) { repository.updateCategory(categories[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) { loadUserCreatedCategories(currentUserId); } }
    }

    private class DeleteCategoryCheckAsyncTask extends AsyncTask<Category, Void, Pair<Boolean, Category>> {
        private final CategoryRepository catRepo;
        private final TransactionRepository transRepo;
        DeleteCategoryCheckAsyncTask(CategoryRepository catRepo, TransactionRepository transRepo) { this.catRepo = catRepo; this.transRepo = transRepo; }

        @Override
        protected Pair<Boolean, Category> doInBackground(Category... categories) {
            Category categoryToDelete = categories[0];
            int transactionCount = transRepo.getTransactionCountForCategory(categoryToDelete.getId());
            if (transactionCount > 0) {
                return new Pair<>(false, categoryToDelete);
            }
            catRepo.deleteCategory(categoryToDelete);
            return new Pair<>(true, null);
        }

        @Override
        protected void onPostExecute(Pair<Boolean, Category> result) {
            if (result.first) {
                if (currentUserId != -1) { loadUserCreatedCategories(currentUserId); }
            } else {
                categoryDeletionWarning.postValue(result.second);
            }
        }
    }

    private class ForceDeleteCategoryAsyncTask extends AsyncTask<Category, Void, Void> {
        private final CategoryRepository catRepo;
        private final TransactionRepository transRepo;
        ForceDeleteCategoryAsyncTask(CategoryRepository catRepo, TransactionRepository transRepo) { this.catRepo = catRepo; this.transRepo = transRepo; }
        @Override
        protected Void doInBackground(Category... categories) {
            Category categoryToDelete = categories[0];
            Category uncategorized = catRepo.getCategoryByName("Không xác định");
            if (uncategorized != null) {
                transRepo.updateTransactionsCategory(categoryToDelete.getId(), uncategorized.getId());
            } else {
                transRepo.updateTransactionsCategory(categoryToDelete.getId(), null);
            }
            catRepo.deleteCategory(categoryToDelete);
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) { loadUserCreatedCategories(currentUserId); } }
    }

    private class LoadSavingGoalsAsyncTask extends AsyncTask<Long, Void, List<SavingGoal>> {
        private final SavingGoalRepository repository;
        LoadSavingGoalsAsyncTask(SavingGoalRepository repository) { this.repository = repository; }
        @Override
        protected List<SavingGoal> doInBackground(Long... userIds) { return repository.getGoalsForUser(userIds[0]); }
        @Override
        protected void onPostExecute(List<SavingGoal> goals) { savingGoals.setValue(goals); }
    }

    private class InsertSavingGoalAsyncTask extends AsyncTask<SavingGoal, Void, Void> {
        private final SavingGoalRepository repository;
        InsertSavingGoalAsyncTask(SavingGoalRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(SavingGoal... goals) { repository.insertGoal(goals[0]); return null; }
        @Override
        protected void onPostExecute(Void aVoid) { if (currentUserId != -1) { loadSavingGoals(currentUserId); } }
    }


    private class SendFeedbackAsyncTask extends AsyncTask<Feedback, Void, Void> {
        private final FeedbackRepository repository;
        SendFeedbackAsyncTask(FeedbackRepository repository) { this.repository = repository; }
        @Override
        protected Void doInBackground(Feedback... feedbacks) { repository.insertFeedback(feedbacks[0]); return null; }
    }

    private class LoadUserNotificationsAsyncTask extends AsyncTask<Long, Void, List<AppNotification>> {
        private final NotificationRepository repository;
        LoadUserNotificationsAsyncTask(NotificationRepository repository) { this.repository = repository; }
        @Override
        protected List<AppNotification> doInBackground(Long... userIds) { return repository.getNotificationsForUser(userIds[0]); }
        @Override
        protected void onPostExecute(List<AppNotification> notifications) { userNotifications.setValue(notifications); }
    }

    private class GetCategoryByIdAsyncTask extends AsyncTask<Long, Void, Category> {
        private final CategoryRepository repository;
        GetCategoryByIdAsyncTask(CategoryRepository repository) { this.repository = repository; }
        @Override
        protected Category doInBackground(Long... categoryIds) {
            return repository.getCategoryById(categoryIds[0]);
        }
        @Override
        protected void onPostExecute(Category category) {
            selectedCategory.setValue(category);
        }
    }
}

