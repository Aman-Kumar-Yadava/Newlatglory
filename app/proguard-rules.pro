# Keep generic signatures and inner-class metadata required by Compose, Coroutines, and Firebase
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Chaquopy Python-Kotlin callback bridges
-keep class com.chaquo.python.** { *; }
-dontwarn com.chaquo.python.**
-keep class com.example.python.PythonRuntimeManager$BridgeCallback {
    public *;
}
-keep class com.example.python.PythonRuntimeManager$PackageProgressCallback {
    public *;
}

# Keep entrypoints, ViewModels, and Service
-keep class com.example.MainActivity {
    public <init>();
    protected void onCreate(android.os.Bundle);
    protected void onResume();
}
-keepnames class androidx.activity.ComponentActivity
-keepnames class androidx.compose.ui.platform.ComposeView
-keep class com.example.service.PythonRunnerService { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Keep JNI NativeShieldBridge, Firestore @Keep POJO data models, and CredentialManager
-keep class com.example.security.NativeShieldBridge { *; }
-keep @androidx.annotation.Keep class com.example.firebase.* { *; }
-keepclassmembers @androidx.annotation.Keep class com.example.firebase.* { *; }
-keep class com.google.android.play.core.integrity.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
