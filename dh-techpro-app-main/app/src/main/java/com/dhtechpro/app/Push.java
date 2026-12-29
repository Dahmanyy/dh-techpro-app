package com.dhtechpro.app;
import android.app.*;
import android.content.Intent;
import android.os.Build;
import com.google.firebase.messaging.*;

public class Push extends FirebaseMessagingService {
    // called only while the app is open; when closed, Android shows the message itself
    @Override public void onMessageReceived(RemoteMessage msg) {
        RemoteMessage.Notification n = msg.getNotification();
        if (n == null) return;
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "updates") : new Notification.Builder(this);
        Intent go = new Intent(this, Home.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        for (java.util.Map.Entry<String, String> d : msg.getData().entrySet()) go.putExtra(d.getKey(), d.getValue());
        PendingIntent open = PendingIntent.getActivity(this, (int) System.currentTimeMillis(), go, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify((int) System.currentTimeMillis(),
            b.setSmallIcon(R.drawable.mark).setContentTitle(n.getTitle()).setContentText(n.getBody()).setContentIntent(open).setAutoCancel(true).build());
    }
}
