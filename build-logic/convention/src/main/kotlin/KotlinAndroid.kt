import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Shared Android + Kotlin baseline (minSdk 26, compileSdk latest stable, JDK 21).
 * AGP 9 compiles Kotlin itself (built-in Kotlin), so no kotlin-android plugin is applied here.
 */
internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension) {
    val jvm = libs.version("jvmTarget")
    commonExtension.apply {
        compileSdk {
            version = release(libs.version("compileSdk").toInt()) {
                minorApiLevel = libs.version("compileSdkMinor").toInt()
            }
        }
        defaultConfig.minSdk = libs.version("minSdk").toInt()
        compileOptions.sourceCompatibility = JavaVersion.toVersion(jvm)
        compileOptions.targetCompatibility = JavaVersion.toVersion(jvm)
    }
    extensions.configure<KotlinAndroidProjectExtension> {
        jvmToolchain(jvm.toInt())
        compilerOptions.jvmTarget.set(JvmTarget.fromTarget(jvm))
    }
    dependencies {
        add("testImplementation", libs.library("junit"))
        add("testImplementation", libs.library("kotlinx-coroutines-test"))
        add("testImplementation", libs.library("turbine"))
    }
}
