package com.example.mono.ui.admin.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.user.activity.AuthActivity;
import com.example.mono.viewmodel.AdminViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class AdminDashboardActivity extends BaseActivity {

    private MaterialToolbar toolbar;
    private TextView tvTotalUsers, tvActiveUsers;
    private MaterialCardView cardManageUsers, cardManageCategories, cardViewFeedback, cardSendNotification;
    private AdminViewModel adminViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        initViews();
        setupToolbar();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_admin_dashboard);
        tvTotalUsers = findViewById(R.id.tv_total_users);
        tvActiveUsers = findViewById(R.id.tv_active_users);
        cardManageUsers = findViewById(R.id.card_manage_users);
        cardManageCategories = findViewById(R.id.card_manage_categories);
        cardViewFeedback = findViewById(R.id.card_view_feedback);
        cardSendNotification = findViewById(R.id.card_send_notification);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
    }

    private void setupViewModel() {
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        adminViewModel.getAllUsers().observe(this, users -> {
            if (users != null) {
                tvTotalUsers.setText(String.format(Locale.US, "%d", users.size()));
                long activeCount = users.stream().filter(user -> user.isActive()).count();
                tvActiveUsers.setText(String.format(Locale.US, "%d", activeCount));
            }
        });
        adminViewModel.loadAllUsers();
    }

    private void setupListeners() {
        cardManageUsers.setOnClickListener(v -> startActivity(new Intent(this, AdminUserListActivity.class)));
        cardManageCategories.setOnClickListener(v -> startActivity(new Intent(this, AdminCategoryManagementActivity.class)));
        cardViewFeedback.setOnClickListener(v -> startActivity(new Intent(this, AdminFeedbackActivity.class)));
        cardSendNotification.setOnClickListener(v -> startActivity(new Intent(this, AdminSendNotificationActivity.class)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_admin_logout) {
            // Navigate back to the user authentication flow and clear the task stack
            Intent intent = new Intent(AdminDashboardActivity.this, AuthActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

