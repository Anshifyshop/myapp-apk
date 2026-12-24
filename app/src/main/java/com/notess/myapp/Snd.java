package com.notess.myapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

class Snd {
    static Uri uri(Context c) { return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.notif_edca5503); }

    static void make(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        AudioAttributes a = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        String[][] all = { {"anshify_edca5503", "Notifications"}, {"anshify_chat_edca5503", "Chat messages"} };
        for (String[] x : all) {
            NotificationChannel ch = new NotificationChannel(x[0], x[1], NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(uri(c), a);
            nm.createNotificationChannel(ch);
        }
        nm.deleteNotificationChannel("anshify");
        nm.deleteNotificationChannel("anshify_chat");
    }
}
