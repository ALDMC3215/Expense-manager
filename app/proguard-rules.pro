# Keep Room entities, DAOs, and database classes
-keep class com.hesabketab.app.data.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep BroadcastReceiver and NotificationListenerService
-keep class com.hesabketab.app.sms.SmsBroadcastReceiver { *; }
-keep class com.hesabketab.app.sms.BankNotificationListenerService { *; }
-keep class com.hesabketab.app.sms.ParsedBankSms { *; }
