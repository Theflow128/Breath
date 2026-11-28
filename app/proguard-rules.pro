# Room database rules
-keep class androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Keep Room entities and DAO
-keep class com.example.data.BreathPreset { *; }
-keep interface com.example.data.PresetDao { *; }
-keep class com.example.data.AppDatabase { *; }

# Compose runtime state preservation
-keepclassmembers class * extends androidx.compose.runtime.State { *; }
