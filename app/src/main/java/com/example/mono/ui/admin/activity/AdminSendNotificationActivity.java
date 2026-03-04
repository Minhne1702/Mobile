package com.example.mono.ui.admin.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.ui.BaseActivity;
import com.example.mono.viewmodel.AdminViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AdminSendNotificationActivity extends BaseActivity {

    private MaterialToolbar toolbar;
    private TextInputEditText etTitle, etMessage;
    private MaterialButton btnSend;
    private AdminViewModel adminViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_send_notification);

        initViews();
        setupToolbar();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_send_notification);
        etTitle = findViewById(R.id.et_notification_title);
        etMessage = findViewById(R.id.et_notification_message);
        btnSend = findViewById(R.id.btn_send_notification);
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
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
    }

    private void setupListeners() {
        btnSend.setOnClickListener(v -> sendNotification());
    }

    private void sendNotification() {
        String title = etTitle.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title cannot be empty");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(message)) {
            etMessage.setError("Message cannot be empty");
            etMessage.requestFocus();
            return;
        }

        // Call ViewModel to send the notification to all users
        adminViewModel.sendNotificationToAllUsers(title, message);

        Toast.makeText(this, "Notification sent successfully!", Toast.LENGTH_SHORT).show();
        finish(); // Close the activity after sending
    }
}
