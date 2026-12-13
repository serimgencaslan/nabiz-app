plugins { id("com.android.application") }

// İmza bilgileri GitHub Secrets'tan (ortam değişkenleri) gelir; yoksa release imzasız kalır.
val ksFile = System.getenv("NABIZ_KEYSTORE_PATH")

// AdMob kimlikleri gradle.properties'ten gelir. Test derlemesi (debug) HER ZAMAN Google'ın test reklamlarını kullanır.
val testAppId = "ca-app-pub-3940256099942544~3347511713"
val testInterstitial = "ca-app-pub-3940256099942544/1033173712"
val admobAppId = (project.findProperty("ADMOB_APP_ID") as String?) ?: testAppId
val admobInterstitial = (project.findProperty("ADMOB_INTERSTITIAL_ID") as String?) ?: testInterstitial

android {
    namespace = "com.semtechnology.nabiz"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.semtechnology.nabiz"
        minSdk = 24
        targetSdk = 36
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = "1.1"
        manifestPlaceholders["admobAppId"] = admobAppId
        resValue("string", "admob_interstitial_id", admobInterstitial)
    }
    signingConfigs {
        if (ksFile != null) {
            create("upload") {
                storeFile = file(ksFile)
                storePassword = System.getenv("NABIZ_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("NABIZ_KEY_ALIAS")
                keyPassword = System.getenv("NABIZ_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = testAppId
            resValue("string", "admob_interstitial_id", testInterstitial)
        }
        release {
            isMinifyEnabled = false
            if (ksFile != null) signingConfig = signingConfigs.getByName("upload")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

dependencies {
    implementation("com.google.android.gms:play-services-ads:24.8.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")
    implementation("androidx.annotation:annotation:1.9.1")
}
