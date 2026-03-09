package com.example.finalexamdictionary;

import android.app.Application;

import com.example.finalexamdictionary.util.ThemePreferenceManager;

/**
 * Application class for the IT Dictionary app.
 * Responsible for initializing global settings like theme preference
 * before any Activity is created.
 */
public class DictionaryApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Apply saved theme preference before any Activity is created
        ThemePreferenceManager themeManager = new ThemePreferenceManager(this);
        themeManager.applySavedTheme();
    }
}
