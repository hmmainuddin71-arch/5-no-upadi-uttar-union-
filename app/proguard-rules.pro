# Add project specific ProGuard rules here.
# Keep data models and @Keep classes for Firebase Firestore deserialization
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*

-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.model.** { *; }
-keepclassmembers class com.example.data.model.** { *; }

# Firebase Firestore & Auth
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
}

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Coroutines
-dontwarn kotlinx.coroutines.**
