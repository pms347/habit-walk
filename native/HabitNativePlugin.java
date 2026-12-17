package com.pms.habitwalk;
import android.Manifest;
import com.getcapacitor.*;
import com.getcapacitor.annotation.*;
@CapacitorPlugin(name = "HabitNative", permissions = {
  @Permission(strings = {Manifest.permission.ACTIVITY_RECOGNITION}, alias = "act"),
  @Permission(strings = {Manifest.permission.POST_NOTIFICATIONS}, alias = "notif")})
public class HabitNativePlugin extends Plugin {
  @PluginMethod public void start(PluginCall c) {
    if (getPermissionState("act") != PermissionState.GRANTED) { requestPermissionForAlias("act", c, "permDone"); return; }
    StepService.begin(getContext()); c.resolve();
  }
  @PermissionCallback public void permDone(PluginCall c) {
    if (getPermissionState("act") == PermissionState.GRANTED) { StepService.begin(getContext()); c.resolve(); }
    else c.reject("Permission denied");
  }
  @PluginMethod public void getSteps(PluginCall c) { JSObject o = new JSObject(); o.put("steps", StepStore.today(getContext())); c.resolve(o); }
  @PluginMethod public void updateWidget(PluginCall c) {
    getContext().getSharedPreferences("w", 0).edit().putInt("steps", c.getInt("steps", 0)).putInt("goal", c.getInt("goal", 10000))
      .putString("text", c.getString("text", "")).putString("wday", StepStore.day()).apply();
    WidgetProvider.refresh(getContext()); c.resolve();
  }
  @PluginMethod public void setReminders(PluginCall c) {
    getContext().getSharedPreferences("rem", 0).edit().putBoolean("act", c.getBoolean("act", true)).putBoolean("meal", c.getBoolean("meal", true))
      .putBoolean("focus", c.getBoolean("focus", true)).apply();
    if (getPermissionState("notif") != PermissionState.GRANTED) { requestPermissionForAlias("notif", c, "remDone"); return; }
    Reminder.armAll(getContext()); c.resolve();
  }
  @PermissionCallback public void remDone(PluginCall c) { Reminder.armAll(getContext()); c.resolve(); }
  @PluginMethod public void markActivity(PluginCall c) {
    getContext().getSharedPreferences("rem", 0).edit().putString("actday", StepStore.day()).apply(); c.resolve();
  }
}
