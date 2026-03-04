package com.example.mono.ui.user.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.data.model.Feedback;
import com.example.mono.ui.BaseActivity;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class SendFeedbackActivity extends BaseActivity {

    private MaterialToolbar toolbar;
    private EditText etTitle, etMessage;
    private MaterialButton btnSubmit;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_feedback);

        initViews();
        setupToolbar();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_send_feedback);
        etTitle = findViewById(R.id.et_feedback_title);
        etMessage = findViewById(R.id.et_feedback_message);
        btnSubmit = findViewById(R.id.btn_submit_feedback);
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
    }

    private void setupListeners() {
        btnSubmit.setOnClickListener(v -> submitFeedback());
    }

    private void submitFeedback() {
        String title = etTitle.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Title cannot be empty");
            etTitle.requestFocus();
            return;
        }

        if (message.isEmpty()) {
            etMessage.setError("Message cannot be empty");
            etMessage.requestFocus();
            return;
        }

        // Assuming the current logged-in user's ID is 1L.
        long currentUserId = 1L;
        Feedback feedback = new Feedback(currentUserId, title, message);
        userViewModel.sendFeedback(feedback);

        Toast.makeText(this, "Feedback sent successfully. Thank you!", Toast.LENGTH_LONG).show();
        finish(); // Close the activity after submitting
    }
}
