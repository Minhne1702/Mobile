package com.example.mono.ui.user.activity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.data.model.Category;
import com.example.mono.data.model.SavingGoal;
import com.example.mono.data.model.Transaction;
import com.example.mono.ui.BaseActivity; // Kế thừa từ BaseActivity
import com.example.mono.utils.FileUtil;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class AddTransactionActivity extends BaseActivity {

    public static final String EXTRA_TRANSACTION_ID_TO_EDIT = "extra_transaction_id_to_edit";
    private static final String SAVING_CATEGORY_NAME = "Tiết kiệm";

    private MaterialToolbar toolbar;
    private EditText etAmount, etNote, etDate;
    private Spinner spCategory, spSavingGoal;
    private ChipGroup chipGroupType, cgSuggestions;
    private Button btnSaveTransaction;
    private LinearLayout layoutSavingGoal;
    private HorizontalScrollView svSuggestions;

    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private Calendar selectedDate = Calendar.getInstance();
    private List<Category> categoryList = new ArrayList<>();
    private List<SavingGoal> savingGoalList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;
    private ArrayAdapter<String> savingGoalAdapter;

    private boolean isEditMode = false;
    private long transactionIdToEdit = -1;
    private Transaction transactionToEdit;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        if (currentUserId == -1) {
            Toast.makeText(this, R.string.error_user_not_logged_in, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupViewModel();
        setupDatePicker();
        setupSpinners();
        setupListeners();
        setupAmountSuggestions(); // Thêm logic gợi ý

        transactionIdToEdit = getIntent().getLongExtra(EXTRA_TRANSACTION_ID_TO_EDIT, -1);

        if (transactionIdToEdit != -1) {
            isEditMode = true;
            prepareEditMode();
        } else {
            isEditMode = false;
            prepareAddMode();
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_add_transaction);
        etAmount = findViewById(R.id.et_amount);
        etNote = findViewById(R.id.et_note);
        etDate = findViewById(R.id.et_date);
        spCategory = findViewById(R.id.sp_category);
        chipGroupType = findViewById(R.id.chip_group_type);
        btnSaveTransaction = findViewById(R.id.btn_save_transaction);
        layoutSavingGoal = findViewById(R.id.layout_saving_goal);
        spSavingGoal = findViewById(R.id.sp_saving_goal);
        svSuggestions = findViewById(R.id.sv_suggestions);
        cgSuggestions = findViewById(R.id.cg_suggestions);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        userViewModel.loadUserCategories(currentUserId);
        userViewModel.loadSavingGoals(currentUserId);

        userViewModel.getUserCategories().observe(this, categories -> {
            categoryList.clear();
            if (categories != null) {
                categoryList.addAll(categories);
                List<String> categoryNames = categories.stream().map(Category::getName).collect(Collectors.toList());
                categoryAdapter.clear();
                categoryAdapter.addAll(categoryNames);
                categoryAdapter.notifyDataSetChanged();
                if (isEditMode && transactionToEdit != null) {
                    setSpinnerSelection();
                }
            }
        });

        userViewModel.getSavingGoals().observe(this, goals -> {
            savingGoalList.clear();
            if (goals != null) {
                savingGoalList.addAll(goals);
                List<String> goalNames = goals.stream().map(SavingGoal::getGoalName).collect(Collectors.toList());
                savingGoalAdapter.clear();
                savingGoalAdapter.addAll(goalNames);
                savingGoalAdapter.notifyDataSetChanged();
                if (isEditMode && transactionToEdit != null && transactionToEdit.getSavingGoalId() != null) {
                    setSavingGoalSpinnerSelection();
                }
            }
        });
    }

    private void prepareAddMode() {
        toolbar.setTitle(getString(R.string.add_transaction));
        btnSaveTransaction.setText(getString(R.string.save_transaction));
        updateDateInView();
    }

    private void prepareEditMode() {
        toolbar.setTitle(getString(R.string.edit_transaction));
        btnSaveTransaction.setText(getString(R.string.update_transaction));
        userViewModel.getTransactionById(transactionIdToEdit);
        userViewModel.getSelectedTransaction().observe(this, transaction -> {
            if (transaction != null) {
                transactionToEdit = transaction;
                populateFieldsForEdit(transaction);
            }
        });
    }

    private void populateFieldsForEdit(Transaction transaction) {
        etAmount.setText(String.valueOf(transaction.getAmount()));
        etNote.setText(transaction.getNote());
        selectedDate.setTime(transaction.getTransactionDate());
        updateDateInView();

        if ("INCOME".equalsIgnoreCase(transaction.getType())) {
            chipGroupType.check(R.id.chip_income);
        } else {
            chipGroupType.check(R.id.chip_expense);
        }
        setSpinnerSelection();
    }

    private void setSpinnerSelection() {
        if (transactionToEdit != null && !categoryList.isEmpty()) {
            for (int i = 0; i < categoryList.size(); i++) {
                if (Objects.equals(categoryList.get(i).getId(), transactionToEdit.getCategoryId())) {
                    spCategory.setSelection(i);
                    checkSavingGoalVisibility(categoryList.get(i));
                    break;
                }
            }
        }
    }

    private void setSavingGoalSpinnerSelection() {
        if (transactionToEdit != null && transactionToEdit.getSavingGoalId() != null && !savingGoalList.isEmpty()) {
            for (int i = 0; i < savingGoalList.size(); i++) {
                if (savingGoalList.get(i).getId() == transactionToEdit.getSavingGoalId()) {
                    spSavingGoal.setSelection(i);
                    break;
                }
            }
        }
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        selectedDate.set(Calendar.YEAR, year);
                        selectedDate.set(Calendar.MONTH, month);
                        selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateDateInView();
                    },
                    selectedDate.get(Calendar.YEAR),
                    selectedDate.get(Calendar.MONTH),
                    selectedDate.get(Calendar.DAY_OF_MONTH))
                    .show();
        });
    }

    private void updateDateInView() {
        String myFormat = "EEE, MMM dd, yyyy";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(myFormat, java.util.Locale.US);
        etDate.setText(sdf.format(selectedDate.getTime()));
    }

    private void setupSpinners() {
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!categoryList.isEmpty() && position < categoryList.size()) {
                    Category selected = categoryList.get(position);
                    checkSavingGoalVisibility(selected);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                layoutSavingGoal.setVisibility(View.GONE);
            }
        });

        savingGoalAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
        savingGoalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSavingGoal.setAdapter(savingGoalAdapter);
    }

    private void checkSavingGoalVisibility(Category selectedCategory) {
        if (selectedCategory != null && SAVING_CATEGORY_NAME.equalsIgnoreCase(selectedCategory.getName())) {
            layoutSavingGoal.setVisibility(View.VISIBLE);
        } else {
            layoutSavingGoal.setVisibility(View.GONE);
        }
    }

    private void setupListeners() {
        btnSaveTransaction.setOnClickListener(v -> saveOrUpdateTransaction());
    }


    private void setupAmountSuggestions() {
        etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String input = s.toString();

                if (input.contains(".")) {
                    svSuggestions.setVisibility(View.GONE);
                    return;
                }

                if (!TextUtils.isEmpty(input) && TextUtils.isDigitsOnly(input)) {
                    try {

                        long baseValue = Long.parseLong(input);
                        if (baseValue > 0) {
                            updateSuggestions(baseValue);
                            svSuggestions.setVisibility(View.VISIBLE);
                        } else {
                            svSuggestions.setVisibility(View.GONE);
                        }
                    } catch (NumberFormatException e) {

                        svSuggestions.setVisibility(View.GONE);
                    }
                } else {
                    svSuggestions.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Cập nhật các Chip gợi ý
     */
    private void updateSuggestions(long baseValue) {
        cgSuggestions.removeAllViews(); // Xóa gợi ý cũ

        long[] multipliers = {10, 100, 1000, 10000, 100000};
        for (long multiplier : multipliers) {

            if (Long.MAX_VALUE / multiplier < baseValue) {
                break;
            }
            long suggestedValue = baseValue * multiplier;
            Chip chip = new Chip(this);
            chip.setText(String.valueOf(suggestedValue));
            chip.setOnClickListener(v -> {
                etAmount.setText(String.valueOf(suggestedValue));
                etAmount.setSelection(etAmount.getText().length());
            });
            cgSuggestions.addView(chip);
        }
    }

    private void saveOrUpdateTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError(getString(R.string.field_cannot_be_empty));
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be positive");
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
            return;
        }

        String note = etNote.getText().toString().trim();
        Date date = selectedDate.getTime();
        String type = chipGroupType.getCheckedChipId() == R.id.chip_income ? "INCOME" : "EXPENSE";

        if (spCategory.getSelectedItemPosition() < 0 || categoryList.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }
        Category selectedCategory = categoryList.get(spCategory.getSelectedItemPosition());
        Long savingGoalId = null;

        if (SAVING_CATEGORY_NAME.equalsIgnoreCase(selectedCategory.getName())) {
            if (spSavingGoal.getSelectedItemPosition() >= 0 && !savingGoalList.isEmpty()) {
                savingGoalId = savingGoalList.get(spSavingGoal.getSelectedItemPosition()).getId();
            } else {
                Toast.makeText(this, "Please select a saving goal for saving category", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (isEditMode) {
            transactionToEdit.setCategoryId(selectedCategory.getId());
            transactionToEdit.setType(type);
            transactionToEdit.setAmount(amount);
            transactionToEdit.setTransactionDate(date);
            transactionToEdit.setNote(note);
            transactionToEdit.setSavingGoalId(savingGoalId);
            userViewModel.updateTransaction(transactionToEdit);
            Toast.makeText(this, getString(R.string.transaction_updated), Toast.LENGTH_SHORT).show();
        } else {
            Transaction transaction = new Transaction(currentUserId, selectedCategory.getId(), type, amount, date, note);
            transaction.setSavingGoalId(savingGoalId);
            userViewModel.insertTransaction(transaction);
            Toast.makeText(this, getString(R.string.transaction_saved), Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}

