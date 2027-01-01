plugins {
 id("com.android.library")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
}
android {
 namespace = "com.morotv82.universalglass.designsystem"
 compileSdk = 36
 defaultConfig { minSdk = 26 }
 buildFeatures { compose = true }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
}
kotlin { jvmToolchain(17) }
dependencies {
 val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
 implementation(composeBom)
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.foundation:foundation")
}
