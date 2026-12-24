package com.aguamais.app;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
public class WaterWidget extends AppWidgetProvider {
    static final String ACTION_ADD = "com.aguamais.app.WIDGET_ADD";
    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        WaterState.updateWidgets(ctx);
    }
    @Override public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        if (ACTION_ADD.equals(intent.getAction())) {
            SharedPreferences sp = WaterState.prefs(ctx);
            int cup = sp.getInt("cupMl", 250);
            long now = System.currentTimeMillis();
            // Queue every widget cup; the app imports them all next time it
            // opens, so several widget-only cups in a row are all kept.
            String queue = sp.getString("pendingQueue", "");
            String entry = cup + ":" + now;
            queue = queue.isEmpty() ? entry : queue + "," + entry;
            final int oldTotal = WaterState.totalToday(ctx);
            final int newTotal = oldTotal + cup;
            sp.edit().putString("pendingQueue", queue)
                     .putString("dateKey", WaterState.todayKey())
                     .putInt("totalMl", newTotal)
                     .apply();
            // Animação da água preenchendo: o total e a barrinha sobem
            // em passos curtos até o novo valor.
            final PendingResult result = goAsync();
            final Context appCtx = ctx.getApplicationContext();
            new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        int steps = 16;
                        for (int i = 1; i <= steps; i++) {
                            int shown = oldTotal + (newTotal - oldTotal) * i / steps;
                            WaterState.updateWidgetsAnimated(appCtx, shown, i * 0.55);
                            Thread.sleep(40);
                        }
                        WaterState.updateWidgets(appCtx);
                    } catch (InterruptedException e) {
                        WaterState.updateWidgets(appCtx);
                    } finally {
                        result.finish();
                    }
                }
            }).start();
        }
    }
    @Override public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager mgr, int id, Bundle newOptions) {
        WaterState.updateOne(ctx, mgr, id, this instanceof WaterWidgetSmall);
    }
}
