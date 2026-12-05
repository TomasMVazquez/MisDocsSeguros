import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Pure Kotlin JVM module: the Android classpath is unreachable by construction. */
class KotlinDomainConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("kotlin-jvm"))
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(libs.version("jvmTarget").toInt())
        }
        dependencies {
            // api: AppDispatchers exposes CoroutineDispatcher and UseCases return Flow.
            add("api", libs.library("kotlinx-coroutines-core"))
            add("testImplementation", libs.library("junit"))
            add("testImplementation", libs.library("kotlinx-coroutines-test"))
            add("testImplementation", libs.library("turbine"))
        }
    }
}
