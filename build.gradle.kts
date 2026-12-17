plugins {
    id("java")
    kotlin("jvm")
    `java-gradle-plugin`
}

dependencies {
    implementation(project(":phoenix-core"))
}

gradlePlugin {
    plugins {
        create("phoenix") {
            id = "me.felek.phoenix"
            implementationClass = "me.felek.phoenix.gradle.PhoenixPlugin"
        }
    }
}

kotlin {
    jvmToolchain(25)
}
