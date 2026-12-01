import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
    alias(libs.plugins.android.application)
}

val natives by configurations.creating

android {
    namespace = "com.example.mobiletechnologysolution"
    compileSdk = 37

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.example.mobiletechnologysolution"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        val buildTimeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        buildConfigField("String", "BUILD_TIME", "\"$buildTimeStr\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += setOf("armeabi-v7a", "arm64-v8a", "x86_64")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

val gdxVersion = "1.13.1"

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // libGDX Game Engine
    implementation(libs.gdx.core)
    implementation(libs.gdx.backend.android)

    // gdx-gltf GLTF / GLB 3D Model Loader for libGDX 1.13.1
    implementation("com.github.mgsx-dev.gdx-gltf:gltf:2.1.0")

    // Native libraries configurations
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-armeabi-v7a")
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-arm64-v8a")
    natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-x86_64")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}

val copyNativesArm64 = tasks.register<Copy>("copyNativesArm64") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    val fileArm64 = natives.files.find { it.name.contains("arm64-v8a") }
    if (fileArm64 != null) {
        from(zipTree(fileArm64)) {
            include("*.so")
        }
        into(file("src/main/jniLibs/arm64-v8a"))
    }
}

val copyNativesArm32 = tasks.register<Copy>("copyNativesArm32") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    val fileArm32 = natives.files.find { it.name.contains("armeabi-v7a") }
    if (fileArm32 != null) {
        from(zipTree(fileArm32)) {
            include("*.so")
        }
        into(file("src/main/jniLibs/armeabi-v7a"))
    }
}

val copyNativesX86_64 = tasks.register<Copy>("copyNativesX86_64") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    val fileX86 = natives.files.find { it.name.contains("x86_64") }
    if (fileX86 != null) {
        from(zipTree(fileX86)) {
            include("*.so")
        }
        into(file("src/main/jniLibs/x86_64"))
    }
}

tasks.named("preBuild") {
    dependsOn(copyNativesArm64, copyNativesArm32, copyNativesX86_64)
}
