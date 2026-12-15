import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeaturePresentationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("convention-android-compose"))
        pluginManager.apply(libs.pluginId("kotlin-serialization"))
        dependencies {
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-navigation3"))
            add("implementation", libs.library("androidx-navigation3-runtime"))
            add("implementation", libs.library("kotlinx-serialization-core"))
            add("implementation", platform(libs.library("koin-bom")))
            add("implementation", libs.library("koin-androidx-compose"))
            add("implementation", project(":core:domain"))
            add("implementation", project(":core:ui"))
        }
    }
}
