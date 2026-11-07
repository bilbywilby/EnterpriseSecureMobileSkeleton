plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

kotlin { jvmToolchain(17) }

android {
    namespace = "com.example.skeleton.core.data"
    compileSdk = 35
    defaultConfig { minSdk = 29 }
}
dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
}
