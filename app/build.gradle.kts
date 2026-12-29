plugins { id("com.android.application"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace = "org.ibsoft.venusevents"
 compileSdk { version = release(37) { minorApiLevel = 2 } }
 defaultConfig { applicationId = "org.ibsoft.venusevents"; minSdk = 26; targetSdk = 37; versionCode = 1; versionName = "1.0.0" }
 buildTypes { getByName("release") { isDebuggable = false } }
 buildFeatures { compose = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 lint { abortOnError = true }
}
dependencies {
 implementation("androidx.core:core-splashscreen:1.2.0")
 implementation(platform("androidx.compose:compose-bom:2026.12.00"))
 implementation("androidx.activity:activity-compose:1.13.0")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.foundation:foundation")
 implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
 testImplementation("junit:junit:4.13.2")
}
