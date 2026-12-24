package com.aguamais.app;
import android.appwidget.AppWidgetManager;
import android.content.Context;
public class WaterWidgetSmall extends WaterWidget {
    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        WaterState.updateWidgets(ctx);
    }
}
