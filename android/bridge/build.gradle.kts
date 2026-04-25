plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.vastausf.bridge"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 33

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
}

dependencies {
    implementation(libs.jna) {
        artifact {
            type = "aar"
        }
    }
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

val rustDirectory = "../../rust"

tasks.register<Exec>("buildRustAndroid") {
    workingDir = file(rustDirectory)

    commandLine(
        "cargo", "ndk",
        "-t", "arm64-v8a",
        "-t", "x86_64",
        "-o", "${projectDir}/src/main/jniLibs",
        "build",
        "--release",
    )
}

tasks.register<Exec>("generateUniFFI") {
    workingDir = file(rustDirectory)

    commandLine(
        "cargo", "run",
        "--bin", "bridge",
        "generate",
        "--library", "./target/build/aarch64-linux-android/release/libbridge.so",
        "--language", "kotlin",
        "--out-dir", "${projectDir}/src/main/java",
    )

    dependsOn("buildRustAndroid")
}

tasks.named("preBuild") {
    dependsOn("generateUniFFI")
}
