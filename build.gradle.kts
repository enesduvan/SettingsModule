plugins {
    id("com.android.library") version "9.5.3"
    id("com.google.devtools.ksp") version "2.3.5"
    id("androidx.room3") version "3.0.3"
    id("maven-publish")
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.enesduvan.settingsmodule"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.keep")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.room3:room3-runtime:3.0.3")
    ksp("androidx.room3:room3-compiler:3.0.3")

    testImplementation("junit:junit:4.13.2")
}

afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.github.enesduvan"
                artifactId = "SettingsModule"
                version = "1.0.0"
            }
        }
    }
}
