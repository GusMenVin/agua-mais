package com.aguamais.app;
import android.content.SharedPreferences;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
@CapacitorPlugin(name = "WaterWidget")
public class WaterWidgetPlugin extends Plugin {
    @PluginMethod public void setState(PluginCall call) {
        int total = call.getInt("totalMl", 0);
        int goal = call.getInt("goalMl", 2000);
        int cup = call.getInt("cupMl", 250);
        WaterState.prefs(getContext()).edit()
            .putString("dateKey", WaterState.todayKey())
            .putInt("totalMl", total).putInt("goalMl", goal).putInt("cupMl", cup)
            .apply();
        WaterState.updateWidgets(getContext());
        call.resolve(new JSObject());
    }
    @PluginMethod public void getState(PluginCall call) {
        SharedPreferences sp = WaterState.prefs(getContext());
        JSObject ret = new JSObject();
        ret.put("pendingQueue", sp.getString("pendingQueue", ""));
        call.resolve(ret);
    }
    @PluginMethod public void clearPending(PluginCall call) {
        WaterState.prefs(getContext()).edit().remove("pendingQueue").apply();
        call.resolve(new JSObject());
    }
}
