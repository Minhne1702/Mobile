package com.example.mono.ui.user.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.data.model.SavingGoal;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.user.adapter.SavingGoalAdapter;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ManageSavingGoalsActivity extends BaseActivity {

    private RecyclerView rvSavingGoals;
    private FloatingActionButton fabAddGoal;
    private SavingGoalAdapter adapter;
    private UserViewModel userViewModel;
    private MaterialToolbar toolbar;
    private SessionManager sessionManager;
    private long currentUserId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_saving_goals);

        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();

        fabAddGoal.setOnClickListener(v -> showAddGoalDialog());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_manage_goals);
        rvSavingGoals = findViewById(R.id.rv_saving_goals);
        fabAddGoal = findViewById(R.id.fab_add_saving_goal);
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
        adapter = new SavingGoalAdapter();
        rvSavingGoals.setLayoutManager(new LinearLayoutManager(this));
        rvSavingGoals.setAdapter(adapter);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        userViewModel.getSavingGoals().observe(this, goals -> {
            if (goals != null) {
                adapter.setGoals(goals);
            }
        });
        userViewModel.loadSavingGoals(currentUserId);
    }

    private void showAddGoalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_saving_goal, null);
        builder.setView(dialogView);

        final EditText etGoalName = dialogView.findViewById(R.id.et_goal_name);
        final EditText etTargetAmount = dialogView.findViewById(R.id.et_target_amount);

        builder.setTitle(R.string.add_new_saving_goal)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String goalName = etGoalName.getText().toString().trim();
                    String amountStr = etTargetAmount.getText().toString().trim();

                    if (TextUtils.isEmpty(goalName) || TextUtils.isEmpty(amountStr)) {
                        Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double targetAmount = Double.parseDouble(amountStr);
                        SavingGoal newGoal = new SavingGoal(currentUserId, goalName, targetAmount);
                        userViewModel.insertSavingGoal(newGoal);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .create().show();
    }
}
