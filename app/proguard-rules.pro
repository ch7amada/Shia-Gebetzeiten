# Keep kotlinx.serialization generated serializers for Navigation Compose routes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class de.gebetszeiten.hamburg.navigation.**$$serializer { *; }
-keepclassmembers class de.gebetszeiten.hamburg.navigation.** {
    *** Companion;
}
-keepclasseswithmembers class de.gebetszeiten.hamburg.navigation.** {
    kotlinx.serialization.KSerializer serializer(...);
}
