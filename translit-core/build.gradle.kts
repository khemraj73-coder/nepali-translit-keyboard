plugins { kotlin("jvm") }
kotlin { jvmToolchain(17) }
dependencies {
 implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
 testImplementation(kotlin("test-junit5"))
 testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.11.4")
}
tasks.test { useJUnitPlatform() }
