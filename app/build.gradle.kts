plugins { id("com.android.application") }

// İmza bilgileri GitHub Secrets'tan (ortam değişkenleri) gelir; yoksa release imzasız kalır.
val ksFile = System.getenv("NABIZ_KEYSTORE_PATH")

android {
    namespace = "com.semtechnology.nabiz"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.semtechnology.nabiz"
        minSdk = 24
        targetSdk = 36
        versionCode = (System.getenv("VERSION_CODE") ?: "1").toInt()
        versionName = "1.0"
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
        release {
            isMinifyEnabled = false
            if (ksFile != null) signingConfig = signingConfigs.getByName("upload")
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
