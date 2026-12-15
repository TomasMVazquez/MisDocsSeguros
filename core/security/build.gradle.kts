plugins {
    alias(libs.plugins.convention.android.library)
}

android {
    namespace = "com.applications.toms.misdocsseguros.core.security"
}

// D1 (docs/architecture.md): :core:security depends only on :core:domain.
// Crypto uses the platform (Android Keystore + javax.crypto, ADR-0003): no extra libraries.
dependencies {
    api(projects.core.domain)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
