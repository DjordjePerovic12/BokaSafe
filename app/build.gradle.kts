import java.io.FileInputStream
import java.util.Properties

plugins {
    `version-catalog`
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.hilt.android.plugin)
    id("kotlin-parcelize")
    id("com.google.gms.google-services")
    id ("com.google.firebase.crashlytics")
}
// Secrets live outside git: app/keystore.properties and local.properties are gitignored.
// CI can supply the same values as environment variables instead.
val keystorePropertiesFile = rootProject.file("app/keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) load(FileInputStream(keystorePropertiesFile))
}
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(FileInputStream(file))
}
fun secret(name: String, props: Properties = localProperties): String? =
    props.getProperty(name) ?: System.getenv(name) ?: project.findProperty(name) as String?
val hasSigningConfig = secret("StorePath", keystoreProperties) != null

android {
    namespace = "llc.bokadev.bokasafe"
    compileSdk = 35


    signingConfigs {
        if (hasSigningConfig) {
            create("bokadev") {
                keyAlias = secret("KeyAlias", keystoreProperties)
                keyPassword = secret("KeyPassword", keystoreProperties)
                storeFile = file(secret("StorePath", keystoreProperties)!!)
                storePassword = secret("StorePassword", keystoreProperties)
            }
        }
    }

    defaultConfig {
        applicationId = "llc.bokadev.bokasafe"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["mapsApiKey"] = secret("MAPS_API_KEY") ?: ""
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasSigningConfig) signingConfig = signingConfigs.getByName("bokadev")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    flavorDimensions += "version"
    productFlavors {
        create("apiDev") {
            dimension = "version"
            buildConfigField("String", "BASE_URL", "\"https://bokadev.me\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/gradle/incremental.annotation.processors"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.gms.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.coil.kt.compose)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.messaging)
    implementation(libs.play.services.auth)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)
    implementation(libs.moshi)
    ksp(libs.moshi.kotlin)
    implementation(libs.lottie)
    implementation(libs.core.splash.screen)
    implementation(libs.timber)


    implementation(libs.bundles.coroutines)
    implementation(libs.bundles.compose)
    implementation(libs.bundles.hilt)
    implementation(libs.bundles.retrofit)
    implementation(libs.bundles.okHttp)
    implementation(libs.bundles.lifecycle)

    //Google Maps
    implementation(libs.play.services.maps.v1810)

    //Compose Maps
    implementation(libs.maps.compose)
    implementation(libs.maps.widgets)

    // Google Locations
    implementation (libs.gms.play.services.location)

    implementation(libs.accompanist.permissions)

    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.room.ktx)

}