# Coil discovers some loaders reflectively; its consumer rules cover common cases.
# These warnings are for optional network integrations, not required app code.
-dontwarn okhttp3.**
-dontwarn okio.**

# Smaller, tidier release artifacts.
-renamesourcefileattribute SourceFile
