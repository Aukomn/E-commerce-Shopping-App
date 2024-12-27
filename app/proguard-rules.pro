# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ======== Android General Start ==========
#表示不混淆任何包含native方法的类的类名以及native方法名
-keepclasseswithmembernames class * {
    native <methods>;
}

#保持枚举 enum 类不被混淆
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

#不混淆Parcelable
-keep class * implements android.os.Parcelable {
public static final android.os.Parcelable$Creator *;
}

# bean
-keep class cn.walmart.app.bean.** { *; }
-keep class cn.walmart.app.**.bean.** { *; }
-keep class cn.walmart.app.**.**.bean.** { *; }
-keep class cn.walmart.app.wemwidget.tabBar.**{*;}

-keep class !cn.walmart.app.**,** {*;}

#--- 不能被混淆的基类 ---
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Fragment
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class * extends android.view.View
-keep class org.xmlpull.v1.** { *; }

#保持Activity中参数类型为View的所有方法
-keepclassmembers class * extends android.app.Activity {
          public void *(android.view.View);
}

# ======== Android General End ==========

#-- 不混淆第三方库 这个可以去相关的第三方库官网找寻混淆代码 如果被混淆了会无法使用 ---
#glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# rxandroid 项目使用的2.x没有使用反射，不需要额外的配置
-dontwarn sun.misc.**
-dontwarn java.util.concurrent.Flow*

# ========== WebView Start ===========
-keepclassmembers class cn.walmart.app.wemwidget.MyWebView {
        public *;
}

# Keep JavascriptInterface annotations and the classes that use them
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep all public methods in classes that implement JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface public *;
}

# Keep the methods in classes that are accessed from JavaScript
-keepattributes JavascriptInterface
-keepattributes *Annotation*

# Keep classes that are referenced by JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <fields>;
    @android.webkit.JavascriptInterface <methods>;
}

# Keep constructors that are accessed from JavaScript (if any)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <init>(...);
}

# Keep WebView related classes
-keep public class android.webkit.WebView
-keep public class android.webkit.WebViewClient
-keep public class android.webkit.WebChromeClient
-keep public class android.webkit.WebResourceRequest
-keep public class android.webkit.WebResourceError

# Keep WebSettings
-keep public class android.webkit.WebSettings
-keep public class android.webkit.WebSettings$*

# Keep methods that are called from JavaScript
-keepclassmembers class * {
    @android.webkit.JavascriptInterface public void *(...)
    @android.webkit.JavascriptInterface public boolean *(...)
    @android.webkit.JavascriptInterface public String *(...)
    @android.webkit.JavascriptInterface public void *()
    @android.webkit.JavascriptInterface public boolean *()
    @android.webkit.JavascriptInterface public String *()
}

# Keep names of fields marked with @JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <fields>;
}

# Keep serializable classes if you're passing serializable objects between JS and Java
-keepclassmembers class * implements java.io.Serializable {
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep generic signatures and debugging info
-keepattributes Signature
-keepattributes SourceFile,LineNumberTable
-keepattributes InnerClasses

# Keep callback methods for WebViewClient
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String);
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public boolean *(android.webkit.WebView, java.lang.String);
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap, boolean);
}

# Keep callback methods for WebChromeClient
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public void *(android.webkit.WebView, java.lang.String);
}

# Keep methods that handle file choosing (if you use file upload in WebView)
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public boolean onShowFileChooser(android.webkit.WebView, android.webkit.ValueCallback, android.webkit.WebChromeClient$FileChooserParams);
}

# If you use SSL
-dontwarn android.webkit.ClientCertRequest
-dontwarn android.webkit.ServiceWorkerClient
-dontwarn android.webkit.ServiceWorkerWebSettings

# If you use WebRTC
-keep class org.webrtc.** { *; }

# If you use custom URL schemes
-keepclassmembers class * extends android.webkit.WebViewClient {
    public boolean shouldOverrideUrlLoading(android.webkit.WebView, java.lang.String);
    public boolean shouldOverrideUrlLoading(android.webkit.WebView, android.webkit.WebResourceRequest);
}
# ========== WebView End ===========

#对于带有回调函数的onXXEvent、**On*Listener的，不能被混淆
-keepclassmembers class * {
       void *(**On*Event);
       void *(**On*Listener);
}

# =========== EventBus Start =======
# EventBus 3.x
-keepattributes *Annotation*

# Keep EventBus classes
-keep class org.greenrobot.eventbus.** { *; }
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }

# Keep all classes that have @Subscribe methods
-keepclassmembers class * {
    @org.greenrobot.eventbus.Subscribe <methods>;
}

# Keep subscriber methods
-keepclassmembers class ** {
    public void onEvent*(***);
    public void onEvent*(***);
    void onEvent*(***);
}

# Keep all event classes that are used with EventBus
-keepclassmembers class * extends org.greenrobot.eventbus.util.ThrowableFailureEvent {
    <init>(java.lang.Throwable);
}

# Keep EventBus configuration
-keepclassmembers class org.greenrobot.eventbus.util.AsyncExecutor {
    org.greenrobot.eventbus.util.AsyncExecutor create*(...);
}

# Keep subscriber methods with specific thread modes
-keepclassmembers class * {
    @org.greenrobot.eventbus.Subscribe(threadMode = org.greenrobot.eventbus.ThreadMode.MAIN) <methods>;
    @org.greenrobot.eventbus.Subscribe(threadMode = org.greenrobot.eventbus.ThreadMode.MAIN_ORDERED) <methods>;
    @org.greenrobot.eventbus.Subscribe(threadMode = org.greenrobot.eventbus.ThreadMode.BACKGROUND) <methods>;
    @org.greenrobot.eventbus.Subscribe(threadMode = org.greenrobot.eventbus.ThreadMode.ASYNC) <methods>;
    @org.greenrobot.eventbus.Subscribe(threadMode = org.greenrobot.eventbus.ThreadMode.POSTING) <methods>;
}

# Keep event classes (replace with your package)
# -keep class your.package.events.** { *; }

# Keep sticky event handlers
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe(sticky = true) <methods>;
}

# Keep event classes that implement parcelable
-keepclassmembers class * implements android.os.Parcelable {
    static ** CREATOR;
}

# Keep serializable event classes
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep priority annotation
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe(priority = *) <methods>;
}

# Keep subscriber index
-keepclassmembers class ** implements org.greenrobot.eventbus.subscriber.SubscriberInfo {
    *;
}

# Keep generated subscriber index
-if class ** implements org.greenrobot.eventbus.subscriber.SubscriberInfo
-keep class <1>$SubscriberInfo
-if class ** implements org.greenrobot.eventbus.subscriber.SubscriberInfo
-keep class <1>$SubscriberMethod { *; }

# Keep any class that might be used as an event
-keepclassmembers class ** {
    public static *** getSubscriberInfo();
}

# If using AsyncExecutor
-keepclassmembers class * extends org.greenrobot.eventbus.util.ThrowableFailureEvent {
    <init>(java.lang.Throwable);
}

# If using EventBusBuilder
-keepclassmembers class org.greenrobot.eventbus.EventBusBuilder {
    *;
}

# Optional: Keep event classes in specific packages
# Uncomment and modify package name
# -keep class com.example.events.** { *; }
# -keepclassmembers class com.example.events.** { *; }
# =========== EventBus End =======

# ========== Gson Start ===========
# Gson specific rules
-keepattributes Signature
-keepattributes *Annotation*

# Keep Gson itself
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.** { *; }

# Keep Gson annotations
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes RuntimeVisibleTypeAnnotations

# Keep class members that are used by Gson
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep inherited Gson annotations
-keepclasseswithmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep classes that will be serialized/deserialized over Gson
-keep class * implements java.io.Serializable { *; }
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep generic signatures
-keepattributes Signature
-keepattributes EnclosingMethod

# Keep enum types
# already defined above
#-keepclassmembers enum * {
#    public static **[] values();
#    public static ** valueOf(java.lang.String);
#}

# Keep type adapters
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep any custom TypeAdapterFactory implementations
-keepclassmembers class * extends com.google.gson.TypeAdapter {
    public <init>(...);
}

# Keep methods that are used for type adaptation
-keepclassmembers class * {
    @com.google.gson.annotations.JsonAdapter <fields>;
    @com.google.gson.annotations.JsonAdapter <methods>;
}

# Keep fields with custom naming strategy
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep custom serializer/deserializer implementations
-keepclassmembers class * {
    <init>(...);
    @com.google.gson.annotations.Expose <fields>;
}

# Keep inner classes that are used by Gson
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Keep classes with @Since and @Until annotations
-keepclassmembers class * {
    @com.google.gson.annotations.Since <fields>;
    @com.google.gson.annotations.Until <fields>;
}

# Keep synthetic fields
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Keep field names for polymorphic types
-keepclassmembers class * extends com.google.gson.reflect.TypeToken {
    *;
}

# If you're using Kotlin
-keep class kotlin.reflect.jvm.internal.impl.** { *; }
-keep class kotlin.Metadata { *; }

# Optional: Keep your model classes (replace with your package)
# -keep class your.package.model.** { *; }
# -keepclassmembers class your.package.model.** { *; }

# Optional: Keep specific classes that are serialized/deserialized
# Example:
# -keep class com.example.models.** { *; }
# -keepclassmembers class com.example.models.** { *; }

# Prevent proguard from stripping interface information from TypeAdapter, TypeAdapterFactory,
# JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# If you use Gson for network responses with Retrofit
-keepclassmembers,allowobfuscation class * {
    @retrofit2.http.* <methods>;
}
# ========== Gson End ===========

# ========== Retrofit Start ===========
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keepattributes Exceptions

# Keep generic signatures
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes RuntimeVisibleTypeAnnotations

# Keep Retrofit interfaces
-keep,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Keep interface methods
-keepclassmembers interface * {
    @retrofit2.http.* <methods>;
}

# Keep inherited methods for Retrofit
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn com.squareup.okhttp.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keep class okio.** { *; }

# OkHttp Platform used Platform.get() to get the platform
-dontnote okhttp3.internal.Platform
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.ConscryptHostnameVerifier

# JSR 305 annotations
-dontwarn javax.annotation.**

# Okio
-dontwarn org.codehaus.mojo.animal_sniffer.*

# Retrofit Converters and Adapters
# Gson
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.** { *; }

# Moshi
-keep class com.squareup.moshi.** { *; }
-keep interface com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**
-keep class kotlin.reflect.jvm.internal.impl.** { *; }
-keep class kotlin.Metadata { *; }

# SimpleXML
-keep class org.simpleframework.xml.** { *; }
-keepclassmembers class * {
    @org.simpleframework.xml.* <fields>;
    @org.simpleframework.xml.* <methods>;
}

# Jackson
-keep class com.fasterxml.jackson.** { *; }
-dontwarn com.fasterxml.jackson.databind.**

# Retrofit call adapters
-keep class retrofit2.adapter.rxjava.** { *; }
-keep class retrofit2.adapter.rxjava2.** { *; }
-keep class retrofit2.adapter.rxjava3.** { *; }
-keep class retrofit2.adapter.guava.** { *; }
-keep class retrofit2.adapter.scala.** { *; }
-keep class retrofit2.adapter.java8.** { *; }
-keep class retrofit2.adapter.kotlin.coroutines.** { *; }

# If you're using Kotlin
-keep class kotlin.coroutines.** { *; }
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlin.coroutines.**
-dontwarn kotlinx.coroutines.**

# Keep data classes that are used as response models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep Retrofit service methods parameters
-keepclassmembernames class * {
    @retrofit2.http.* <methods>;
}

# Keep inherited services
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface * extends <1>

# Keep generic signatures and annotations for Retrofit response classes
-keepattributes Signature, InnerClasses, EnclosingMethod

# Keep top-level functions for Kotlin suspend functions
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowoptimization,allowshrinking,allowobfuscation class <3>

# Optional: Keep your API interfaces (replace with your package)
# -keep,allowobfuscation interface your.package.name.api.** { *; }

# Optional: Keep your model classes (replace with your package)
# -keep class your.package.name.models.** { *; }

# Handle Retrofit 2.9.0+ specific rules
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Keep Retrofit Meta-information
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# For using GSON @Expose annotation
-keepattributes *Annotation*

# Rules for Retrofit Scalar Converter
-keep class retrofit2.converter.scalars.** { *; }

# If you're using CallAdapter for LiveData
-keep class androidx.lifecycle.LiveData
-keep class androidx.lifecycle.** { *; }
# ========== Retrofit End ===========

# ========== 高德地图 Start ==========
#定位
-keep class com.amap.api.location.**{*;}
-keep class com.loc.**{*;}
-keep class com.amap.api.fence.**{*;}
-keep class com.autonavi.aps.amapapi.model.**{*;}

#搜索
-keep class com.amap.api.services.**{*;}

#2D地图
-keep class com.amap.api.maps2d.**{*;}
-keep class com.amap.api.mapcore2d.**{*;}

-keepclasseswithmembers class * {
    public <init>(android.content.Context);
}
# ========== 高德地图 End ==========

#shareSdk
-keep class cn.sharesdk.**{*;}
-keep class **.R$* {*;}
-keep class **.R{*;}
-keep class com.mob.**{*;}
-keep class m.framework.**{*;}
-dontwarn cn.sharesdk.**
-dontwarn com.mob.**
-dontwarn **.R$*

# 顶象无感验证
-keep class com.dx.mobile.captcha.**{*;}
-keep class org.json.**{*;}
-keep class com.dx.mobile.captcha.**{*;}
-keep class org.json.**{*;}
-dontwarn com.dx.mobile.**
-dontwarn *.com.dx.mobile.**
-dontwarn *.com.mobile.strenc.**
-keep class com.dx.mobile.risk.**{*;}
-keep class com.security.inner.**{*;}
-keep class *.com.dx.mobile.**{*;}
-keep class *.com.mobile.strenc.**{*;}

#支付宝
-keep class com.alipay.android.app.IAlixPay{*;}
-keep class com.alipay.android.app.IAlixPay$Stub{*;}
-keep class com.alipay.android.app.IRemoteServiceCallback{*;}
-keep class com.alipay.android.app.IRemoteServiceCallback$Stub{*;}
-keep class com.alipay.sdk.app.PayTask{ public *;}
-keep class com.alipay.sdk.app.AuthTask{ public *;}
-keep class com.alipay.sdk.app.H5PayCallback {
    <fields>;
    <methods>;
}
-keep class com.alipay.android.phone.mrpc.core.** { *; }
-keep class com.alipay.apmobilesecuritysdk.** { *; }
-keep class com.alipay.mobile.framework.service.annotation.** { *; }
-keep class com.alipay.mobilesecuritysdk.face.** { *; }
-keep class com.alipay.tscenter.biz.rpc.** { *; }
-keep class org.json.alipay.** { *; }
-keep class com.alipay.tscenter.** { *; }
-keep class com.ta.utdid2.** { *;}
-keep class com.ut.device.** { *;}

# Chinapay
-keep class com.chinapay.mobilepayment.**{*;}
-dontwarn com.unionpay.**
-keep class com.unionpay.** {*;}
-keep class org.simalliance.openmobileapi.** {*;}
-dontwarn org.apache.**
-keep class org.apache.**{*;}

# 个推
-dontwarn com.g.gysdk.**
-keep class com.g.gysdk.**{*;}

# 微信
-keep class com.tencent.mm.** {*;}

# bugly
-dontwarn com.tencent.bugly.**
-keep public class com.tencent.bugly.**{*;}

# Flutter
# Flutter engine
-keep class io.flutter.app.** { *; }
-keep class io.flutter.plugin.**  { *; }
-keep class io.flutter.util.**  { *; }
-keep class io.flutter.view.**  { *; }
-keep class io.flutter.**  { *; }
-keep class io.flutter.plugins.**  { *; }
-keep class io.flutter.embedding.** { *; }

# Flutter plugins
-keep class io.flutter.plugins.** { *; }
-dontwarn io.flutter.embedding.**
-dontwarn io.flutter.plugin.**

# Platform Views
-keep class io.flutter.plugin.platform.** { *; }
-keep class io.flutter.view.** { *; }

# Flutter method channels
-keep class io.flutter.plugin.common.** { *; }
-keepclassmembers class * {
    @io.flutter.plugin.common.MethodChannel.Method *;
}

# Flutter EventChannel
-keepclassmembers class * {
    @io.flutter.plugin.common.EventChannel.StreamHandler *;
}

# Flutter BasicMessageChannel
-keepclassmembers class * {
    @io.flutter.plugin.common.BasicMessageChannel.Reply *;
}

# Flutter engine hooks
-keep class io.flutter.embedding.engine.** { *; }
-keep class io.flutter.embedding.android.** { *; }
-keep class io.flutter.engine.** { *; }

# FlutterActivity and FlutterFragment
-keep class io.flutter.embedding.android.FlutterActivity { *; }
-keep class io.flutter.embedding.android.FlutterFragment { *; }
-keep class io.flutter.embedding.android.FlutterView { *; }

# Flutter lifecycle
-keep class androidx.lifecycle.** { *; }
-keep class io.flutter.embedding.engine.lifecycle.** { *; }

# Flutter plugins general rules
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Flutter platform channel message codecs
-keep class io.flutter.plugin.common.StandardMessageCodec { *; }
-keep class io.flutter.plugin.common.JSONMessageCodec { *; }
-keep class io.flutter.plugin.common.StringCodec { *; }
-keep class io.flutter.plugin.common.BinaryCodec { *; }

# Keep custom platform-specific implementation classes
-keep class **.pigeon.** { *; }
-keep class **.pigeons.** { *; }

# If you use Pigeon for type-safe platform channels
-keep class dev.flutter.pigeon.** { *; }
-keep class dev.flutter.pigeon.raw.** { *; }

# Keep classes that are accessed via platform channels
-keepclassmembers class * {
    @io.flutter.plugin.common.MethodCall *;
}

# For serialization/deserialization of objects passed through platform channels
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Flutter WebView plugin (if used)
-keep class io.flutter.plugins.webviewflutter.** { *; }

# Flutter local notifications plugin (if used)
-keep class com.dexterous.** { *; }

# If you're using Firebase with Flutter
-keep class com.google.firebase.** { *; }
-keep class io.flutter.plugins.firebase.** { *; }

# If you're using image_picker or camera plugin
-keep class io.flutter.plugins.imagepicker.** { *; }
-keep class io.flutter.plugins.camera.** { *; }

# If you're using path_provider
-keep class io.flutter.plugins.pathprovider.** { *; }

# If you're using shared_preferences
-keep class io.flutter.plugins.sharedpreferences.** { *; }

# For plugins that use Kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }

# Optional: Keep your custom platform-specific code (replace with your package)
# -keep class com.yourcompany.yourapp.** { *; }
# -keep class com.yourcompany.yourapp.pigeon.** { *; }

# If you use Flutter's GeneratedPluginRegistrant
-keep class io.flutter.plugins.GeneratedPluginRegistrant { *; }