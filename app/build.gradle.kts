import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// No Windows os testes não rodam se o caminho tiver acento (ex.: "Claudão"), então
// nesse caso os arquivos de compilação vão para AppData/Local/Bookie-build.
val localAppData: String? = System.getenv("LOCALAPPDATA")
if (localAppData != null && rootDir.path.any { it.code > 127 }) {
    layout.buildDirectory.set(File(localAppData, "Bookie-build"))
}

// No GitHub a versão vem do workflow; localmente vale o padrão abaixo.
val appVersion = System.getenv("BOOKIE_VERSION_NAME")?.takeIf { it.isNotBlank() } ?: "1.2.0"
val versionParts = appVersion.split(".").map { it.toInt() }

// Assinatura: variáveis de ambiente no GitHub, keystore.properties no computador.
val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
fun signingValue(env: String, prop: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() } ?: keystoreProps.getProperty(prop)

val keystoreFile = signingValue("BOOKIE_KEYSTORE_PATH", "storeFile")
    ?.let { rootProject.file(it) }
    ?.takeIf { it.exists() }

android {
    namespace = "com.luizfelipe.bookie"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.luizfelipe.bookie"
        minSdk = 26
        targetSdk = 36
        versionCode = versionParts[0] * 1_000_000 + versionParts[1] * 1_000 + versionParts[2]
        versionName = appVersion
        buildConfigField("String", "GITHUB_REPO", "\"7u1zFelipe/Bookie\"")
    }

    signingConfigs {
        if (keystoreFile != null) {
            create("release") {
                storeFile = keystoreFile
                storePassword = signingValue("BOOKIE_KEYSTORE_PASSWORD", "storePassword")
                keyAlias = signingValue("BOOKIE_KEY_ALIAS", "keyAlias")
                keyPassword = signingValue("BOOKIE_KEYSTORE_PASSWORD", "storePassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Sem a chave o APK sai sem assinatura, em vez de sair com uma chave
            // diferente que impediria o celular de aceitar a atualização.
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.android.gms:play-services-auth:21.5.1")
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("org.json:json:20240303")
}
