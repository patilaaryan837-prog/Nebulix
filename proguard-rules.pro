# Kotlinx serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keep,includedescriptorclasses class com.nebulix.app.**$$serializer { *; }
-keepclassmembers class com.nebulix.app.** { *** Companion; }
-keepclasseswithmembers class com.nebulix.app.** { kotlinx.serialization.KSerializer serializer(...); }
