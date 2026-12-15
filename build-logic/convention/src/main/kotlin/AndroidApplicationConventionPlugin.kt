import com.android.build.api.dsl.ApplicationExtension
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Plugin
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import java.io.StringReader
import java.util.Properties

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
            val uploadKey = uploadKeyProperties()
            val unsigned = hasProperty("skipSigning")
            if (uploadKey != null && !unsigned) {
                signingConfigs.create("release") {
                    storeFile = file(uploadKey.getValue("UPLOAD_STORE_FILE"))
                    storePassword = uploadKey.getValue("UPLOAD_STORE_PASSWORD")
                    keyAlias = uploadKey.getValue("UPLOAD_KEY_ALIAS")
                    keyPassword = uploadKey.getValue("UPLOAD_KEY_PASSWORD")
                }
            }
            buildTypes.getByName("debug") {
                isDebuggable = true
                isMinifyEnabled = false
                applicationIdSuffix = ".debug"
                versionNameSuffix = "-debug"
            }
            buildTypes.getByName("release") {
                isDebuggable = false
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
                signingConfig = signingConfigs.findByName("release")
            }
            if (uploadKey == null && !unsigned) failReleaseWithoutUploadKey()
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

private val releasePackagingTasks = setOf("bundleRelease", "assembleRelease", "packageRelease")

private val uploadKeyNames = listOf("UPLOAD_STORE_FILE", "UPLOAD_STORE_PASSWORD", "UPLOAD_KEY_ALIAS", "UPLOAD_KEY_PASSWORD")

/** Upload key values from local.properties, then environment variables; null unless all four exist. */
private fun Project.uploadKeyProperties(): Map<String, String>? {
    val local = Properties().apply {
        val file = rootProject.layout.projectDirectory.file("local.properties")
        providers.fileContents(file).asText.orNull?.let { load(StringReader(it)) }
    }
    val values = uploadKeyNames.associateWith { name ->
        local.getProperty(name)?.takeIf { it.isNotBlank() } ?: providers.environmentVariable(name).orNull
    }
    return values.takeIf { it.values.all { value -> !value.isNullOrBlank() } }
        ?.mapValues { it.value!! }
}

/** Only a requested release package needs the keys: debug, test, lint and Kover runs also reach `preReleaseBuild`. */
private fun Project.failReleaseWithoutUploadKey() {
    val releaseRequested = gradle.startParameter.taskNames.any { it.substringAfterLast(':') in releasePackagingTasks }
    if (!releaseRequested) return
    val message = "Release signing needs ${uploadKeyNames.joinToString()} in local.properties or the environment " +
        "(see docs/store/guia-publicacion.md), or pass -PskipSigning for an unsigned build."
    tasks.configureEach {
        if (name == "preReleaseBuild") {
            doFirst { throw GradleException(message) }
        }
    }
}
