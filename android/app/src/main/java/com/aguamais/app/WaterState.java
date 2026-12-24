package com.aguamais.app;
import android.appwidget.AppWidgetManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.RemoteViews;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class WaterState {
    static final String PREFS = "agua_widget";
    static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    static String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
    static int totalToday(Context ctx) {
        SharedPreferences sp = prefs(ctx);
        return todayKey().equals(sp.getString("dateKey", "")) ? sp.getInt("totalMl", 0) : 0;
    }
    static void updateWidgetsAnimated(Context ctx, int displayTotal, double phase) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, WaterWidget.class));
        for (int id : ids) updateOne(ctx, mgr, id, false, displayTotal, phase);
        int[] small = mgr.getAppWidgetIds(new ComponentName(ctx, WaterWidgetSmall.class));
        for (int id : small) updateOne(ctx, mgr, id, true, displayTotal, phase);
    }
    // Círculo com onda de água preenchendo até a porcentagem da meta,
    // como no GIF que o Gustavo mandou.
    static Bitmap drawWater(int pct, double phase) {
        int size = 300;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float r = size / 2f - 2;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.parseColor("#E8F6FD"));
        c.drawCircle(size / 2f, size / 2f, r, paint);
        Path clip = new Path();
        clip.addCircle(size / 2f, size / 2f, r, Path.Direction.CW);
        c.clipPath(clip);
        float level = size - (pct / 100f) * size;
        double amp = pct <= 0 || pct >= 100 ? 0 : 11;
        // onda de trás, mais clara
        paint.setColor(Color.parseColor("#7DD3FC"));
        c.drawPath(wavePath(size, level - 6, amp, phase + Math.PI), paint);
        // onda da frente
        paint.setColor(Color.parseColor("#0284C7"));
        c.drawPath(wavePath(size, level, amp, phase), paint);
        return bmp;
    }
    private static Path wavePath(int size, float level, double amp, double phase) {
        Path path = new Path();
        path.moveTo(0, size);
        for (int x = 0; x <= size; x += 6) {
            double y = level + Math.sin((x / (double) size) * Math.PI * 2 + phase) * amp;
            path.lineTo(x, (float) y);
        }
        path.lineTo(size, size);
        path.close();
        return path;
    }
    static void updateWidgets(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, WaterWidget.class));
        for (int id : ids) updateOne(ctx, mgr, id, false);
        int[] small = mgr.getAppWidgetIds(new ComponentName(ctx, WaterWidgetSmall.class));
        for (int id : small) updateOne(ctx, mgr, id, true);
    }
    static void updateOne(Context ctx, AppWidgetManager mgr, int widgetId, boolean compact) {
        updateOne(ctx, mgr, widgetId, compact, totalToday(ctx), 0);
    }
    static void updateOne(Context ctx, AppWidgetManager mgr, int widgetId, boolean compact, int total, double phase) {
        SharedPreferences sp = prefs(ctx);
        int goal = sp.getInt("goalMl", 2000);
        int cup = sp.getInt("cupMl", 250);
        int pct = goal > 0 ? (total >= goal ? 100 : Math.min(99, total * 100 / goal)) : 0;
        RemoteViews v = new RemoteViews(ctx.getPackageName(), compact ? R.layout.widget_water_small : R.layout.widget_water);
        Intent open = new Intent(ctx, MainActivity.class);
        v.setOnClickPendingIntent(R.id.widgetRoot, PendingIntent.getActivity(ctx, 30, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Intent action = new Intent(ctx, WaterWidget.class);
        action.setAction(WaterWidget.ACTION_ADD);
        v.setOnClickPendingIntent(R.id.widgetButton, PendingIntent.getBroadcast(ctx, 31, action,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        v.setTextViewText(R.id.widgetTotal, total + " ml");
        v.setTextViewText(R.id.widgetInfo, compact
            ? pct + "% da meta"
            : "de " + goal + " ml · " + pct + "% da meta" + (total >= goal ? " 🎉" : ""));
        v.setImageViewBitmap(R.id.widgetWave, drawWater(pct, phase));
        v.setTextViewText(R.id.widgetButton, compact ? "🥤 +" + cup : "🥤 Adicionar copo (" + cup + " ml)");
        Bundle opt = mgr.getAppWidgetOptions(widgetId);
        int w = opt.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, compact ? 110 : 180);
        int h = opt.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110);
        double baseW = compact ? 110 : 180;
        double scale = Math.sqrt((w / baseW) * (h / 110.0));
        scale = Math.max(0.75, Math.min(1.6, scale));
        float[] base = compact ? new float[]{13.2f, 26.3f, 12.2f, 14.3f}
                               : new float[]{14.7f, 33.6f, 13.7f, 15.9f};
        v.setTextViewTextSize(R.id.widgetTitle, TypedValue.COMPLEX_UNIT_SP, (float)(base[0] * scale));
        v.setTextViewTextSize(R.id.widgetInfo, TypedValue.COMPLEX_UNIT_SP, (float)(base[2] * scale));
        v.setTextViewTextSize(R.id.widgetButton, TypedValue.COMPLEX_UNIT_SP, (float)(base[3] * scale));
        mgr.updateAppWidget(widgetId, v);
    }
}
