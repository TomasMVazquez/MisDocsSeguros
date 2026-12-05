import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("kotlin-compose"))
        pluginManager.apply(libs.pluginId("kotlin-serialization"))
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
        }
    }
}
