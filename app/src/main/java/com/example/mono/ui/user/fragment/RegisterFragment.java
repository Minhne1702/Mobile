package com.example.mono.ui.user.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mono.R;
import com.example.mono.data.model.User;
import com.example.mono.ui.user.activity.AuthActivity;
import com.example.mono.viewmodel.UserViewModel;

import java.util.Date; // Import Date

public class RegisterFragment extends Fragment {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupListeners();
    }

    private void initViews(View view) {
        etFullName = view.findViewById(R.id.et_full_name_register);
        etEmail = view.findViewById(R.id.et_email_register);
        etPassword = view.findViewById(R.id.et_password_register);
        etConfirmPassword = view.findViewById(R.id.et_confirm_password_register);
        btnRegister = view.findViewById(R.id.btn_register);
        tvLogin = view.findViewById(R.id.tv_login_nav);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> handleRegister());
        tvLogin.setOnClickListener(v -> {
            if (getActivity() instanceof AuthActivity) {
                ((AuthActivity) getActivity()).navigateToLogin();
            }
        });
    }

    private void handleRegister() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(getContext(), R.string.fields_cannot_be_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(getContext(), R.string.passwords_do_not_match, Toast.LENGTH_SHORT).show();
            return;
        }

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setActive(true);
        newUser.setGender("");
        newUser.setAge(0);
        newUser.setPhoneNumber("");
        newUser.setJoinDate(new Date()); // GÁN NGÀY THAM GIA

        userViewModel.register(newUser);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        userViewModel.getRegistrationStatus().observe(getViewLifecycleOwner(), status -> {
            if (status > -1) { // Success
                Toast.makeText(getContext(), R.string.registration_success, Toast.LENGTH_SHORT).show();
                if (getActivity() instanceof AuthActivity) {
                    ((AuthActivity) getActivity()).navigateToLogin();
                }
            } else if (status == -2) { // Email exists
                Toast.makeText(getContext(), R.string.email_already_exists, Toast.LENGTH_SHORT).show();
            } else { // Other failure
                Toast.makeText(getContext(), R.string.registration_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }
}

