package com.example.mono.ui.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

// Import BaseActivity
import com.example.mono.ui.BaseActivity;
import com.example.mono.R;
import com.example.mono.ui.admin.activity.AdminLoginActivity;
import com.example.mono.utils.SecretGestureListener;
import com.example.mono.utils.SessionManager;

// Kế thừa từ BaseActivity
public class SplashActivity extends BaseActivity {

    private static final long SPLASH_DELAY = 2000; // 2 seconds

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splash_logo);

        // Define the navigation logic
        navigateNext = () -> {
            SessionManager sessionManager = new SessionManager(this);
            if (sessionManager.isLoggedIn()) {
                // If user is logged in, go to MainActivity
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                // If not logged in, go to OnboardingActivity
                startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
            }
            finish();
        };

        // Setup secret gesture to open admin login
        logo.setOnTouchListener(new SecretGestureListener(this, () -> {
            // IMPORTANT: Cancel the automatic navigation first
            handler.removeCallbacks(navigateNext);
            // Then start the admin activity
            startActivity(new Intent(SplashActivity.this, AdminLoginActivity.class));
        }));

        // Schedule the automatic navigation
        handler.postDelayed(navigateNext, SPLASH_DELAY);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove any pending callbacks to avoid memory leaks when the activity is destroyed
        handler.removeCallbacks(navigateNext);
    }
}

