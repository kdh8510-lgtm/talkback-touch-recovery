plugins { id("com.android.application") }
android {
    namespace = "kr.donghyun.touchrecovery"
    compileSdk = 37
    defaultConfig {
        applicationId = "kr.donghyun.touchrecovery"
        minSdk = 30
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"
    }
    buildFeatures { aidl = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    val releaseKeystore = System.getenv("TOUCH_RECOVERY_KEYSTORE")
    signingConfigs {
        if (!releaseKeystore.isNullOrBlank()) {
            create("publicRelease") {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("TOUCH_RECOVERY_STORE_PASSWORD")
                keyAlias = System.getenv("TOUCH_RECOVERY_KEY_ALIAS") ?: "touch-recovery"
                keyPassword = System.getenv("TOUCH_RECOVERY_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (!releaseKeystore.isNullOrBlank()) signingConfig = signingConfigs.getByName("publicRelease")
        }
    }
}
dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    testImplementation("junit:junit:4.13.2")
}
