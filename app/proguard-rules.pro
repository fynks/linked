# The app uses explicit JSON mapping rather than reflection-based serialization.
# Keep the activity and model constructors used by Android and Compose.
-keep class com.fynks.linked.MainActivity { *; }
-keep class com.fynks.linked.core.SavedLink { *; }
-keepclassmembers class com.fynks.linked.core.SavedLink { *; }
