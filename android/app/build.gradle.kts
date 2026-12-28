plugins { id("com.android.application") }

// The permanent key only ever arrives from GitHub Secrets, as a temporary file the workflow writes.
val keyFile = System.getenv("PASSPORT_KEYSTORE_FILE")?.takeIf { it.isNotBlank() }

android {
    namespace = "com.lokivelli.passport"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.lokivelli.passport" // permanent: changing it makes a different app with none of the records
        minSdk = 26
        targetSdk = 36
        versionCode = (System.getenv("PASSPORT_VERSION") ?: "1").toInt() // only goes up, so an update installs over the old one
        versionName = "1.0.$versionCode"
    }

    if (keyFile != null) signingConfigs.create("permanent") {
        storeFile = file(keyFile)
        storePassword = System.getenv("PASSPORT_KEYSTORE_PASSWORD")
        keyAlias = "passport"
        keyPassword = System.getenv("PASSPORT_KEYSTORE_PASSWORD")
    }

    buildTypes {
        // The real app. Without the permanent key it stays unsigned and cannot be installed.
        release {
            isMinifyEnabled = false
            signingConfig = if (keyFile != null) signingConfigs.getByName("permanent") else null
        }
        // Same code and settings as the real app, under its own name, so nobody's records end up under a throwaway key.
        create("tryout") {
            initWith(getByName("release"))
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
            matchingFallbacks += "release"
            signingConfig = signingConfigs.getByName(if (keyFile != null) "permanent" else "debug")
        }
        // Only for the emulator test, which needs to look inside the page. Never offered as a download.
        debug { applicationIdSuffix = ".debug" }
    }

    // The app is app/ from the top of the repo, packed as it is. There is no second copy to drift.
    sourceSets["main"].assets.setSrcDirs(listOf(rootProject.file("../app")))
    androidResources { ignoreAssetsPattern = "!.git:!.DS_Store:!*~" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    dependenciesInfo { includeInApk = false; includeInBundle = false }
    lint { abortOnError = true; textReport = true; checkReleaseBuilds = false }
}

dependencies { implementation("androidx.webkit:webkit:1.14.0") }
