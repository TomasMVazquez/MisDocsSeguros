plugins {
    alias(libs.plugins.convention.kotlin.domain)
}

dependencies {
    api(projects.core.domain)
}
