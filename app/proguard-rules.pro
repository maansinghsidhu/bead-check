# BeadCheck R8 Full Mode Proguard Rules

# Keep Room entities, DAOs, and generated constructors (R8 full mode)
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class * extends androidx.room.RoomDatabase_Impl {
    <init>();
}
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * {
    <init>(...);
}
-keepclassmembers class * {
    @androidx.room.TypeConverter <methods>;
}

# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.beadcheck.**$$serializer { *; }
-keepclassmembers class com.northfield.beadcheck.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.beadcheck.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Keep Firebase AI & Firestore serialization / reflection
-keepattributes Signature
-keepclassmembers class com.northfield.beadcheck.data.** { *; }

# Keep Glance widgets
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }

-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
