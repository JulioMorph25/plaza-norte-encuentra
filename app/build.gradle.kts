plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "pe.edu.upc.plazanorte"
    compileSdk { version = release(37) }
    defaultConfig {
        // Keep automated UI tests separate from the student's installed app and data.
        applicationId = if (providers.gradleProperty("isolatedUiTest").orNull == "true")
            "pe.edu.upc.plazanorte.verification" else "pe.edu.upc.plazanorte"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"${providers.gradleProperty("API_BASE_URL").getOrElse("https://example.invalid/")}\"")
        for (key in listOf("FCM_APP_ID", "FCM_API_KEY", "FCM_PROJECT_ID", "FCM_SENDER_ID")) {
            buildConfigField("String", key, "\"${providers.gradleProperty(key).getOrElse("")}\"")
        }
    }
    flavorDimensions += "environment"
    productFlavors {
        create("local") { dimension = "environment"; applicationIdSuffix = ".local"; buildConfigField("boolean", "LOCAL_MODE", "true") }
        create("cloud") { dimension = "environment"; buildConfigField("boolean", "LOCAL_MODE", "false") }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    testOptions { unitTests.isReturnDefaultValues = true }
}
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    "cloudImplementation"("com.google.firebase:firebase-messaging:26.0.2")
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
