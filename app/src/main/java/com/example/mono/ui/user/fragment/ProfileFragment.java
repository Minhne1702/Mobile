package com.example.mono.ui.user.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.ui.user.activity.AuthActivity;
import com.example.mono.ui.user.activity.EditProfileActivity;
import com.example.mono.ui.user.activity.ManageRecurringActivity;
import com.example.mono.ui.user.activity.ManageSavingGoalsActivity;
import com.example.mono.ui.user.activity.SendFeedbackActivity;
import com.example.mono.ui.user.activity.SettingsActivity; // Bổ sung import
import com.example.mono.ui.user.activity.UserCategoryManagementActivity;
import com.example.mono.utils.SessionManager;
import com.example.mono.viewmodel.UserViewModel;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileEmail;
    private Button btnLogout;
    private MaterialButton btnAccountInfo, btnManageCategories, btnSendFeedback, btnManageSavingGoals, btnManageRecurring, btnSettings; // Thêm btnSettings
    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private long currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        currentUserId = sessionManager.getUserId();

        initViews(view);
        setupViewModel();
        setupListeners();
    }

    private void initViews(View view) {
        tvProfileName = view.findViewById(R.id.tv_profile_name);
        tvProfileEmail = view.findViewById(R.id.tv_profile_email);
        btnLogout = view.findViewById(R.id.btn_logout);
        btnAccountInfo = view.findViewById(R.id.btn_account_info);
        btnManageCategories = view.findViewById(R.id.btn_manage_categories);
        btnSendFeedback = view.findViewById(R.id.btn_send_feedback);
        btnManageSavingGoals = view.findViewById(R.id.btn_manage_saving_goals);
        btnManageRecurring = view.findViewById(R.id.btn_manage_recurring);
        btnSettings = view.findViewById(R.id.btn_settings); // Tìm nút Settings
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        userViewModel.getLoggedInUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvProfileName.setText(user.getFullName());
                tvProfileEmail.setText(user.getEmail());
            }
        });
        if (currentUserId != -1) {
            userViewModel.loadUserById(currentUserId);
        }
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());

        btnAccountInfo.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), EditProfileActivity.class));
        });

        btnManageCategories.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), UserCategoryManagementActivity.class));
        });

        btnSendFeedback.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), SendFeedbackActivity.class));
        });

        btnManageSavingGoals.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ManageSavingGoalsActivity.class));
        });

        btnManageRecurring.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ManageRecurringActivity.class));
        });

        // Bổ sung listener cho nút Settings
        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), SettingsActivity.class));
        });
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirmation)
                .setPositiveButton(R.string.logout, (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(getActivity(), AuthActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

