# AdMob
-keep class com.google.android.gms.ads.** { *; }
# Firebase
-keep class com.google.firebase.** { *; }
# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
