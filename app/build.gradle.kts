plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    //id("kotlin-kapt")
    id ("com.google.devtools.ksp")
    id("dagger.hilt.android.plugin")
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "uz.kmax.englishtest"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "uz.kmax.englishtest"
        minSdk = 24
        targetSdk = 36
        versionCode = 7
        versionName = "1.4.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures{
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.database)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.firebase.database.ktx)
    implementation(libs.firebase.storage.ktx)
    implementation(libs.baselibrary)
    implementation(libs.play.services.ads)
    implementation(libs.review.ktx)
    implementation(libs.konfetti.xml)
    implementation(libs.konfetti)
    implementation (libs.lottie)
    implementation(libs.app.update)
    implementation(libs.app.update.ktx)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0")
    implementation("androidx.fragment:fragment-ktx:1.8.2")
    // coroutine
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.pdf.viewer)
    // dagger
    implementation("com.google.dagger:hilt-android:2.59.2")
    ksp(libs.hilt.compiler)
    implementation(libs.mobileads) // X.x.x o'rniga eng yangi versiyani qo'ying
    implementation(libs.facebook) // Meta Ads SDK
    implementation(libs.unity.ads) // Unity Ads
    implementation(libs.unity)
    //// kotlin version is 2.0.21

    // Facebook shimmer effect
    implementation(libs.shimmer)
}