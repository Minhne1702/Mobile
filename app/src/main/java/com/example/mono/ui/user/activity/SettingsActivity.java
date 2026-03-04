package com.example.mono.ui.user.activity;

import android.os.Bundle;

import androidx.annotation.Nullable;
// Import BaseActivity thay vì AppCompatActivity
import com.example.mono.ui.BaseActivity;

import com.example.mono.R;
import com.example.mono.ui.user.fragment.SettingsFragment;
import com.google.android.material.appbar.MaterialToolbar;

// Kế thừa từ BaseActivity
public class SettingsActivity extends BaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_fragment_container, new SettingsFragment())
                    .commit();
        }
    }
}

