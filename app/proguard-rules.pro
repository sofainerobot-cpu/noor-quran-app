# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# --- Noor Quran perf: R8 keep rules ---
# Moshi is used reflectively (KotlinJsonAdapterFactory, no @JsonClass codegen),
# so DTO class/field names must survive obfuscation or JSON parsing breaks.
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-keep class kotlin.Metadata { *; }
-keep class com.example.data.remote.** { *; }
-keep class com.example.prayer.AlAdhan* { *; }
-keep interface com.example.prayer.PrayerApiService { *; }
# Enum helpers used via entries/valueOf in UI state
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
# OkHttp optional TLS providers (not present on Android)
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
