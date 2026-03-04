package com.example.mono.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.LocaleList;

import androidx.preference.PreferenceManager;

import com.example.mono.R;

import java.util.Locale;

public class LocaleHelper {

    public static void applyLanguage(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String langKey = context.getString(R.string.settings_language_key);
        String defaultLang = context.getString(R.string.settings_language_default_value);
        String lang = prefs.getString(langKey, defaultLang);

        updateResources(context, lang);
    }

    /**
     * Cập nhật ngôn ngữ cho một Context cụ thể (thường là BaseActivity).
     */
    public static Context updateBaseContextLocale(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String langKey = context.getString(R.string.settings_language_key);
        String defaultLang = context.getString(R.string.settings_language_default_value);
        String lang = prefs.getString(langKey, defaultLang);
        return updateResources(context, lang);
    }

    private static Context updateResources(Context context, String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());

        config.setLocale(locale);
        context = context.createConfigurationContext(config);

        return context;
    }
}
