plugins { kotlin("jvm") }
kotlin { jvmToolchain(17) }
dependencies {
 implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
 testImplementation(kotlin("test"))
}
tasks.test { useJUnitPlatform() }
