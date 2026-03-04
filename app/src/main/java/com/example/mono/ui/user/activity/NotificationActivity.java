package com.example.mono.ui.user.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mono.R;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.user.adapter.NotificationAdapter;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class NotificationActivity extends BaseActivity {

    private UserViewModel userViewModel;
    private RecyclerView rvNotifications;
    private NotificationAdapter adapter;
    private SessionManager sessionManager;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();

        if (currentUserId != -1) {
            userViewModel.loadUserNotifications(currentUserId);
        }
    }

    private void initViews() {
        rvNotifications = findViewById(R.id.rv_notifications);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar_notifications);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        adapter = new NotificationAdapter(this);
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(adapter);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        userViewModel.getUserNotifications().observe(this, notifications -> {
            if (notifications != null) {
                adapter.setNotifications(notifications);
            }
        });
    }
}
