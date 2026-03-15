@file:Suppress("UnstableApiUsage")

import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val verCode = 102
val verName = "1.0.0"


kotlin.jvmToolchain(21)

android {
    namespace = "top.yukonga.ambient"
    compileSdk = 36
    defaultConfig {
        applicationId = namespace
        minSdk = 26
        targetSdk = 36
        versionCode = verCode
        versionName = verName
    }
    val properties = Properties()
    runCatching { properties.load(project.rootProject.file("local.properties").inputStream()) }
    val keystorePath = properties.getProperty("KEYSTORE_PATH") ?: System.getenv("KEYSTORE_PATH")
    val keystorePwd = properties.getProperty("KEYSTORE_PASS") ?: System.getenv("KEYSTORE_PASS")
    val alias = properties.getProperty("KEY_ALIAS") ?: System.getenv("KEY_ALIAS")
    val pwd = properties.getProperty("KEY_PASSWORD") ?: System.getenv("KEY_PASSWORD")
    if (keystorePath != null) {
        signingConfigs {
            register("github") {
                storeFile = file(keystorePath)
                storePassword = keystorePwd
                keyAlias = alias
                keyPassword = pwd
            }
        }
    } else {
        signingConfigs {
            register("release")
        }
    }
    buildFeatures {
        buildConfig = true
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            vcsInfo.include = false
            proguardFiles("proguard-rules.pro")
            signingConfig = signingConfigs.getByName(if (keystorePath != null) "github" else "release")
        }
        debug {
            if (keystorePath != null) signingConfig = signingConfigs.getByName("github")
        }
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) {
        it.packaging.resources.excludes.add("**")
    }
    onVariants(selector().withBuildType("github")) {
        it.packaging.resources.excludes.add("**")
    }
}

base {
    archivesName.set(
        "Ambient-v${verName}(${verCode})",
    )
}

dependencies {
    compileOnly(libs.xposed)
    implementation(libs.ezXHelper.core)
    implementation(libs.ezXHelper.xposed.api)
    implementation(libs.ezXHelper.android.utils)

}