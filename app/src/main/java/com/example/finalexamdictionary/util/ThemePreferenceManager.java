package com.example.finalexamdictionary.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Utility class for managing theme preferences.
 * Provides methods to save and retrieve the user's dark mode preference,
 * and apply it using AppCompatDelegate.
 */
public class ThemePreferenceManager {

    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";

    private final SharedPreferences prefs;

    public ThemePreferenceManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Check if dark mode is currently enabled.
     * @return true if dark mode is enabled, false otherwise
     */
    public boolean isDarkModeEnabled() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    /**
     * Save dark mode preference and apply it immediately.
     * @param enabled true to enable dark mode, false for light mode
     */
    public void setDarkModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
        applyTheme(enabled);
    }

    /**
     * Toggle the current theme between light and dark.
     * @return the new theme state (true = dark, false = light)
     */
    public boolean toggleTheme() {
        boolean newMode = !isDarkModeEnabled();
        setDarkModeEnabled(newMode);
        return newMode;
    }

    /**
     * Apply the saved theme preference without changing it.
     * Should be called in Application.onCreate() before any Activity is created.
     */
    public void applySavedTheme() {
        applyTheme(isDarkModeEnabled());
    }

    /**
     * Apply theme using AppCompatDelegate.
     * @param darkMode true for dark theme, false for light theme
     */
    private void applyTheme(boolean darkMode) {
        int mode = darkMode
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO;
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
