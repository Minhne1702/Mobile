package com.example.mono.ui.user.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.data.model.User;
import com.example.mono.ui.BaseActivity;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends BaseActivity {

    private TextInputEditText etFullName, etEmail, etCurrentPassword, etNewPassword;
    private Button btnSaveChanges;
    private MaterialToolbar toolbar;

    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private long currentUserId;
    private User currentUser;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        sessionManager = new SessionManager(this);
        currentUserId = sessionManager.getUserId();

        initViews();
        setupToolbar();
        setupViewModel();

        btnSaveChanges.setOnClickListener(v -> saveChanges());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_edit_profile);
        etFullName = findViewById(R.id.et_full_name_edit);
        etEmail = findViewById(R.id.et_email_edit);
        etCurrentPassword = findViewById(R.id.et_current_password_edit);
        etNewPassword = findViewById(R.id.et_new_password_edit);
        btnSaveChanges = findViewById(R.id.btn_save_profile_changes);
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
        userViewModel.getLoggedInUser().observe(this, user -> {
            if (user != null) {
                currentUser = user;
                populateUserData(user);
            }
        });

        if (currentUserId != -1) {
            userViewModel.loadUserById(currentUserId);
        }
    }

    private void populateUserData(User user) {
        etFullName.setText(user.getFullName());
        etEmail.setText(user.getEmail());
    }

    private void saveChanges() {
        if (currentUser == null) return;

        String newFullName = etFullName.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();

        boolean hasChanges = false;

        if (!TextUtils.isEmpty(newFullName) && !newFullName.equals(currentUser.getFullName())) {
            currentUser.setFullName(newFullName);
            hasChanges = true;
        }
        if (!TextUtils.isEmpty(newEmail) && !newEmail.equals(currentUser.getEmail())) {
            currentUser.setEmail(newEmail);
            hasChanges = true;
        }

        if (!TextUtils.isEmpty(newPassword)) {
            if (TextUtils.isEmpty(currentPassword)) {
                Toast.makeText(this, "Please enter current password to change it", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!currentUser.getPassword().equals(currentPassword)) {
                Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                return;
            }
            currentUser.setPassword(newPassword);
            hasChanges = true;
        }

        if (hasChanges) {
            userViewModel.updateUser(currentUser);
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "No changes to save", Toast.LENGTH_SHORT).show();
        }
    }
}
