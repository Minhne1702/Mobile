package com.example.mono.ui.user.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.Category;
import com.example.mono.data.model.RecurringTransaction;
import com.example.mono.data.model.SavingGoal;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.user.adapter.RecurringAdapter;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public class ManageRecurringActivity extends BaseActivity implements RecurringAdapter.OnRecurringInteractionListener {

    private RecyclerView rvRecurring;
    private FloatingActionButton fabAdd;
    private RecurringAdapter adapter;
    private UserViewModel userViewModel;
    private MaterialToolbar toolbar;
    private SessionManager sessionManager;
    private long currentUserId;
    private List<Category> categoryList = new ArrayList<>();
    private List<SavingGoal> savingGoalList = new ArrayList<>();
    private Calendar selectedNextDate = Calendar.getInstance();
    private static final String SAVING_CATEGORY_NAME = "Tiết kiệm";


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_recurring);

        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();

        fabAdd.setOnClickListener(v -> showAddEditRecurringDialog(null));
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_manage_recurring);
        rvRecurring = findViewById(R.id.rv_recurring_transactions);
        fabAdd = findViewById(R.id.fab_add_recurring);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        adapter = new RecurringAdapter(this);
        rvRecurring.setLayoutManager(new LinearLayoutManager(this));
        rvRecurring.setAdapter(adapter);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        userViewModel.getRecurringTransactions().observe(this, recurrings -> {
            if (recurrings != null) {
                adapter.setRecurrings(recurrings);
            }
        });
        userViewModel.loadRecurringTransactions(currentUserId);

        // Load categories and saving goals for the dialog spinners
        userViewModel.loadUserCategories(currentUserId);
        userViewModel.loadSavingGoals(currentUserId);
        userViewModel.getUserCategories().observe(this, categories -> {
            categoryList.clear();
            if (categories != null) categoryList.addAll(categories);
        });
        userViewModel.getSavingGoals().observe(this, goals -> {
            savingGoalList.clear();
            if (goals != null) savingGoalList.addAll(goals);
        });
    }

    private void showAddEditRecurringDialog(@Nullable RecurringTransaction recurring) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_recurring, null);
        builder.setView(dialogView);

        // Find views in the dialog
        final EditText etName = dialogView.findViewById(R.id.et_recurring_name);
        final EditText etAmount = dialogView.findViewById(R.id.et_recurring_amount);
        final RadioGroup rgType = dialogView.findViewById(R.id.rg_recurring_type);
        final RadioButton rbExpense = dialogView.findViewById(R.id.rb_recurring_expense);
        final RadioButton rbIncome = dialogView.findViewById(R.id.rb_recurring_income);
        final Spinner spCategory = dialogView.findViewById(R.id.sp_recurring_category);
        final Spinner spFrequency = dialogView.findViewById(R.id.sp_recurring_frequency);
        final EditText etNextDate = dialogView.findViewById(R.id.et_recurring_next_date);
        final LinearLayout layoutSavingGoal = dialogView.findViewById(R.id.layout_recurring_saving_goal);
        final Spinner spSavingGoal = dialogView.findViewById(R.id.sp_recurring_saving_goal);


        // --- Setup Spinners ---
        // Category Spinner
        List<String> categoryNames = categoryList.stream().map(Category::getName).collect(Collectors.toList());
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!categoryList.isEmpty() && position < categoryList.size()) {
                    Category selected = categoryList.get(position);
                    layoutSavingGoal.setVisibility(SAVING_CATEGORY_NAME.equalsIgnoreCase(selected.getName()) ? View.VISIBLE : View.GONE);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { layoutSavingGoal.setVisibility(View.GONE); }
        });


        // Saving Goal Spinner
        List<String> goalNames = savingGoalList.stream().map(SavingGoal::getGoalName).collect(Collectors.toList());
        ArrayAdapter<String> savingGoalAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, goalNames);
        savingGoalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSavingGoal.setAdapter(savingGoalAdapter);

        // Frequency Spinner
        ArrayAdapter<CharSequence> freqAdapter = ArrayAdapter.createFromResource(this,
                R.array.frequency_options, android.R.layout.simple_spinner_item);
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFrequency.setAdapter(freqAdapter);

        // --- Setup Date Picker ---
        final Calendar dateCalendar = Calendar.getInstance();
        if (recurring != null && recurring.getNextDueDate() != null) {
            dateCalendar.setTime(recurring.getNextDueDate());
        }
        updateDateEditText(etNextDate, dateCalendar);
        etNextDate.setOnClickListener(v -> showDatePickerDialog(etNextDate, dateCalendar));


        // --- Populate fields if editing ---
        if (recurring != null) {
            builder.setTitle(R.string.edit_recurring);
            etName.setText(recurring.getName());
            etAmount.setText(String.valueOf(recurring.getAmount()));
            if ("INCOME".equalsIgnoreCase(recurring.getType())) {
                rbIncome.setChecked(true);
            } else {
                rbExpense.setChecked(true);
            }
            // Select category
            for (int i = 0; i < categoryList.size(); i++) {
                if (Objects.equals(categoryList.get(i).getId(), recurring.getCategoryId())) {
                    spCategory.setSelection(i);
                    break;
                }
            }
            // Select frequency
            String[] frequencies = getResources().getStringArray(R.array.frequency_options);
            for (int i = 0; i < frequencies.length; i++) {
                if (frequencies[i].equalsIgnoreCase(recurring.getFrequency())) {
                    spFrequency.setSelection(i);
                    break;
                }
            }
            // Select saving goal
            if (recurring.getSavingGoalId() != null) {
                for (int i = 0; i < savingGoalList.size(); i++) {
                    if (savingGoalList.get(i).getId() == recurring.getSavingGoalId()) {
                        spSavingGoal.setSelection(i);
                        break;
                    }
                }
            }

        } else {
            builder.setTitle(R.string.add_new_recurring);
        }

        // --- Dialog Buttons ---
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(amountStr)) {
                Toast.makeText(this, R.string.fields_cannot_be_empty, Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = rbIncome.isChecked() ? "INCOME" : "EXPENSE";
            Category selectedCategory = null;
            if (spCategory.getSelectedItemPosition() >= 0 && !categoryList.isEmpty()) {
                selectedCategory = categoryList.get(spCategory.getSelectedItemPosition());
            }

            Long savingGoalId = null;
            if (layoutSavingGoal.getVisibility() == View.VISIBLE && spSavingGoal.getSelectedItemPosition() >= 0 && !savingGoalList.isEmpty()) {
                savingGoalId = savingGoalList.get(spSavingGoal.getSelectedItemPosition()).getId();
            }


            String frequency = spFrequency.getSelectedItem().toString();
            Date nextDate = dateCalendar.getTime();

            if (recurring != null) { // Update existing
                recurring.setName(name);
                recurring.setAmount(amount);
                recurring.setType(type);
                recurring.setCategoryId(selectedCategory != null ? selectedCategory.getId() : null);
                recurring.setSavingGoalId(savingGoalId);
                recurring.setFrequency(frequency);
                recurring.setNextDueDate(nextDate);
                // Retain paid status unless date changed? For simplicity, let's keep it simple.
                userViewModel.updateRecurringTransaction(recurring);
            } else { // Create new
                RecurringTransaction newRecurring = new RecurringTransaction(
                        currentUserId, name, type, amount,
                        selectedCategory != null ? selectedCategory.getId() : null,
                        savingGoalId, frequency, nextDate
                );
                userViewModel.insertRecurringTransaction(newRecurring);
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.create().show();
    }

    private void showDatePickerDialog(EditText dateEditText, Calendar calendar) {
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateEditText(dateEditText, calendar);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void updateDateEditText(EditText dateEditText, Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        dateEditText.setText(sdf.format(calendar.getTime()));
    }

    private void showDeleteConfirmationDialog(RecurringTransaction recurring) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_recurring_item) // Need this string
                .setMessage(getString(R.string.delete_recurring_confirmation, recurring.getName())) // Need this string
                .setPositiveButton(R.string.delete, (dialog, which) -> userViewModel.deleteRecurringTransaction(recurring))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onEditRecurring(RecurringTransaction recurring) {
        showAddEditRecurringDialog(recurring);
    }

    @Override
    public void onDeleteRecurring(RecurringTransaction recurring) {
        showDeleteConfirmationDialog(recurring);
    }
}

