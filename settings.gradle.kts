pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "hibernate-processor-ksp"

include("processor")
include("integration-tests:with-ksp")
include("integration-tests:with-kapt")
