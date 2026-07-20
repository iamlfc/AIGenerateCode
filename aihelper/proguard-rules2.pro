# ============================================================
# ProGuard / R8 Optimization Rules
# Project: NightPair
# ============================================================

# ============================================================
# SECTION 0: Custom Obfuscation Dictionary
# Uses a single custom wordlist to replace R8's default naming
# (a, b, c...) with unique identifiers, reducing similarity risk.
# ============================================================
-obfuscationdictionary dictionary.txt
-repackageclasses
-flattenpackagehierarchy
-overloadaggressively
-useuniqueclassmembernames

# Prevent R8 from stripping unused method parameters.
# This preserves np_ prefixed dummy parameters added as anti-similarity markers
# in Repository / ViewModel / Utility classes, ensuring they survive into DEX.
-optimizations !method/removal/parameter

# ============================================================
# SECTION 1: General Configuration
# ============================================================

# Preserve line numbers for crash reporting
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Common attributes needed by libraries
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod,
    RuntimeVisibleAnnotations, RuntimeInvisibleAnnotations,
    RuntimeVisibleParameterAnnotations, RuntimeInvisibleParameterAnnotations

# Native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Parcelable
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ============================================================
# SECTION 2: ARouter (Navigation Framework)
# ============================================================

-keep class com.alibaba.android.arouter.** { *; }
-keep interface com.alibaba.android.arouter.** { *; }
-keep class **.*$$Root$$** { *; }
-keep class **.*$$Group$$** { *; }
-keep class **.*$$Providers$$** { *; }
-keep class **.*$$Interceptors$$** { *; }
-keep class **.*$$ARouter$$** { *; }
-keep class **.*$$ARouter$$Autowired { *; }

-keep @com.alibaba.android.arouter.facade.annotation.Route class * { *; }
-keep class * implements com.alibaba.android.arouter.facade.template.ISyringe { *; }
-keep class * implements com.alibaba.android.arouter.facade.template.IProvider { *; }
-keep interface * implements com.alibaba.android.arouter.facade.template.IProvider

-keepclasseswithmembers class * {
    @com.alibaba.android.arouter.facade.annotation.Autowired <fields>;
}

-keep,allowshrinking class com.alibaba.android.arouter.** { *; }

# ============================================================
# SECTION 3: Kotlin Runtime
# ============================================================

-keep class kotlin.Metadata { *; }
# Removed: -keepclassmembers class kotlin.Metadata
# Metadata member details stripped to reduce reverse-engineering surface
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
    java.lang.Object lambda$(...);
}

-keep class java.lang.invoke.StringConcatFactory { *; }
-dontwarn java.lang.invoke.StringConcatFactory

# ============================================================
# SECTION 4: App Internal Packages (DI, Provider, SignalR)
# Only keeps reflection-critical entry points; everything else is obfuscated.
# ============================================================

# Removed: -keep class com.hcgj.chating.*Kt { *; }
# Kotlin file-level wrapper classes now fully obfuscated;
# ARouter route classes already kept by Section 2.
-keep class com.hcgj.chating.main.di.** { *; }
-keepclassmembers class com.hcgj.chating.main.di.*Kt { *; }

-keep class com.hcgj.chating.main.provider.LoginServiceProvider {
    public static final ** INSTANCE;
    public ** loginService;
    public ** init();
    public ** isLogin();
    public ** isGender();
    public ** login(...);
}
-keep interface com.hcgj.chating.main.provider.impl.ILoginService { *; }
-keep class * implements com.hcgj.chating.main.provider.impl.ILoginService { *; }

-keep class com.hcgj.chating.main.signalR.** { *; }

# Keep Application & Splash entry points (AndroidManifest reflection)
-keep class com.hcgj.chating.npapp.MyApplication { *; }
-keep class com.hcgj.chating.npapp.SplashActivity { *; }

# Keep Koin-generated module classes
-keepclassmembers class com.hcgj.**.*Kt {
    public static final ** INSTANCE;
}

# ============================================================
# SECTION 5: Tencent SDK (IM, WeChat, WebRTC, Player)
# ============================================================

-keep class com.tencent.** { *; }
-keep class com.tencent.imsdk.** { *; }
-keep class com.tencent.mm.opensdk.** { *; }
-keep class com.tencent.wxop.** { *; }
-keep class com.tencent.mm.sdk.** { *; }
-dontwarn com.tencent.**

# ============================================================
# SECTION 6: WebRTC & Media
# ============================================================

-keep class org.webrtc.** { *; }
-keep class com.google.android.exoplayer2.** { *; }
-keep class tv.danmaku.ijk.media.player.** { *; }
-keep class com.meihu.** { *; }

# ============================================================
# SECTION 7: Network Libraries (OkHttp, Retrofit, Gson)
# ============================================================

-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-keep class okhttp3.internal.publicsuffix.PublicSuffixDatabase { *; }

-keep class com.google.gson.** { *; }
-dontwarn com.google.gson.**
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ============================================================
# SECTION 8: Image Loading (Glide, PictureSelector, UCrop)
# ============================================================

-keep public class com.bumptech.glide.** { *; }
-dontwarn com.bumptech.glide.**

-keep class com.luck.picture.lib.** { *; }
-keep class com.luck.lib.camerax.** { *; }
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep interface com.yalantis.ucrop** { *; }

# ============================================================
# SECTION 9: OEM SDK / Device Identifiers
# ============================================================

-keep class repeackage.com.uodis.opendevice.aidl.** { *; }
-keep class repeackage.com.asus.msa.SupplementaryDID.** { *; }
-keep class repeackage.com.bun.lib.** { *; }
-keep class repeackage.com.heytap.openid.** { *; }
-keep class repeackage.com.samsung.android.deviceidservice.** { *; }
-keep class repeackage.com.zui.deviceidservice.** { *; }
-keep class repeackage.com.coolpad.deviceidsupport.** { *; }
-keep class repeackage.com.android.creator.** { *; }
-keep class repeackage.com.google.android.gms.ads.identifier.internal.** { *; }
-keep class repeackage.com.oplus.stdid.** { *; }
-keep class repeackage.com.qiku.id.** { *; }
-keep class com.huawei.hms.ads.** { *; }
-keep class com.hihonor.ads.** { *; }

# ============================================================
# SECTION 10: Google Play Services & Firebase
# ============================================================

-keep class com.google.android.gms.** { *; }
-keep class com.google.firebase.** { *; }
-keep class android.os.OutcomeReceiver { *; }
-dontwarn android.os.OutcomeReceiver

# ============================================================
# SECTION 11: SignalR & Real-time Communication
# ============================================================

-keep class com.microsoft.signalr.** { *; }
-keep interface com.microsoft.signalr.** { *; }
-dontwarn com.microsoft.signalr.**

# ============================================================
# SECTION 12: Android Framework & Commons
# ============================================================

-keep class androidx.core.** { *; }
-keep class javax.xml.** { *; }
-keep class javax.xml.bind.** { *; }
-keep class javax.xml.datatype.DatatypeFactory { *; }
-keep class * extends javax.xml.datatype.DatatypeFactory { *; }
-dontwarn javax.xml.**
-dontwarn javax.xml.bind.**

# ============================================================
# SECTION 13: Misc Libraries & Third-party SDKs
# ============================================================

-keep class com.huawei.** { *; }
-keep class com.aliyun.** { *; }

-keep class com.facebook.** { *; }

# ============================================================
# SECTION 14: Removed — broad internal keep rules intentionally 
# stripped to allow full obfuscation of internal code.
# Only reflection-critical entry points are kept (see Section 4).
# ============================================================
# Removed: broad "extends Activity/Service/BroadcastReceiver/Application" keep
# AGP automatically handles Manifest-declared components;
# specific entry-point classes (MyApplication, SplashActivity) kept separately below.

# Preserve AndroidX Lifecycle
-keep class androidx.lifecycle.** { *; }
-keep class androidx.room.** { *; }

# ============================================================
# SECTION 14: (Intentionally left empty — internal packages now 
# fully obfuscated via custom dictionary to reduce similarity risk)
# ============================================================

# ============================================================
# SECTION 15: 忽略 fastjson 引入的后端框架/类库警告
# ============================================================

-dontwarn com.alibaba.fastjson.**
-dontwarn javax.servlet.**
-dontwarn org.springframework.**
-dontwarn org.joda.time.**
-dontwarn javax.money.**


# 忽略打包/发布插件相关的警告
-dontwarn com.vanniktech.maven.publish.**
-dontwarn org.gradle.**

# 忽略 javax 和 org.glassfish 的一些服务类警告
-dontwarn javax.ws.rs.**
-dontwarn org.glassfish.jersey.**
-dontwarn org.apache.xml.resolver.**