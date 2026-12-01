import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    // D21 cierre: herramienta de cobertura existente en el toolchain (sin descargas nuevas).
    jacoco
}

// NV-14 Fase B: el plugin oficial de Google solo se aplica cuando el proyecto
// Firebase está configurado. Sin `google-services.json` el build sigue siendo
// reproducible y el runtime FCM queda explícitamente bloqueado.
val googleServicesConfigured = file("google-services.json").exists()
if (googleServicesConfigured) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.thehouse.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.thehouse.app"
        minSdk = 26
        targetSdk = 37
        // Hotfix 1.1.1: corrige crash de startup en release (AGP optimization/packageScope).
        versionCode = 10101
        versionName = "1.1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_BASE_URL", "\"https://ca-thehouse-u2.grayisland-cb722b5f.eastus2.azurecontainerapps.io/\"")
        // NV-15: URL centralizada del aviso de privacidad. Vacío = BLOCKED-PRIVACY-URL;
        // no se hardcodea un dominio ni se inventa contenido legal.
        buildConfigField("String", "PRIVACY_POLICY_URL", "\"\"")
        buildConfigField("boolean", "FCM_CONFIGURED", googleServicesConfigured.toString())
    }

    // NV-03: las credenciales de firma provienen de variables de entorno (nunca del repositorio).
    val keystoreSigning: SigningCredentials? = loadSigningCredentials()

    signingConfigs {
        create("release") {
            keystoreSigning?.let { creds ->
                storeFile = file(creds.storePath)
                storePassword = creds.storePassword
                keyAlias = creds.keyAlias
                keyPassword = creds.keyPassword
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "true")
            // D21: instrumentación JVM para cobertura real ( JaCoCo ).
            enableUnitTestCoverage = true
        }
        release {
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "false")
            keystoreSigning?.let {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// D21 adenda SCA: activar dependency locking solo en los classpath de runtime
// de producción. Las configuraciones de test/androidTest/debug-only NO se
// bloquean: Trivy excluye dependencias de desarrollo por defecto y el gate se
// aplica al artefacto que realmente se envía al dispositivo.
// D21 adenda SCA (NV-02/NV-18): Trivy declara soporte oficial para
// `*gradle.lockfile` (vulnerabilidades + SBOM, sin acceso a Internet, dependencias
// de desarrollo excluidas por defecto). `libs.versions.toml` NO es un artefacto
// soportado: escanearlo no cubre dependencias transitivas. Se bloquean las dos
// configuraciones de runtime de producción para generar un inventario REAL.
configurations.configureEach {
    if (name == "releaseRuntimeClasspath" || name == "debugRuntimeClasspath") {
        resolutionStrategy.activateDependencyLocking()
    }
}

// versión según VERSIONING.md: 1.0.0 → 10000
// (definida en defaultConfig: versionCode = 10000, versionName = "1.0.0")

/**
 * Lee las credenciales de firma desde variables de entorno THEHOUSE_*.
 *
 * Nunca escribe valores en logs ni los versiona. Si alguna falta, devuelve null
 * y el build release se produce sin signingConfig (fallo posterior en firmado).
 */
data class SigningCredentials(
    val storePath: String,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

fun loadSigningCredentials(): SigningCredentials? {
    val storePath = System.getenv("THEHOUSE_KEYSTORE_PATH") ?: return null
    val storePassword = System.getenv("THEHOUSE_KEYSTORE_PASSWORD") ?: return null
    val keyAlias = System.getenv("THEHOUSE_KEY_ALIAS") ?: return null
    val keyPassword = System.getenv("THEHOUSE_KEY_PASSWORD") ?: return null
    if (storePath.isBlank() || storePassword.isBlank() ||
        keyAlias.isBlank() || keyPassword.isBlank()
    ) {
        return null
    }
    return SigningCredentials(storePath, storePassword, keyAlias, keyPassword)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinx.serialization)

    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    implementation(libs.maplibre.android.sdk)

    implementation(libs.androidx.work.runtime.ktx)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver3)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// D21: reporte verificable de cobertura de líneas/ramas/paquetes (JaCoCo).
// Sin exclusiones artificiales; solo clases generadas por el toolchain.
tasks.register<JacocoReport>("jacocoDebugTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(true)
    }
    val mainSrc = "$projectDir/src/main/java"
    sourceDirectories.setFrom(files(mainSrc))
    // AGP 9.5 ubica las clases Kotlin en built_in_kotlinc (no en tmp/kotlin-classes).
    val kotlinClassDir = "$buildDir/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"
    val javaClassDir = "$buildDir/intermediates/javac/debug/compileDebugJavaWithJavac/classes"
    classDirectories.setFrom(files(kotlinClassDir, javaClassDir))
    executionData.setFrom(fileTree(mapOf(
        "dir" to buildDir,
        "includes" to listOf("jacoco/*.exec", "outputs/unit_test_code_coverage/debugUnitTest/*.exec"),
    )))
}

// D21 adenda SCA — inventario verificable de dependencias.
// `gradle.lockfile` es el único artefacto Gradle que Trivy escanea como ecosistema
// Java (docs oficiales: coverage/language/java). Se genera resolviendo los
// classpaths de runtime reales, nunca a mano.
tasks.register("resolveScaDependencies") {
    group = "security"
    description = "Resuelve los classpaths de producción para generar gradle.lockfile."
    notCompatibleWithConfigurationCache("Resuelve configuraciones en tiempo de ejecución.")
    doLast {
        configurations.getByName("releaseRuntimeClasspath").resolve()
        configurations.getByName("debugRuntimeClasspath").resolve()
    }
}

tasks.register("verifyDependencyInventory") {
    group = "security"
    description = "Falla si no existe un inventario Gradle real y no vacío."
    notCompatibleWithConfigurationCache("Lee el lockfile del proyecto en tiempo de ejecución.")
    doLast {
        val lockFile = file("gradle.lockfile")
        require(lockFile.exists()) {
            "SCA_INVENTORY_MISSING: no existe gradle.lockfile. " +
                "Ejecuta: ./gradlew :app:resolveScaDependencies --write-locks"
        }
        val coordinates = lockFile.readLines().filter { line ->
            line.isNotBlank() && !line.startsWith("#") &&
                line.contains(":") && !line.startsWith("empty=")
        }
        require(coordinates.isNotEmpty()) {
            "SCA_INVENTORY_EMPTY: gradle.lockfile no contiene coordenadas resueltas."
        }
        println("SCA_INVENTORY_OK components=" + coordinates.size)
    }
}
