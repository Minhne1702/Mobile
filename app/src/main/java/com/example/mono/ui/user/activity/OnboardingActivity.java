package com.example.mono.ui.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mono.R;
import com.example.mono.ui.BaseActivity;

public class OnboardingActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        Button btnGetStarted = findViewById(R.id.btn_get_started);
        TextView tvLoginPrompt = findViewById(R.id.tv_login_prompt);

        btnGetStarted.setOnClickListener(v -> navigateToAuth());
        tvLoginPrompt.setOnClickListener(v -> navigateToAuth());
    }

    private void navigateToAuth() {
        Intent intent = new Intent(OnboardingActivity.this, AuthActivity.class);
        startActivity(intent);
        finish(); // Optional: finish so user can't go back to onboarding
    }
}
