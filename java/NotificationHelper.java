package com.pla.editor;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;

/** Notifikasi wajib ada: saat aplikasi dibuka, saat memproses, dan saat selesai. */
public class NotificationHelper {
    public static final String CHANNEL_ID = "pla_editor";
    public static final int ID_PROCESSING = 1;
    public static final int ID_DONE = 2;

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "PLA Editor", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Notifikasi proses PLA Editor");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    public static void showProcessing(Context context, String text) {
        createChannel(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("PLA Editor sedang memproses")
                .setContentText(text)
                .setOngoing(true);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(ID_PROCESSING, builder.build());
    }

    /** Notifikasi progres unduh/proses, seperti alat download pada umumnya: ada persen dan MB-nya. */
    public static void showProgress(Context context, String title, String text, int progress, int max) {
        createChannel(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle(title)
                .setContentText(text)
                .setProgress(max, progress, false)
                .setOngoing(true);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(ID_PROCESSING, builder.build());
    }

    public static void showDone(Context context, String text) {
        createChannel(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("PLA Editor selesai")
                .setContentText(text)
                .setAutoCancel(true);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.cancel(ID_PROCESSING);
            manager.notify(ID_DONE, builder.build());
        }
    }
}
