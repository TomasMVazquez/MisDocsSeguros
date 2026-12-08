plugins {
    alias(libs.plugins.convention.android.feature.presentation)
}

android {
    namespace = "com.applications.toms.misdocsseguros.feature.library.presentation"
}

// HU-2: only the empty library screen. :feature:library:domain and :data arrive with INI-3
// (docs/architecture.md, D1), together with the ViewModel and its UseCases.
