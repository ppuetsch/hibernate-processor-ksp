plugins {
    `java-library`
    `maven-publish`
}

group = "io.github.ppuetsch.hibernate-processor-ksp"
version = "0.1.0-SNAPSHOT"

java {
    withSourcesJar()
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 17
    options.encoding = "UTF-8"
}

dependencies {
    implementation(libs.hibernate.processor)
    compileOnly(libs.ksp.api)
    compileOnly(libs.kotlin.stdlib)

    testImplementation(platform(libs.junit.bom))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(libs.ksp.api)
    testImplementation(libs.hibernate.core)
    testImplementation(libs.jakarta.data.api)
    testImplementation(libs.ksp.aa.embeddable)
    testImplementation(libs.ksp.common.deps)
    testImplementation(libs.kotlin.stdlib)
    testImplementation(libs.kotlinx.coroutines)
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("processor") {
            artifactId = "hibernate-processor-ksp"
            from(components["java"])
        }
    }
}
