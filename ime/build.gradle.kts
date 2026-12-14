plugins { id("com.android.library") }
android { namespace="io.github.khemraj73coder.translitkeyboard.ime"; compileSdk=36; defaultConfig { minSdk=24 } }
dependencies { implementation(project(":translit-core")); implementation("androidx.core:core-ktx:1.17.0") }
