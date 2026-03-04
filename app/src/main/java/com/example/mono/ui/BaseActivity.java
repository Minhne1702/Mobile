package com.example.mono.ui;

import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mono.utils.LocaleHelper;

/**
 * Một Activity cơ sở để xử lý việc áp dụng Ngôn ngữ (Locale)
 * cho tất cả các Activity kế thừa nó.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {

        super.attachBaseContext(LocaleHelper.updateBaseContextLocale(newBase));
    }
}
