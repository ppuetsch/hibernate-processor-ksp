import org.jetbrains.kotlin.allopen.gradle.AllOpenExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.jpa) apply false
    alias(libs.plugins.kotlin.allopen) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.ksp) apply false
}

// Both integration test projects compile the very same Kotlin sources and run the very same
// tests; they differ only in how the metamodel is generated (KSP versus kapt).
val integrationTestProjects = listOf(":integration-tests:with-ksp", ":integration-tests:with-kapt")
val fixtures = rootDir.resolve("integration-tests/fixtures/src")

integrationTestProjects.forEach { path ->
    project(path) {
        apply(plugin = "org.jetbrains.kotlin.jvm")
        apply(plugin = "org.jetbrains.kotlin.plugin.jpa")
        apply(plugin = "org.jetbrains.kotlin.plugin.allopen")

        extensions.configure<AllOpenExtension> {
            annotation("jakarta.persistence.Entity")
            annotation("jakarta.persistence.MappedSuperclass")
            annotation("jakarta.persistence.Embeddable")
        }
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(25)
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
            sourceSets.getByName("main").kotlin.srcDir(fixtures.resolve("main/kotlin"))
            sourceSets.getByName("test").kotlin.srcDir(fixtures.resolve("test/kotlin"))
        }
        tasks.withType<JavaCompile>().configureEach {
            options.release.set(17)
        }
        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }
    }
}
