plugins {
    alias(libs.plugins.convention.android.application)
}

android {
    namespace = "com.applications.toms.misdocsseguros"

    defaultConfig {
        applicationId = "com.applications.toms.misdocsseguros"
        versionCode = 1
        versionName = "0.1.0"
    }

    // HU-6: only English (default) and Spanish; library translations to other languages are
    // left out so the app never mixes languages (an unsupported language shows English).
    androidResources {
        localeFilters += setOf("en", "es")
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.ui)
    implementation(projects.core.security)
    implementation(libs.androidx.biometric)
    implementation(projects.feature.library.domain)
    implementation(projects.feature.library.data)
    implementation(projects.feature.library.presentation)

    // Kover: every module with code joins the global coverage report of :app.
    kover(projects.core.domain)
    kover(projects.core.data)
    kover(projects.core.ui)
    kover(projects.core.security)
    kover(projects.feature.library.domain)
    kover(projects.feature.library.data)
    kover(projects.feature.library.presentation)
}
