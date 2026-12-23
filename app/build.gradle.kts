import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.serialization)
}

// İmza bilgisi depoya girmez: keystore.properties (git dışı) varsa release imzalanır.
val keystoreFile = rootProject.file("keystore.properties")
val keystore = Properties().apply { if (keystoreFile.exists()) keystoreFile.inputStream().use(::load) }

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
        versionCode = 100
        versionName = "1.0.0"
    }

    buildFeatures { buildConfig = true }

    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
        // Donanım ölçüm aracı: ayrı paket adı, dağıtılan uygulamada bu ekran yoktur.
        create("olcum") {
            initWith(getByName("release"))
            applicationIdSuffix = ".olcum"
            signingConfig = signingConfigs.getByName("debug")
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
