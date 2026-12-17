package com.pms.habitwalk;
import android.annotation.SuppressLint;
import android.app.*;
import android.content.*;
import java.util.Calendar;
@SuppressLint("NewApi")
public class Reminder extends BroadcastReceiver {
  static final String ACT = "com.pms.habitwalk.REMIND";
  // {hour, minute, type}  type: 0 greeting, 1 activity nudge, 2 meal, 3 stay on track
  static final int[][] SL = {{6,30,0},{8,0,2},{10,0,1},{11,0,3},{13,0,2},{16,30,2},{17,30,1},{19,30,1},{20,0,2},{22,0,3}};
  static final String[][] T = {
    {"Good morning \u2600\uFE0F","A fresh day! Start your activity and win the morning.","Rise and shine! Even a 10-minute walk counts.","Today is a new chance. Lace up and start your activity."},
    {"Breakfast time \uD83C\uDF73","Eat healthy: fruits, eggs, idli or oats. Skip sugary and fried food.","Fuel your day well with protein and fibre, not junk.","Drink water first, then have a healthy breakfast."},
    {"Start your activity \uD83D\uDC5F","You haven't started yet today. A short walk is enough to begin!","Your habits are waiting. Tap to start an activity.","10 minutes now beats zero. Start walking!"},
    {"Stay on track \uD83D\uDCAA","Every urge passes in minutes. Drink water, stretch or step outside.","Protect your focus and your goals. You are stronger than the urge.","Keep your mind clean and busy. Start a habit or take a walk."},
    {"Lunch time \uD83E\uDD57","Choose home-cooked, balanced food. Avoid oily and fast food.","Fill half your plate with vegetables.","Eat slowly and stop when you are 80% full."},
    {"Evening snack \uD83C\uDF4E","Pick fruit, nuts or sundal instead of chips and sweets.","Choose a healthy snack and drink water.","Skip the junk. Your future self will thank you."},
    {"Start your activity \uD83D\uDC5F","Still time today! Even a 15-minute walk counts.","Your body will thank you. Tap to start an activity.","Don't skip today. Start now and keep your streak."},
    {"Last call for today \uD83C\uDF19","One short walk before the day ends. You can do it!","Close the day strong. Start an activity now.","Don't let today pass without moving. Start now."},
    {"Dinner time \uD83C\uDF72","Keep dinner light and early. Avoid fried and sugary food.","Vegetables and protein tonight, less rice and sweets.","Light dinner means better sleep and more energy tomorrow."},
    {"Wind down \uD83C\uDF19","Phone away, lights low. Late nights are when urges are strongest, so rest early.","Stay strong tonight. Put the phone down and sleep; tomorrow you will be proud.","One more clean day is a win. Good night!"}};

  @Override public void onReceive(Context c, Intent in) {
    if (!ACT.equals(in.getAction())) { armAll(c); return; } // boot or app update
    int i = in.getIntExtra("i", 0);
    arm(c, i); show(c, i);
  }
  static void armAll(Context c) { for (int i = 0; i < SL.length; i++) arm(c, i); }
  static void arm(Context c, int i) {
    Calendar t = Calendar.getInstance();
    t.set(Calendar.HOUR_OF_DAY, SL[i][0]); t.set(Calendar.MINUTE, SL[i][1]); t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0);
    if (t.getTimeInMillis() <= System.currentTimeMillis() + 1000) t.add(Calendar.DAY_OF_YEAR, 1);
    Intent in = new Intent(c, Reminder.class).setAction(ACT).putExtra("i", i);
    PendingIntent pi = PendingIntent.getBroadcast(c, 500 + i, in, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
  }
  static void show(Context c, int i) {
    SharedPreferences p = c.getSharedPreferences("rem", 0); int type = SL[i][2];
    boolean on = type == 2 ? p.getBoolean("meal", true) : type == 3 ? p.getBoolean("focus", true) : p.getBoolean("act", true);
    if (!on) return;
    if (type == 1) { // skip nudge if an activity was started today or the step goal is already met
      int g = c.getSharedPreferences("w", 0).getInt("goal", 10000);
      if (StepStore.day().equals(p.getString("actday", "")) || StepStore.today(c) >= g) return;
    }
    String[] t = T[i]; String body = t[1 + Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % 3];
    NotificationManager nm = c.getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("remind", "Reminders", NotificationManager.IMPORTANCE_DEFAULT));
    Intent li = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
    Notification n = new Notification.Builder(c, "remind").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(t[0]).setContentText(body)
      .setStyle(new Notification.BigTextStyle().bigText(body)).setAutoCancel(true)
      .setContentIntent(PendingIntent.getActivity(c, 0, li, PendingIntent.FLAG_IMMUTABLE)).build();
    nm.notify(100 + i, n);
  }
}
