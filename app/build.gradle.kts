import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

// Firma de release: el archivo keystore.properties NO se sube al repositorio (ver .gitignore).
// Formato: storeFile=ruta/al/keystore.jks, storePassword=..., keyAlias=..., keyPassword=...
val archivoFirma = rootProject.file("keystore.properties")
val propiedadesFirma = Properties().apply {
    if (archivoFirma.exists()) archivoFirma.inputStream().use { load(it) }
}

android {
    namespace = "com.example.myapplication"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 34 // Pixel 7 con Android 14 (API 34)
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (archivoFirma.exists()) {
                storeFile = rootProject.file(propiedadesFirma.getProperty("storeFile"))
                storePassword = propiedadesFirma.getProperty("storePassword")
                keyAlias = propiedadesFirma.getProperty("keyAlias")
                keyPassword = propiedadesFirma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            if (archivoFirma.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/LICENSE.md"
            excludes += "/META-INF/LICENSE-notice.md"
        }
    }
}

dependencies {
    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.runtime.livedata)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    // Base de datos local (Room): caché de lo que entregan los microservicios
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)

    // Red: Retrofit + Gson (microservicios propios y API externa)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)

    // Escáner QR: CameraX + ML Kit
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode.scanning)

    // Pruebas unitarias (JVM): Kotest + MockK + corrutinas de prueba
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.junit5.jupiter)
    testImplementation(libs.mockk.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)

    // Pruebas instrumentadas (dispositivo): Compose UI Test
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.mockk.android)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Obligatorio para usar JUnit 5 (Kotest)
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// ---------------------------------------------------------------------------------------------
// Cobertura de la lógica (dominio, ViewModel y repositorios) con JaCoCo.
//   ./gradlew jacocoReporteUnitario     -> informe HTML en app/build/reports/jacoco/jacocoReporteUnitario/html
//   ./gradlew jacocoVerificarCobertura  -> falla si la cobertura de líneas es menor a 80 %
// La UI Compose, la cámara y las fábricas que dependen de Context se prueban en el dispositivo.
// ---------------------------------------------------------------------------------------------
jacoco {
    toolVersion = "0.8.13"
}

val paquetesLogica = listOf(
    "**/com/example/myapplication/domain/**",
    "**/com/example/myapplication/viewmodel/**",
    "**/com/example/myapplication/repository/**",
    "**/com/example/myapplication/data/Repositorio*",
    "**/com/example/myapplication/data/repository/**",
    "**/com/example/myapplication/data/remote/ErroresRed*",
    "**/com/example/myapplication/data/remote/Dtos*"
)

val directorioBuild = layout.buildDirectory.get().asFile

// Clases compiladas: ruta clásica (tmp/kotlin-classes) y la de AGP 9 con Kotlin integrado (built_in_kotlin).
val clasesLogica = fileTree(directorioBuild) {
    include("tmp/kotlin-classes/debug/**/*.class", "intermediates/built_in_kotlin/debug/**/*.class")
    exclude("**/*\$Companion.class")
}.matching { include(paquetesLogica) }

val datosEjecucion = fileTree(directorioBuild) {
    include("jacoco/testDebugUnitTest.exec", "outputs/unit_test_code_coverage/debugUnitTest/*.exec")
}

tasks.register<JacocoReport>("jacocoReporteUnitario") {
    group = "verification"
    description = "Informe de cobertura de las pruebas unitarias sobre la lógica de la app"
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesLogica)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosEjecucion)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("jacocoVerificarCobertura") {
    group = "verification"
    description = "Falla si la cobertura de líneas de la lógica es inferior a 80 %"
    dependsOn("jacocoReporteUnitario")
    classDirectories.setFrom(clasesLogica)
    executionData.setFrom(datosEjecucion)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
