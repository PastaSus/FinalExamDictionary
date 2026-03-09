plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.finalexamdictionary"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.finalexamdictionary"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Room schema export
        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf(
                    "room.schemaLocation" to "$projectDir/schemas"
                )
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Core Android dependencies
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // UI Components
    implementation(libs.cardview)
    implementation(libs.recyclerview)
    
    // Architecture Components - Lifecycle
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    
    // Room Database
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.room.paging)
    
    // Paging3 for lazy loading
    implementation(libs.paging.runtime)
    
    // JSON parsing
    implementation(libs.gson)
    
    // WorkManager for Word of the Day
    implementation(libs.work.runtime)
    
    // Shimmer for loading effects
    implementation(libs.shimmer)
    
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}