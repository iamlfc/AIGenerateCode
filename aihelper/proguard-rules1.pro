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

# Please add these rules to your existing keep rules in order to suppress warnings.
# This is generated automatically by the Android Gradle plugin.
-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn javax.lang.model.element.Element

# 追加到 `app/proguard-rules.pro`
-keep class com.hcgj.chating.main.di.** { *; }
-keepclassmembers class com.hcgj.chating.main.di.** { *; }

# 明确保留 Kotlin object 单例、INSTANCE 和属性
-keep class com.hcgj.chating.main.di.KoinModules { *; }
-keepclassmembers class com.hcgj.chating.main.di.KoinModules {
    public static final com.hcgj.chating.main.di.KoinModules INSTANCE;
    public java.util.List appModule;
    public org.koin.core.module.Module moduleMain;
}

-keepclassmembers class com.hcgj.chating.main.di.*Kt { *; }

# Kotlin 元信息与合成方法
-keep class kotlin.Metadata { *; }
-keep class kotlin.** { *; }
-keepclassmembers class * {
    java.lang.Object lambda$(...);
}
-keep class java.lang.invoke.StringConcatFactory { *; }
-dontwarn java.lang.invoke.StringConcatFactory

###########################################腾讯云###################################
# 追加到 `app/proguard-rules.pro`（或 mod_main/consumer-rules.pro）
# 1) 保留腾讯云 IM UIKit 类（含大量反射/回调接口，必须全部保留）
-keep class com.hcgj.chating.tencent.** { *; }
-keepclassmembers class com.hcgj.chating.tencent.** { *; }

# 2) 明确保留 KoinModules（已在之前配置，重复也无妨）
-keep class com.hcgj.chating.main.di.KoinModules { *; }
-keepclassmembers class com.hcgj.chating.main.di.KoinModules {
    public static final com.hcgj.chating.main.di.KoinModules INSTANCE;
    public java.util.List appModule;
    public org.koin.core.module.Module moduleMain;
}

# 3) 保留腾讯云 IM SDK 相关类（包括反射/回调接口）
-keep class com.tencent.** { *; }
-keep interface com.tencent.** { *; }
-dontwarn com.tencent.**

# 4) Kotlin 元信息与顶层生成的 *Kt 类
-keep class kotlin.Metadata { *; }
-keep class kotlin.** { *; }
-keepclassmembers class com.hcgj.chating.main.di.*Kt { *; }
-keepclassmembers class com.hcgj.chating.tencent.**.*Kt { *; }

# 5) 保留 lambda/合成方法（防止反射查找失败）
-keepclassmembers class * {
    java.lang.Object lambda$(...);
}
-keep class java.lang.invoke.StringConcatFactory { *; }
-dontwarn java.lang.invoke.StringConcatFactory

# 6) 如果使用 Koin ViewModel 注入或反射，保留相关类
-keep class org.koin.** { *; }
-keep interface org.koin.** { *; }
-dontwarn org.koin.**

# 7) Narrowed main module keep: only ARouter routes and Gson models
# (Removed the broad -keep class com.hcgj.chating.main.** to allow obfuscation)
-keep @com.alibaba.android.arouter.facade.annotation.Route class * { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

-keep class android.os.OutcomeReceiver { *; }
-dontwarn android.os.OutcomeReceiver
-dontwarn android.adservices.**