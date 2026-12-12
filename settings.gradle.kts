import java.io.File
pluginManagement {
    repositories { google(); mavenCentral(); maven("https://jitpack.io"); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral(); maven("https://jitpack.io") }
}
rootProject.name = "HypePlay"
include(":app")

// Moonlight (GPLv3) is downloaded on the first Sync and turned into the ":moonlight" module.
val repo = file("moonlight-android")
if (!file("moonlight-android/app/src/main/jni/moonlight-core/moonlight-common-c/enet/include").exists()) {
    repo.deleteRecursively()   // half-finished download
    println("Downloading Moonlight, first time only...")
    // Studio does not always see Git on PATH, so also look in the usual Windows folders
    val gitExe = listOf(System.getenv("ProgramFiles") + "\\Git\\cmd\\git.exe",
        System.getenv("ProgramFiles(x86)") + "\\Git\\cmd\\git.exe",
        System.getenv("LOCALAPPDATA") + "\\Programs\\Git\\cmd\\git.exe").firstOrNull { File(it).exists() } ?: "git"
    val pb = ProcessBuilder(gitExe, "-c", "core.longpaths=true", "clone", "--recursive", "--depth", "1", "--shallow-submodules",
        "https://github.com/moonlight-stream/moonlight-android.git", repo.absolutePath)
        .redirectErrorStream(true)
    val git = try { pb.start() } catch (e: java.io.IOException) {
        error("Git is not installed. Install it from https://git-scm.com/download/win, then close and reopen Android Studio.")
    }
    val log = git.inputStream.bufferedReader().readText()
    check(git.waitFor() == 0) { "Moonlight download failed (is Git installed?):\n$log" }
}
val gradleFile = file("moonlight-android/app/build.gradle")
val original = gradleFile.readText()
if ("com.android.library" !in original) {
    val ndk = Regex("ndkVersion\\s+\"([^\"]+)\"").find(original)!!.groupValues[1]
    val deps = original.substring(original.indexOf("\ndependencies {"))
    val mf = file("moonlight-android/app/src/main/AndroidManifest.xml")
    mf.writeText(mf.readText()
        .replace(Regex("<application\\b[^>]*>"), "<application>")
        .replace(Regex("<intent-filter>(?:(?!</intent-filter>).)*?LAUNCHER.*?</intent-filter>", RegexOption.DOT_MATCHES_ALL), ""))
    gradleFile.writeText("""apply plugin: 'com.android.library'
android {
    ndkVersion "$ndk"
    compileSdk 37
    namespace 'com.limelight'
    buildFeatures { buildConfig = true; resValues = true }
    defaultConfig {
        minSdk 21
        buildConfigField "boolean", "ROOT_BUILD", "false"
        buildConfigField "String", "APPLICATION_ID", '"com.hypeplay.cloud"'
        resValue "string", "app_label", "Hype Play"
        externalNativeBuild { ndkBuild { arguments "PRODUCT_FLAVOR=nonRoot" } }
    }
    compileOptions { sourceCompatibility JavaVersion.VERSION_17; targetCompatibility JavaVersion.VERSION_17; coreLibraryDesugaringEnabled true }
    externalNativeBuild { ndkBuild { path "src/main/jni/Android.mk" } }
    lint { abortOnError false }
}
""" + deps)
}
include(":moonlight")
project(":moonlight").projectDir = file("moonlight-android/app")
