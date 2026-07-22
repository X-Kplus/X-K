# Suppress R8 / Kotlin warnings
-dontwarn kotlin.Unit
-dontwarn kotlinx.coroutines.**
-dontwarn javax.annotation.**

# Keep Hilt generated classes
-keep class com.xk.passwordstrength.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# SQLCipher
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.** { *; }

# DataStore
-keep class androidx.datastore.** { *; }

# Navigation Compose
-keep class androidx.navigation.** { *; }

# Keep model / data classes for serialization
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Compose
-dontwarn androidx.compose.**
