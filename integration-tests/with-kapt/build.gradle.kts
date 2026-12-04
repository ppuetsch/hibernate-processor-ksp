plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.kapt)
}


dependencies {
    kapt(libs.hibernate.processor)
    implementation(libs.hibernate.core)
    implementation(libs.jakarta.data.api)
    testImplementation(libs.h2)
    testImplementation(platform(libs.junit.bom))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
