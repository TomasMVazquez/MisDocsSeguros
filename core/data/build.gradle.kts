plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.applications.toms.misdocsseguros.core.data"
}

dependencies {
    api(projects.core.domain)
    implementation(projects.core.security) // D1: data --> security (SQLCipher key, file cipher)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
