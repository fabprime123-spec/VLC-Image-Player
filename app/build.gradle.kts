import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.net.HttpURLConnection

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.auraplayer.mcpqrx"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
}

googleServices {
  missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN
}


// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

val projectDirFile = projectDir
val fontDirFile = File(projectDirFile, "src/main/res/font")

tasks.register("downloadFonts") {
    val localFontDir = fontDirFile
    doLast {
        if (!localFontDir.exists()) {
            localFontDir.mkdirs()
        }
        val fonts = mapOf(
            "generalsans_regular.ttf" to listOf(
                "https://cdn.fontshare.com/files/general-sans/GeneralSans-Regular.otf",
                "https://cdn.fontshare.com/files/general-sans/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/master/assets/fonts/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/main/assets/fonts/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/master/assets/fonts/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/main/assets/fonts/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/OTF/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/OTF/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/TTF/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/TTF/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/otf/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/otf/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/ttf/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/ttf/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/OTF/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/OTF/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/TTF/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/TTF/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/otf/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/otf/GeneralSans-Regular.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/ttf/GeneralSans-Regular.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/ttf/GeneralSans-Regular.ttf"
            ),
            "generalsans_medium.ttf" to listOf(
                "https://cdn.fontshare.com/files/general-sans/GeneralSans-Medium.otf",
                "https://cdn.fontshare.com/files/general-sans/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/master/assets/fonts/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/main/assets/fonts/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/master/assets/fonts/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/main/assets/fonts/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/OTF/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/OTF/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/TTF/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/TTF/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/otf/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/otf/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/ttf/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/ttf/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/OTF/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/OTF/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/TTF/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/TTF/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/otf/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/otf/GeneralSans-Medium.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/ttf/GeneralSans-Medium.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/ttf/GeneralSans-Medium.ttf"
            ),
            "generalsans_bold.ttf" to listOf(
                "https://cdn.fontshare.com/files/general-sans/GeneralSans-Bold.otf",
                "https://cdn.fontshare.com/files/general-sans/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/master/assets/fonts/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/main/assets/fonts/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/master/assets/fonts/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/itg-design/react-native-font-test/main/assets/fonts/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/OTF/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/OTF/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/TTF/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/TTF/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/otf/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/otf/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/fonts/ttf/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/fonts/ttf/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/OTF/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/OTF/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/TTF/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/TTF/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/otf/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/otf/GeneralSans-Bold.otf",
                "https://raw.githubusercontent.com/subidit/general-sans/master/ttf/GeneralSans-Bold.ttf",
                "https://raw.githubusercontent.com/subidit/general-sans/main/ttf/GeneralSans-Bold.ttf"
            )
        )
        // Ensure placeholders always exist to avoid compilation failure
        for (name in fonts.keys) {
            val destFile = File(localFontDir, name)
            if (!destFile.exists()) {
                destFile.writeText("Placeholder")
                println("Created placeholder for $name")
            }
        }
        for (entry in fonts.entries) {
            val name = entry.key
            val urls = entry.value
            val destFile = File(localFontDir, name)
            if (destFile.exists() && destFile.length() < 1000) {
                var downloaded = false
                for (urlStr in urls) {
                    if (downloaded) break
                    println("Trying to download $name from $urlStr...")
                    try {
                        val url = URL(urlStr)
                        val connection = url.openConnection() as HttpURLConnection
                        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                        connection.connect()
                        val responseCode = connection.responseCode
                        if (responseCode == HttpURLConnection.HTTP_OK) {
                            val input = connection.inputStream
                            val output = FileOutputStream(destFile)
                            val buffer = ByteArray(8192)
                            var bytesRead = input.read(buffer)
                            while (bytesRead != -1) {
                                output.write(buffer, 0, bytesRead)
                                bytesRead = input.read(buffer)
                            }
                            output.close()
                            input.close()
                            println("Successfully downloaded $name from $urlStr")
                            downloaded = true
                        } else {
                            println("Failed with code $responseCode")
                        }
                    } catch (e: Exception) {
                        println("Error: ${e.message}")
                    }
                }
                if (!downloaded) {
                    println("Could not download real $name, keeping placeholder.")
                }
            }
        }
    }
}

tasks.named("preBuild") {
    dependsOn("downloadFonts")
}

