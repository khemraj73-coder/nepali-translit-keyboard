plugins { id("com.android.library") }
android {
    namespace = "io.github.khemraj73coder.translitkeyboard.ime"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isReturnDefaultValues = true }
}
dependencies {
    implementation(project(":translit-core"))
    implementation("androidx.core:core-ktx:1.17.0")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:2.2.10")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.11.4")
}
tasks.withType<org.gradle.api.tasks.testing.Test> { useJUnitPlatform() }
