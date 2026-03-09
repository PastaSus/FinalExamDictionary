package com.example.finalexamdictionary.service;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.finalexamdictionary.data.dao.TermDao;
import com.example.finalexamdictionary.data.database.AppDatabase;
import com.example.finalexamdictionary.data.entity.TermEntity;

import java.util.Calendar;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing Word of the Day functionality.
 * Selects random terms and schedules daily notifications.
 */
public class WordOfTheDayService {

    private static final String PREFS_NAME = "wod_prefs";
    private static final String KEY_CURRENT_TERM_ID = "current_wod_id";
    private static final String KEY_LAST_UPDATED = "wod_last_updated";
    private static final String WORK_NAME = "word_of_the_day_work";
    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000;

    private final TermDao termDao;
    private final SharedPreferences prefs;
    private final Random random;
    private final MutableLiveData<TermEntity> currentWordOfDay;

    public WordOfTheDayService(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        this.termDao = db.termDao();
        this.prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE);
        this.random = new Random();
        this.currentWordOfDay = new MutableLiveData<>();
        
        // Load current WOD on init
        loadCurrentWordOfDay();
    }

    /**
     * Get current Word of the Day as LiveData.
     * @return LiveData of current term
     */
    public LiveData<TermEntity> getCurrentWordOfDay() {
        return currentWordOfDay;
    }

    /**
     * Load current Word of the Day from preferences or select new one.
     */
    private void loadCurrentWordOfDay() {
        long lastUpdated = prefs.getLong(KEY_LAST_UPDATED, 0);
        long now = System.currentTimeMillis();
        
        // Check if we need a new word (if more than a day has passed)
        if (now - lastUpdated > ONE_DAY_MS) {
            selectNewWordOfDay();
        } else {
            int termId = prefs.getInt(KEY_CURRENT_TERM_ID, -1);
            if (termId != -1) {
                // Load from database in background
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    TermEntity term = termDao.findById(termId);
                    currentWordOfDay.postValue(term);
                });
            } else {
                selectNewWordOfDay();
            }
        }
    }

    /**
     * Select a new random Word of the Day.
     */
    public void selectNewWordOfDay() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TermEntity> allTerms = termDao.getAllTermsList();
            if (allTerms != null && !allTerms.isEmpty()) {
                TermEntity selected = allTerms.get(random.nextInt(allTerms.size()));
                
                // Save to prefs
                prefs.edit()
                    .putInt(KEY_CURRENT_TERM_ID, selected.getId())
                    .putLong(KEY_LAST_UPDATED, System.currentTimeMillis())
                    .apply();
                
                // Update LiveData
                currentWordOfDay.postValue(selected);
            }
        });
    }

    /**
     * Schedule daily Word of the Day notification.
     * @param application Application context
     * @param hour Hour of day (0-23)
     * @param minute Minute of hour (0-59)
     */
    public static void scheduleDailyNotification(Application application, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        
        // If time has passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        
        long initialDelay = calendar.getTimeInMillis() - System.currentTimeMillis();
        
        // Create constraints
        Constraints constraints = new Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .build();
        
        // Create periodic work request
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
            WordOfDayWorker.class,
            24, TimeUnit.HOURS
        )
        .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
        .setConstraints(constraints)
        .build();
        
        // Enqueue work
        WorkManager.getInstance(application).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        );
    }

    /**
     * Cancel scheduled Word of the Day notifications.
     * @param application Application context
     */
    public static void cancelScheduledNotifications(Application application) {
        WorkManager.getInstance(application).cancelUniqueWork(WORK_NAME);
    }
}