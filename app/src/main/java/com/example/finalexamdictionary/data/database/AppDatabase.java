package com.example.finalexamdictionary.data.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.finalexamdictionary.data.dao.FavoriteDao;
import com.example.finalexamdictionary.data.dao.SearchHistoryDao;
import com.example.finalexamdictionary.data.dao.TermDao;
import com.example.finalexamdictionary.data.entity.FavoriteEntity;
import com.example.finalexamdictionary.data.entity.SearchHistoryEntity;
import com.example.finalexamdictionary.data.entity.TermEntity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room Database singleton for the IT Dictionary.
 * Uses a pre-populated callback to insert sample data on first creation.
 * Updated to version 3 with JSON import for 300+ IT terms, favorites, and search history.
 */
@Database(entities = {TermEntity.class, FavoriteEntity.class, SearchHistoryEntity.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "it_dictionary.db";
    private static final String PREFS_NAME = "dictionary_prefs";
    private static final String KEY_DATA_IMPORTED = "data_imported";
    private static final String TAG = "AppDatabase";
    private static volatile AppDatabase INSTANCE;

    // Thread pool for database operations
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract TermDao termDao();
    public abstract FavoriteDao favoriteDao();
    public abstract SearchHistoryDao searchHistoryDao();

    /**
     * Get the singleton database instance.
     * Uses double-checked locking for thread safety.
     * @param context Application context
     * @return The database instance
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .addCallback(new DatabaseCallback(context))
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback to pre-populate the database with IT terms from JSON.
     */
    private static class DatabaseCallback extends RoomDatabase.Callback {

        private final Context context;

        DatabaseCallback(Context context) {
            this.context = context;
        }

        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            Log.d(TAG, "Database created, scheduling data import");
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            // Check if data has already been imported
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            boolean dataImported = prefs.getBoolean(KEY_DATA_IMPORTED, false);
            
            if (!dataImported) {
                Log.d(TAG, "Data not yet imported, starting import from JSON");
                databaseWriteExecutor.execute(() -> {
                    AppDatabase database = INSTANCE;
                    if (database != null) {
                        importDataFromJson(database, context);
                    }
                });
            } else {
                Log.d(TAG, "Data already imported, skipping");
            }
        }

        private void importDataFromJson(AppDatabase database, Context context) {
            try {
                // Read JSON from assets
                String jsonString = readJsonFromAssets(context, "it_terms.json");
                
                // Parse JSON
                Gson gson = new Gson();
                Type termsListType = new TypeToken<TermsJson>(){}.getType();
                TermsJson termsJson = gson.fromJson(jsonString, termsListType);
                
                if (termsJson != null && termsJson.terms != null) {
                    List<TermData> terms = termsJson.terms;
                    Log.d(TAG, "Importing " + terms.size() + " terms from JSON");
                    
                    TermDao dao = database.termDao();
                    
                    // Insert in batches of 50 for better performance
                    int batchSize = 50;
                    int totalInserted = 0;
                    
                    for (int i = 0; i < terms.size(); i += batchSize) {
                        int end = Math.min(i + batchSize, terms.size());
                        List<TermData> batch = terms.subList(i, end);
                        
                        // Convert to TermEntity array with phonetic support
                        TermEntity[] entities = new TermEntity[batch.size()];
                        for (int j = 0; j < batch.size(); j++) {
                            TermData termData = batch.get(j);
                            TermEntity entity = new TermEntity();
                            entity.setTerm(termData.term);
                            entity.setPhonetic(termData.phonetic);
                            entity.setDefinition(termData.definition);
                            entity.setCategory(termData.category);
                            entity.setExampleUsage(termData.exampleUsage);
                            entities[j] = entity;
                        }
                        
                        dao.insertAll(entities);
                        totalInserted += entities.length;
                        
                        // Small delay to prevent UI freezing
                        try {
                            Thread.sleep(10);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                    
                    // Mark data as imported
                    SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    prefs.edit().putBoolean(KEY_DATA_IMPORTED, true).apply();
                    
                    Log.d(TAG, "Successfully imported " + totalInserted + " terms");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error importing data from JSON", e);
            }
        }

        private String readJsonFromAssets(Context context, String fileName) throws IOException {
            StringBuilder stringBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(context.getAssets().open(fileName)))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line);
                }
            }
            return stringBuilder.toString();
        }
    }

    /**
     * Helper class for JSON parsing
     */
    private static class TermsJson {
        List<TermData> terms;
    }

    /**
     * Helper class for individual term data
     */
    private static class TermData {
        String term;
        String phonetic;
        String definition;
        String category;
        String exampleUsage;
    }
}
