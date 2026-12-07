plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.atolye.host"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.atolye.host"
        minSdk = 26
        targetSdk = 34
        versionCode = 5
        versionName = "0.1.5"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Tüm sürümler (yerel ve GitHub Actions) aynı anahtarla imzalanır.
    // Böylece yeni APK, eski sürümün üzerine sorunsuz kurulabilir.
    signingConfigs {
        create("atolye") {
            storeFile = rootProject.file("keystore/atolye-release.jks")
            storePassword = "atolye2026"
            keyAlias = "atolye"
            keyPassword = "atolye2026"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("atolye")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            signingConfig = signingConfigs.getByName("atolye")
            isDebuggable = true
            applicationIdSuffix = ".debug"
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = listOf(
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material.ExperimentalMaterialApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.animation.ExperimentalAnimationApi"
        )
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE,NOTICE}/*"
        }
    }
}

// Debug APK'yı repo kökünde tek isimle tut: atolye-debug.apk
tasks.matching { it.name == "assembleDebug" }.configureEach {
    doLast {
        val apk = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk").get().asFile
        if (apk.exists()) {
            apk.copyTo(rootProject.file("atolye-debug.apk"), overwrite = true)
        }
    }
}

dependencies {
    implementation(project(":core:design"))
    implementation(project(":core:contract"))
    implementation(project(":core:plugin-base"))

    // Eklentiler ayrı APK değil, Atölye'nin içinde derlenen modüllerdir.
    implementation(project(":plugins:speedmeter"))
    implementation(project(":plugins:keepawake"))
    implementation(project(":plugins:uykucu"))
    implementation(project(":plugins:ses-secici"))
    implementation(project(":plugins:izin-yoneticisi"))
    implementation(project(":plugins:auto-scroll"))

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.activity:activity-compose:1.9.0")

    implementation(enforcedPlatform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.animation:animation-core")
    implementation("androidx.compose.animation:animation-android")
    implementation("androidx.compose.animation:animation-core-android")
    implementation("androidx.compose.foundation:foundation-layout")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

