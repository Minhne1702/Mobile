package com.example.mono.ui.user.fragment;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.preference.PreferenceFragmentCompat;

import com.example.mono.R;
import com.example.mono.utils.LocaleHelper;

public class SettingsFragment extends PreferenceFragmentCompat implements SharedPreferences.OnSharedPreferenceChangeListener {
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);
    }

    @Override
    public void onResume() {
        super.onResume();
        getPreferenceManager().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onPause() {
        super.onPause();
        getPreferenceManager().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
    }

    /**
     * Lắng nghe thay đổi trong Cài đặt
     */
    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        String langKey = getString(R.string.settings_language_key);
        if (key != null && key.equals(langKey)) {
            // Khi người dùng đổi ngôn ngữ, áp dụng và "tải lại" Activity
            LocaleHelper.applyLanguage(requireContext());
            if (getActivity() != null) {
                getActivity().recreate();
            }
        }
    }
}

