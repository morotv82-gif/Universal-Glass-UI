plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.plugin.compose")
}
android {
 namespace = "com.morotv82.universalglass"
 compileSdk = 37
 defaultConfig {
  applicationId = "com.morotv82.universalglass"
  minSdk = 26
  targetSdk = 36
  versionCode = 1
  versionName = "0.1.0-alpha01"
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
 }
 buildTypes { release { isMinifyEnabled = false } }
 buildFeatures { compose = true }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
}
kotlin { jvmToolchain(17) }
dependencies {
 implementation(project(":core:designsystem"))
 implementation(project(":core:compat"))
 val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
 implementation(composeBom)
 implementation("androidx.activity:activity-compose:1.13.0")
 implementation("androidx.core:core-ktx:1.17.0")
 implementation("com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.foundation:foundation")
 implementation("androidx.compose.material3:material3")
 debugImplementation("androidx.compose.ui:ui-tooling")
 testImplementation("junit:junit:4.13.2")
}
