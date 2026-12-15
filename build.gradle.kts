plugins {
    kotlin("jvm") version "1.9.22"
    compose("1.5.1")
    id("com.android.application") version "8.1.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}

task clean(type: Delete) {
    delete rootProject.buildDir
}
