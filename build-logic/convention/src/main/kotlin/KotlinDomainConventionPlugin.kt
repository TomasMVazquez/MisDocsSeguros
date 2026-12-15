import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Pure Kotlin JVM module: the Android classpath is unreachable by construction. */
class KotlinDomainConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("kotlin-jvm"))
        pluginManager.apply(libs.pluginId("kover"))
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
        // Lets the single `./gradlew testDebugUnitTest` command (local build and CI) run JVM-only tests too.
        tasks.register("testDebugUnitTest") {
            dependsOn("test")
        }
        extensions.configure<KoverProjectExtension> {
            reports {
                total {
                    verify {
                        rule("Domain 80% Minimum Coverage") {
                            minBound(80)
                        }
                    }
                }
            }
        }
    }
}
