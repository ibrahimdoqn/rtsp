plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "tr.nobet.tv"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "tr.nobet.tv"
        minSdk = 26
        // 36: hedef kutu Android 10 olduğundan targetSdk oradaki davranışı değiştirmez.
        // 37'yi hedeflemek yeni cihazlarda yerel ağ için ek çalışma zamanı izni gerektirir;
        // ekranı başında kimse olmadan açılan bir uygulamada bu istenmiyor.
        targetSdk = 36
        versionCode = 228
        versionName = "1.13.1"
        // Kutu armeabi-v7a; x86_64 eklemek libVLC yüzünden APK'yı iki katından fazla büyütür.
        ndk { abiFilters += "armeabi-v7a" }
    }

    buildFeatures { buildConfig = true }

    // İstek üzerine herkese açık AOSP test anahtarı: ayrı bir anahtar saklamak gerekmez.
    signingConfigs {
        create("aosp") {
            storeFile = rootProject.file("imza/aosp-testkey.p12")
            storePassword = "android"
            keyAlias = "testkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("aosp")
        }
        // Donanım ölçüm aracı: ayrı paket adı, dağıtılan uygulamada bu ekran yoktur.
        create("olcum") {
            initWith(getByName("release"))
            applicationIdSuffix = ".olcum"
            signingConfig = signingConfigs.getByName("aosp")
            matchingFallbacks += "release"
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        // Aktarıcı ayrı süreç olarak çalıştırıldığı için APK'dan diske çıkarılmalı.
        jniLibs.useLegacyPackaging = true
        resources.excludes += setOf("META-INF/{AL2.0,LGPL2.1}", "META-INF/INDEX.LIST", "META-INF/io.netty.versions.properties")
    }

    lint {
        // targetSdk seçimi yukarıda gerekçeli; ekran yönü TV için sabit.
        disable += setOf("OldTargetApi", "DiscouragedApi")
    }
}

dependencies {
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.rtsp)
    implementation(libs.libvlc)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cio)
    implementation(libs.serialization.json)
    implementation(libs.coroutines.android)
    implementation(libs.datastore)
    implementation(libs.zxing)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.media3.inspector)
}
