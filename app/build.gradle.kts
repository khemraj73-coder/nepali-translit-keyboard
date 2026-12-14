plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace="io.github.khemraj73coder.translitkeyboard"
 compileSdk=36
 defaultConfig { applicationId="io.github.khemraj73coder.translitkeyboard"; minSdk=24; targetSdk=37; versionCode=1; versionName="0.1.0" }
 buildFeatures { compose=true }
}
dependencies {
 implementation(project(":translit-core")); implementation(project(":ime"))
 implementation("androidx.core:core-ktx:1.17.0"); implementation("androidx.activity:activity-compose:1.12.2")
 implementation(platform("androidx.compose:compose-bom:2025.12.01"))
 implementation("androidx.compose.ui:ui"); implementation("androidx.compose.material3:material3")
}
