plugins {
    alias(libs.plugins.android.application)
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
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        // 1. aşama ölçüm derlemesi: hata ayıklanamaz (gerçek performans), geçici anahtarla imzalı.
        create("olcum") {
            initWith(getByName("release"))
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
}

dependencies {
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.rtsp)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
