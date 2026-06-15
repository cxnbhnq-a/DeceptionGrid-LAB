# Add project specific ProGuard rules here.

# Keep Firestore data model classes so reflection-based (de)serialization keeps working.
-keepclassmembers class com.example.taskmate.model.** {
    *;
}
