plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.visionpath.ai"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.visionpath.ai"
        minSdk = 26            // ARCore needs 24+; CameraX/TTS work well from 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        // 10.0.2.2 = your laptop when using the Android emulator.
        // On a real phone use your laptop's Wi-Fi IP, e.g. http://192.168.1.10:5000
        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:5000\"")
    }

    buildFeatures { buildConfig = true }
    androidResources { noCompress += "tflite" }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")

    // Camera
    val camerax = "1.3.4"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")

    // On-device AI (TensorFlow Lite / LiteRT) and OCR
    implementation("org.tensorflow:tensorflow-lite-task-vision:0.4.4")
    implementation("com.google.mlkit:text-recognition:16.0.0")

    // Location, AR, coroutines
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.google.ar:core:1.43.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")
}
