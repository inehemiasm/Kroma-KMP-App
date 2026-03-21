import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    kotlin("native.cocoapods")
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    cocoapods {
        version = "1.0.0"
        summary = "Kroma shared module"
        homepage = "https://github.com"
        authors = "Kroma Team"
        license = "MIT"
        podfile = project.file("../Podfile")
    }

    sourceSets {
        commonMain {
            kotlin.srcDir("../commonMain/kotlin")
            dependencies {
                implementation(libs.compose.multiplatform.material3)
                implementation(libs.compose.multiplatform.icons.core)
                implementation(libs.compose.multiplatform.icons.extended)
                implementation(libs.jetbrains.lifecycle.viewmodel.compose)
                implementation(libs.jetbrains.lifecycle.runtime.compose)
                implementation(libs.kotlinx.coroutines.core)
                
                implementation(libs.coil3.compose)
                implementation(libs.coil3.network.ktor)
                implementation(libs.lottie.compose)

                implementation(libs.ktor.client.core)
            }
        }
        androidMain {
            kotlin.srcDir("../androidMain/kotlin")
            dependencies {
                implementation(libs.androidx.activity)
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.compose.ui)
                implementation(libs.androidx.compose.ui.graphics)
                implementation(libs.androidx.compose.ui.tooling.preview)
                implementation(libs.androidx.lifecycle.runtime.ktx)
                implementation(libs.kotlinx.coroutines.android)
                
                implementation(libs.ktor.client.okhttp)
            }
        }
        iosMain {
            kotlin.srcDir("../iosMain/kotlin")
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }
    }
}

android {
    namespace = "com.neo.kroma.shared"
    compileSdk = 36
    defaultConfig {
        minSdk = 28
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
