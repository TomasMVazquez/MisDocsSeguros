import com.android.build.api.dsl.ApplicationExtension
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("kotlin-compose"))
        pluginManager.apply(libs.pluginId("kotlin-serialization"))
        pluginManager.apply(libs.pluginId("kover"))
        extensions.configure<ApplicationExtension> {
            configureKotlinAndroid(this)
            defaultConfig.targetSdk = libs.version("targetSdk").toInt()
            buildFeatures.compose = true
            buildTypes.getByName("release") {
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            }
            packaging.resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
            testOptions.unitTests.isReturnDefaultValues = true
        }
        configureComposeDependencies()
        dependencies {
            add("implementation", libs.library("androidx-core-ktx"))
            add("implementation", libs.library("androidx-activity-compose"))
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-navigation3"))
            add("implementation", libs.library("androidx-navigation3-runtime"))
            add("implementation", libs.library("androidx-navigation3-ui"))
            add("implementation", libs.library("kotlinx-serialization-core"))
            add("implementation", platform(libs.library("koin-bom")))
            add("implementation", libs.library("koin-android"))
            add("implementation", libs.library("koin-androidx-compose"))
            add("testImplementation", platform(libs.library("koin-bom")))
            add("testImplementation", libs.library("koin-test"))
            add("testImplementation", libs.library("koin-test-junit4"))
            add("testImplementation", libs.library("konsist"))
        }
        // The global gate measures logic only: declarative UI, DI wiring, navigation and generated code are excluded.
        extensions.configure<KoverProjectExtension> {
            reports {
                filters {
                    excludes {
                        annotatedBy(
                            "androidx.compose.runtime.Composable",
                            "androidx.compose.ui.tooling.preview.Preview",
                        )
                        classes(
                            "*ComposableSingletons*",
                            "*_Impl*",
                            "*BuildConfig*",
                            "*.R",
                            "*.R$*",
                            "*.di.*",
                            "*.navigation.*",
                            "*.designsystem.*",
                            // Android entry points and platform factories: only instrumented tests can run them.
                            "*.MainActivity",
                            "*.MisDocsSegurosApp",
                            "*.DataStoreFactory",
                        )
                    }
                }
                total {
                    verify {
                        rule("Global 70% Minimum Coverage") {
                            minBound(70)
                        }
                    }
                }
            }
        }
    }
}
