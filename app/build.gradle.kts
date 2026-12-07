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
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.ui)
    implementation(projects.core.security)
}
