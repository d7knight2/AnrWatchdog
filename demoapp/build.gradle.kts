import org.gradle.kotlin.dsl.withGroovyBuilder

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
}

val firebaseCredentialsPath = providers.environmentVariable("FIREBASE_SERVICE_CREDENTIALS").orNull
val hasFirebaseCredentials = !firebaseCredentialsPath.isNullOrBlank() && file(firebaseCredentialsPath).exists()

if (hasFirebaseCredentials) {
    apply(plugin = "com.google.firebase.appdistribution")
}

android {
    namespace = "com.example.demoapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.demoapp"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/INDEX.LIST",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/licenses/**",
                "win32-*/**",
                "linux-*/**",
                "darwin-*/**",
                "**/*.dll",
                "**/*.dylib",
            )
            pickFirsts += setOf("META-INF/*.kotlin_module")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

if (hasFirebaseCredentials) {
    extensions.findByName("appDistribution")?.withGroovyBuilder {
        setProperty("releaseNotesFile", file("release-notes.txt").path)
        setProperty("groups", "testers")
        setProperty("serviceCredentialsFile", firebaseCredentialsPath)
    }
}

dependencies {
    implementation(project(":anrwatchdog"))
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.fragment.ktx)
    debugImplementation(libs.leakcanary.android)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.kotlin.test)
}
