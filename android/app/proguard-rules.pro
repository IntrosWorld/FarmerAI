# Keep SoLoader classes
-keep class com.facebook.soloader.** { *; }
-dontwarn com.facebook.soloader.**

# Keep Facebook JNI classes (required by PyTorch)
-keep class com.facebook.jni.** { *; }
-dontwarn com.facebook.jni.**

# Keep PyTorch classes
-keep class org.pytorch.** { *; }
-dontwarn org.pytorch.**

# Keep Gson generic signatures
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Keep annotation classes
-dontwarn javax.annotation.**
-dontwarn javax.annotation.concurrent.**
