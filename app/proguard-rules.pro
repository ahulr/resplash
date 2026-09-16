# Add project specific ProGuard rules here.
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# If you keep the line number information, uncomment this to hide the original source file name.
#-renamesourcefileattribute SourceFile

# Glide 4
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# Retrofit
# Platform calls Class.forName on types which do not exist on Android to determine platform.
-dontnote retrofit2.Platform
# Platform used when running on Java 8 VMs. Will not be used at runtime.
-dontwarn retrofit2.Platform$Java8
# Retain generic type information for use by reflection by converters and adapters.
-keepattributes Signature
# Retain declared checked exceptions for use by a Proxy instance.
-keepattributes Exceptions
# Retain annotations so R8 can wire them through the Retrofit chain
-keepattributes *Annotation*

# kotlinx.serialization (compile-time generated serializers — no reflection rules needed).
# Keep the model classes that are also passed between activities as Serializable extras.
-keep class com.codemybrainsout.imageviewer.model.** { *; }

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

# Kotlin coroutines
-dontwarn kotlinx.coroutines.**

# Dagger 2 (mostly handled by its own consumer rules)
-keep class dagger.** { *; }

# MaterialSearchBar (JitPack)
-keep class com.mancj.materialsearchbar.** { *; }

# Calligraphy
-keep class uk.co.chrisjenx.calligraphy.** { *; }