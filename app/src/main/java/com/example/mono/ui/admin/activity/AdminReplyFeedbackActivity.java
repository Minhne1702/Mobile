package com.example.mono.ui.admin.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.ui.BaseActivity;
import com.example.mono.viewmodel.AdminViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class AdminReplyFeedbackActivity extends BaseActivity {

    public static final String EXTRA_FEEDBACK_ID = "extra_feedback_id";
    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_ORIGINAL_MESSAGE = "extra_original_message";

    private MaterialToolbar toolbar;
    private TextView tvOriginalMessage;
    private EditText etReplyMessage;
    private Button btnSendReply;

    private AdminViewModel adminViewModel;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reply_feedback);

        initViews();
        setupToolbar();
        setupViewModel();

        String originalMessage = getIntent().getStringExtra(EXTRA_ORIGINAL_MESSAGE);
        userId = getIntent().getLongExtra(EXTRA_USER_ID, -1);

        if (originalMessage != null) {
            tvOriginalMessage.setText(originalMessage);
        }

        btnSendReply.setOnClickListener(v -> sendReply());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_reply_feedback);
        tvOriginalMessage = findViewById(R.id.tv_original_message);
        etReplyMessage = findViewById(R.id.et_reply_message);
        btnSendReply = findViewById(R.id.btn_send_reply);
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

    private void sendReply() {
        String replyMessage = etReplyMessage.getText().toString().trim();
        if (replyMessage.isEmpty()) {
            Toast.makeText(this, "Reply message cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId != -1) {
            String title = "Reply to your feedback";
            adminViewModel.sendReplyToUser(userId, title, replyMessage);
            Toast.makeText(this, "Reply sent successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error: Could not find user to reply to", Toast.LENGTH_SHORT).show();
        }
    }
}

