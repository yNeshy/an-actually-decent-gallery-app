# Add project specific ProGuard rules here.
# Keep Media3 / ExoPlayer
-keep class androidx.media3.** { *; }
-keep class com.google.android.exoplayer2.** { *; }
# Keep Coil
-dontwarn coil.**
