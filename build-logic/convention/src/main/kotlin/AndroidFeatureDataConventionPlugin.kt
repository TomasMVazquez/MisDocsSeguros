import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Feature data layer. Deliberately without Retrofit, OkHttp, Kotlinx Serialization JSON
 * or WorkManager: MisDocsSeguros has no network layer in the MVP (ADR-0002).
 */
class AndroidFeatureDataConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("convention-android-library"))
        dependencies {
            add("implementation", platform(libs.library("koin-bom")))
            add("implementation", libs.library("koin-core"))
            add("implementation", libs.library("koin-android"))
            add("implementation", project(":core:domain"))
            add("implementation", project(":core:data"))
        }
    }
}
