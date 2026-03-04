package com.example.mono.ui.user.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.mono.R;
import com.example.mono.ui.BaseActivity;
import com.example.mono.ui.user.fragment.ForgotPasswordFragment;
import com.example.mono.ui.user.fragment.LoginFragment;
import com.example.mono.ui.user.fragment.RegisterFragment;

public class AuthActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        if (savedInstanceState == null) {
            // Load LoginFragment by default
            navigateToLogin();
        }
    }

    public void navigateToLogin() {
        replaceFragment(new LoginFragment(), false);
    }

    public void navigateToRegister() {
        replaceFragment(new RegisterFragment(), true);
    }

    public void navigateToForgotPassword() {
        replaceFragment(new ForgotPasswordFragment(), true);
    }

    private void replaceFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }
}

