plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeMultiplatform)
}

val couiVersion = "2.3.0"

android {
    namespace = "com.eclipse.toolkit"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.eclipse.toolkit"
        minSdk = 26
        targetSdk = 37
        versionCode = 21
        versionName = "1.3.8"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    val keystoreFile = rootProject.file("keystore/eclipse.jks")
    signingConfigs {
        create("release") {
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = "123456"
                keyAlias = "op13"
                keyPassword = "123456"
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (keystoreFile.exists()) signingConfigs.getByName("release") else null
        }
        debug {
            if (keystoreFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.ui)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.android)

    // COUI (ColorOS 17 style components) — built from source & published to mavenLocal
    implementation("io.github.suqi8.coui.kmp:coui-ui-android:$couiVersion")
    implementation("io.github.suqi8.coui.kmp:coui-core-android:$couiVersion")
    implementation("io.github.suqi8.coui.kmp:coui-squircle-android:$couiVersion")
    implementation("io.github.suqi8.coui.kmp:coui-shader-android:$couiVersion")
    implementation("io.github.suqi8.coui.kmp:coui-blur-android:$couiVersion")
    implementation("io.github.suqi8.coui.kmp:coui-preference-android:$couiVersion")

    // Shizuku official api + provider + aidl (13.x splits AIDL into its own module)
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("dev.rikka.shizuku:aidl:13.1.5")
}

// COUI 的 module 元数据引用 KMP 根坐标（未发布），统一替换成本地已发布的 android 变体
configurations.all {
    resolutionStrategy.dependencySubstitution {
        listOf("coui-core", "coui-squircle", "coui-shader", "coui-ui", "coui-blur", "coui-preference").forEach { name ->
            substitute(module("io.github.suqi8.coui.kmp:$name"))
                .using(module("io.github.suqi8.coui.kmp:$name-android:$couiVersion"))
        }
    }
}
