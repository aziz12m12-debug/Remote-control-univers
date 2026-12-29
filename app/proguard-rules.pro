# Add project specific ProGuard rules here.
# Keep Kotlin metadata and reflection classes used by AndroidX/Coroutines
-keepattributes SourceFile,LineNumberTable
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep remote controllers
-keep class com.example.tvremote.** { *; }
