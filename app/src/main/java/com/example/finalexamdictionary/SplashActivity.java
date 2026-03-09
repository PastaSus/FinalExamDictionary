package com.example.finalexamdictionary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.finalexamdictionary.data.database.AppDatabase;

/**
 * Splash screen activity with animated logo and import progress.
 * Displays for 2.5 seconds or until data import completes.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2500; // 2.5 seconds minimum
    private static final String PREFS_NAME = "splash_prefs";
    private static final String KEY_FIRST_LAUNCH = "first_launch_complete";
    
    private Handler handler;
    private Runnable navigateRunnable;
    private boolean importComplete = false;
    private boolean delayComplete = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize views
        ImageView logoImage = findViewById(R.id.splash_logo);
        TextView appName = findViewById(R.id.splash_app_name);
        TextView tagline = findViewById(R.id.splash_tagline);
        ProgressBar progressBar = findViewById(R.id.splash_progress);
        TextView progressText = findViewById(R.id.splash_progress_text);

        // Load animations
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);

        // Start animations
        logoImage.startAnimation(scaleUp);
        appName.startAnimation(fadeIn);
        tagline.startAnimation(slideUp);

        // Initialize handler FIRST (before using it in simulateImportProgress)
        handler = new Handler(Looper.getMainLooper());
        navigateRunnable = this::navigateToMainActivity;

        // Check if first launch
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isFirstLaunch = !prefs.getBoolean(KEY_FIRST_LAUNCH, false);

        if (isFirstLaunch) {
            // Show progress bar on first launch
            progressBar.setVisibility(android.view.View.VISIBLE);
            progressText.setVisibility(android.view.View.VISIBLE);
            progressText.setText(R.string.importing_data);
            
            // Trigger database initialization (will import JSON)
            AppDatabase.getDatabase(this);
            
            // Simulate import progress
            simulateImportProgress(progressBar, progressText);
        } else {
            progressBar.setVisibility(android.view.View.GONE);
            progressText.setVisibility(android.view.View.GONE);
        }

        // Schedule navigation after delay
        handler.postDelayed(navigateRunnable, SPLASH_DELAY);
        delayComplete = false;
        
        // Mark delay as complete after SPLASH_DELAY
        handler.postDelayed(() -> {
            delayComplete = true;
            if (importComplete || !isFirstLaunch) {
                navigateToMainActivity();
            }
        }, SPLASH_DELAY);
    }

    /**
     * Simulate import progress animation
     */
    private void simulateImportProgress(ProgressBar progressBar, TextView progressText) {
        int[] progressSteps = {0, 25, 50, 75, 100};
        int[] delays = {0, 500, 1000, 1500, 2000};
        
        for (int i = 0; i < progressSteps.length; i++) {
            final int progress = progressSteps[i];
            handler.postDelayed(() -> {
                progressBar.setProgress(progress);
                progressText.setText(getString(R.string.import_progress, progress));
                
                if (progress == 100) {
                    importComplete = true;
                    if (delayComplete) {
                        navigateToMainActivity();
                    }
                }
            }, delays[i]);
        }
    }

    /**
     * Navigate to MainActivity and finish splash
     */
    private void navigateToMainActivity() {
        // Mark first launch as complete
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, true).apply();
        
        // Start main activity
        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        
        // Fade transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        
        // Finish splash activity
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
    }

    @Override
    public void onBackPressed() {
        // Prevent back button on splash screen - do nothing
        super.onBackPressed();
    }
}
