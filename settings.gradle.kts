pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Atolye"

// Uygulama
include(":app")

// Ortak çekirdek katmanları
include(":core:design")
include(":core:contract")
include(":core:plugin-base")

// Eklentiler (hepsi tek APK içinde derlenir)
include(":plugins:speedmeter")
include(":plugins:keepawake")
include(":plugins:uykucu")
include(":plugins:ses-secici")
include(":plugins:izin-yoneticisi")
include(":plugins:auto-scroll")
