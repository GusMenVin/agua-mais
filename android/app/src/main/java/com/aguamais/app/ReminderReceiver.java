package com.aguamais.app;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.app.KeyguardManager;
import android.os.Build;
import android.os.PowerManager;
import androidx.core.app.NotificationCompat;
import java.util.Calendar;
public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        SharedPreferences sp = ctx.getSharedPreferences("agua_reminders", Context.MODE_PRIVATE);
        if (!sp.getBoolean("on", false)) return;
        int now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60 + Calendar.getInstance().get(Calendar.MINUTE);
        int start = parse(sp.getString("start", "08:00")), end = parse(sp.getString("end", "22:00"));
        boolean inside = start == end || (start < end ? (now >= start && now <= end) : (now >= start || now <= end));
        if (inside) showNotification(ctx);
    }
    private int parse(String s) { try { String[] p = s.split(":"); return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]); } catch (Exception e) { return 0; } }
    static void showNotification(Context ctx) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            // New channel ID: IMPORTANCE_HIGH makes the pop-up (heads-up) appear on screen.
            // Android keeps the old channel's settings, so reusing "agua" would not fix it.
            NotificationChannel ch = new NotificationChannel("agua_popup", "Lembretes de água", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Mostra o aviso na tela na hora de beber água");
            ch.enableVibration(true);
            ch.setVibrationPattern(new long[]{0, 300, 200, 300});
            nm.createNotificationChannel(ch);
            nm.deleteNotificationChannel("agua");
        }
        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, "agua_popup")
            .setSmallIcon(R.drawable.ic_stat_droplet)
            .setContentTitle("Hora de beber água 💧")
            .setContentText("Cuide da sua hidratação!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVibrate(new long[]{0, 300, 200, 300})
            .setTimeoutAfter(15000)
            .setContentIntent(pi).setAutoCancel(true);
        // Full-screen só com a tela apagada/bloqueada: no Android 13 (e anteriores)
        // o fullScreenIntent com a tela ligada vira um pop-up que fica fixo até
        // arrastar pro lado. Com a tela ligada, o canal de alta importância já
        // mostra o pop-up normal, que some sozinho.
        PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
        KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
        boolean screenOff = pm == null || !pm.isInteractive();
        boolean locked = km != null && km.isKeyguardLocked();
        if (screenOff || locked) b.setFullScreenIntent(pi, true);
        try { nm.notify((int) (System.currentTimeMillis() % 100000), b.build()); } catch (SecurityException ignored) {}
    }
}
