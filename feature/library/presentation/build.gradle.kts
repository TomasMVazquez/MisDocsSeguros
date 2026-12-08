plugins {
    alias(libs.plugins.convention.android.feature.presentation)
}

android {
    namespace = "com.applications.toms.misdocsseguros.feature.library.presentation"
}

dependencies {
    implementation(projects.feature.library.domain)
    implementation(libs.androidx.activity.compose) // photo picker launcher (HU-10)
    implementation(libs.coil.compose)
}
