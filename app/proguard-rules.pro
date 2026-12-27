# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep DTOs
-keep,includedescriptorclasses class com.adonis.activityweatherforecast.data.remote.dto.**$$serializer { *; }
-keepclassmembers class com.adonis.activityweatherforecast.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.adonis.activityweatherforecast.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
