package com.dhtechpro.app;
import android.app.*;
import android.os.Build;
import com.google.firebase.messaging.FirebaseMessaging;

public class Notify {
    static String get(String url) throws Exception {
        try (java.util.Scanner s = new java.util.Scanner(new java.net.URL(url).openStream(), "UTF-8")) { return s.useDelimiter("\\A").next(); }
    }
    static void setup(Activity a) {
        FirebaseMessaging.getInstance().subscribeToTopic("updates_" + BuildConfig.FLAVOR);
        NotificationManager m = (NotificationManager) a.getSystemService(Activity.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) m.createNotificationChannel(new NotificationChannel("updates", "Updates", NotificationManager.IMPORTANCE_HIGH));
        if (Build.VERSION.SDK_INT >= 33) a.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        android.app.job.JobScheduler js = (android.app.job.JobScheduler) a.getSystemService(Activity.JOB_SCHEDULER_SERVICE);
        js.cancelAll();
        topic(a.getSharedPreferences("s", 0));
    }
    // customers listen to their own topic, technicians to "tech"
    static void topic(android.content.SharedPreferences s) {
        android.content.SharedPreferences t = s;
        String want = BuildConfig.FLAVOR.equals("technician") ? (s.contains("uuid") ? "tech" : "")
            : (s.contains("refresh") ? "user_" + s.getString("id", "") : "");
        if (!want.isEmpty()) FirebaseMessaging.getInstance().subscribeToTopic(want);
    }
    static void leave() { FirebaseMessaging.getInstance().deleteToken(); }
}
