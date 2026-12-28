# R8 Full-Mode Keep Rules for MortiseID

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.mortiseid.**$$serializer { *; }
-keepclassmembers class com.northfield.mortiseid.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.mortiseid.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class com.northfield.mortiseid.data.local.** {
    <init>(...);
}

# ViewModels
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keepattributes Signature
