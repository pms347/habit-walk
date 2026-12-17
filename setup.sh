#!/bin/bash
# Run once inside this folder. Needs Node.js 18+ and Android Studio.
set -e
npm init -y >/dev/null
npm i @capacitor/core @capacitor/cli @capacitor/android
mkdir -p www && cp habit-walkfit.html www/index.html
npm i leaflet
mkdir -p www/leaflet && cp node_modules/leaflet/dist/leaflet.js node_modules/leaflet/dist/leaflet.css www/leaflet/
npx cap init "Habit Walk" com.pms.habitwalk --web-dir=www
npx cap add android
A=android/app/src/main; J=$A/java/com/pms/habitwalk
rm -f $J/MainActivity.java
cp native/*.java $J/
mkdir -p $A/res/xml $A/res/layout $A/res/drawable
cp native/widget_info.xml $A/res/xml/; cp native/widget.xml $A/res/layout/; cp native/widget_bg.xml $A/res/drawable/
python3 - <<'PY'
p='android/app/src/main/AndroidManifest.xml'; s=open(p).read()
perms=''.join('<uses-permission android:name="android.permission.%s"/>'%x for x in ['ACTIVITY_RECOGNITION','FOREGROUND_SERVICE','FOREGROUND_SERVICE_HEALTH','POST_NOTIFICATIONS','RECEIVE_BOOT_COMPLETED','ACCESS_FINE_LOCATION','ACCESS_COARSE_LOCATION'])
comp='<service android:name=".StepService" android:foregroundServiceType="health" android:exported="false"/><receiver android:name=".WidgetProvider" android:exported="true"><intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE"/></intent-filter><meta-data android:name="android.appwidget.provider" android:resource="@xml/widget_info"/></receiver><receiver android:name=".Reminder" android:exported="true"><intent-filter><action android:name="android.intent.action.BOOT_COMPLETED"/><action android:name="android.intent.action.MY_PACKAGE_REPLACED"/></intent-filter></receiver>'
open(p,'w').write(s.replace('</application>',comp+'</application>').replace('</manifest>',perms+'</manifest>'))
PY
npx cap sync android
echo "Done. Run: npx cap open android  (then press Run in Android Studio)"
