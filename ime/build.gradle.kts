plugins { id("com.android.library"); id("org.jetbrains.kotlin.android") }
android { namespace="io.github.khemraj73coder.translitkeyboard.ime"; compileSdk=37; defaultConfig { minSdk=24 } }
dependencies { implementation(project(":translit-core")); implementation("androidx.core:core-ktx:1.17.0") }
