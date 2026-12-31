buildscript {
    val firebaseCredentialsPath = System.getenv("FIREBASE_SERVICE_CREDENTIALS")
    val hasFirebaseCredentials = !firebaseCredentialsPath.isNullOrBlank() && file(firebaseCredentialsPath).exists()

    repositories {
        google()
        mavenCentral()
    }

    dependencies {
        classpath("com.android.tools.build:gradle:9.5.3")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
        classpath("com.google.gms:google-services:4.6.0")

        if (hasFirebaseCredentials) {
            classpath("com.google.firebase:firebase-appdistribution-gradle:5.3.1")
        }
    }
}
