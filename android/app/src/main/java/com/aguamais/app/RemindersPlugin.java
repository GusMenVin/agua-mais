package com.aguamais.app;
import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
@CapacitorPlugin(name = "Reminders")
public class RemindersPlugin extends Plugin {
    @PluginMethod public void configure(PluginCall call) {
        boolean on = Boolean.TRUE.equals(call.getBoolean("on", false));
        int every = call.getInt("every", 60);
        String start = call.getString("start", "08:00");
        String end = call.getString("end", "22:00");
        Context ctx = getContext();
        SharedPreferences sp = ctx.getSharedPreferences("agua_reminders", Context.MODE_PRIVATE);
        sp.edit().putBoolean("on", on).putInt("every", every).putString("start", start).putString("end", end).apply();
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(ctx, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 42, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        if (on) {
            requestPermission();
            long interval = Math.max(20, every) * 60_000L;
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + interval, interval, pi);
        }
        call.resolve(new JSObject());
    }
    @PluginMethod public void test(PluginCall call) {
        requestPermission();
        ReminderReceiver.showNotification(getContext());
        call.resolve(new JSObject());
    }
    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= 33 && getActivity() != null &&
            ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }
}
