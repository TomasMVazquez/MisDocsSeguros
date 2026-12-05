plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.applications.toms.misdocsseguros.core.data"
}

dependencies {
    api(projects.core.domain)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
