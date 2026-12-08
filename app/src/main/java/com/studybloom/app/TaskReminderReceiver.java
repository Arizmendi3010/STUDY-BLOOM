package com.studybloom.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class TaskReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "studybloom_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {

        String title = intent.getStringExtra("title");

        if (title == null || title.isEmpty()) {
            title = "Tienes una tarea pendiente";
        }

        NotificationManager manager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE);

        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Recordatorios de StudyBloom",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                    "Avisos de tareas y actividades escolares");

            manager.createNotificationChannel(channel);
        }

        Intent openApp = new Intent(context, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openApp,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification =
                new Notification.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("🌸 Recordatorio StudyBloom")
                        .setContentText(title)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true)
                        .setPriority(Notification.PRIORITY_HIGH)
                        .build();

        manager.notify(
                (int) System.currentTimeMillis(),
                notification
        );
    }
}
