package com.example.finalexamdictionary.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.finalexamdictionary.MainActivity;
import com.example.finalexamdictionary.R;
import com.example.finalexamdictionary.data.entity.TermEntity;

/**
 * Worker for Word of the Day notifications.
 */
public class WordOfDayWorker extends Worker {

    private static final String CHANNEL_ID = "word_of_day_channel";
    private static final int NOTIFICATION_ID = 1;

    public WordOfDayWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        
        // Create notification channel
        createNotificationChannel(context);
        
        // Get current Word of the Day
        WordOfTheDayService service = new WordOfTheDayService((android.app.Application) context);
        TermEntity wod = service.getCurrentWordOfDay().getValue();
        
        if (wod == null) {
            service.selectNewWordOfDay();
            wod = service.getCurrentWordOfDay().getValue();
            if (wod == null) {
                return Result.retry();
            }
        }
        
        // Check notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) 
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return Result.failure();
            }
        }
        
        // Create intent for notification click
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("word_of_day_id", wod.getId());
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 0, intent, 
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );
        
        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Word of the Day: " + wod.getTerm())
            .setContentText(wod.getDefinition().substring(0, Math.min(100, wod.getDefinition().length())) + "...")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);
        
        // Show notification
        NotificationManager notificationManager = 
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(NOTIFICATION_ID, builder.build());
        
        return Result.success();
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Word of the Day";
            String description = "Daily notifications for IT Dictionary Word of the Day";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}