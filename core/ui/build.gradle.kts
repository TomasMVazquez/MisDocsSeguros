plugins {
    alias(libs.plugins.convention.android.compose)
}

android {
    namespace = "com.applications.toms.misdocsseguros.core.ui"
}

dependencies {
    api(projects.core.domain)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
