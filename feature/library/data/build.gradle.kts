plugins {
    alias(libs.plugins.convention.android.feature.data)
    alias(libs.plugins.convention.android.room)
}

android {
    namespace = "com.applications.toms.misdocsseguros.feature.library.data"
}

dependencies {
    implementation(projects.feature.library.domain)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.sqlcipher.android) // HU-27: SupportOpenHelperFactory of the encrypted LibraryDatabase
    implementation(libs.androidx.sqlite) // HU-27: SupportSQLiteOpenHelper.Factory, supertype of SupportOpenHelperFactory
    implementation(libs.androidx.core.ktx) // HU-23: FileProvider of the camera capture
}
