@file:Suppress("UnstableApiUsage")

import com.android.build.api.dsl.ApplicationExtension
import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    kotlin("plugin.serialization") version "1.9.24"
    alias(libs.plugins.google.gms.google.services)
}

val whisperVersion: String = libs.versions.whisper.get()
val whisperCppDir: File = file("src/main/cpp/whisper.cpp")

val whisperCatalogFile: File = rootProject.file("gradle/libs.versions.toml")

val whisperUpstreamApi =
    "https://api.github.com/repos/ggml-org/whisper.cpp/releases/latest"

val whisperUpdateBlockStart =
    "# >>> whisper.cpp update check (managed by ./gradlew checkWhisperUpdates) >>>"
val whisperUpdateBlockEnd = "# <<< whisper.cpp update check <<<"

val whisperUpstreamCache: Provider<RegularFile> =
    rootProject.layout.buildDirectory.file("whisper/upstream-latest.txt")

fun whisperSemverParts(raw: String): List<Int> =
    raw.trim()
        .removePrefix("v")
        .split('.', '-', '+')
        .map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }

fun whisperCompareVersions(a: String, b: String): Int {
    val left = whisperSemverParts(a)
    val right = whisperSemverParts(b)
    for (index in 0 until maxOf(left.size, right.size)) {
        val l = left.getOrElse(index) { 0 }
        val r = right.getOrElse(index) { 0 }
        if (l != r) return l.compareTo(r)
    }
    return 0
}

fun whisperLatestUpstreamTag(cacheFile: File, forceRefresh: Boolean = false): String? {
    val maxAgeMs = 24L * 60 * 60 * 1000

    if (!forceRefresh && cacheFile.isFile) {
        val lines = cacheFile.readLines().filter { it.isNotBlank() }
        val stampedAt = lines.getOrNull(0)?.toLongOrNull()
        val cached = lines.getOrNull(1)
        if (stampedAt != null && cached != null &&
            System.currentTimeMillis() - stampedAt < maxAgeMs
        ) {
            return cached.removePrefix("v")
        }
    }

    val json = try {
        val connection =
            (URI(whisperUpstreamApi).toURL().openConnection() as java.net.HttpURLConnection)
                .apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    instanceFollowRedirects = true
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "notes-whisper-version-check")
                }
        connection.inputStream.bufferedReader().use { it.readText() }
            .also { connection.disconnect() }
    } catch (e: Exception) {
        project.logger.info("[whisper] upstream lookup failed: ${e.message}")
        return null
    }

    val tag = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"")
        .find(json)?.groupValues?.get(1)?.removePrefix("v")
        ?: return null

    runCatching {
        cacheFile.parentFile?.mkdirs()
        cacheFile.writeText("${System.currentTimeMillis()}\n$tag\n")
    }
    return tag
}

fun whisperAnnotateCatalog(original: String, current: String, latest: String?): String {
    val managedBlock = buildString {
        appendLine(whisperUpdateBlockStart)
        when {
            latest == null -> appendLine(
                "# Upstream version unknown (offline?). Re-run ./gradlew checkWhisperUpdates."
            )
            whisperCompareVersions(latest, current) > 0 -> {
                appendLine("# UPDATE AVAILABLE: whisper.cpp v$latest (this build: v$current)")
                appendLine("# Set whisper = \"$latest\" above, or run ./gradlew updateWhisperCpp.")
            }
            else -> appendLine("# Up to date (this build: v$current).")
        }
        append(whisperUpdateBlockEnd)
    }

    val blockRegex = Regex(
        "(?m)^" + Regex.escape(whisperUpdateBlockStart) +
            "[ \\t]*\\r?\\n[\\s\\S]*?^" + Regex.escape(whisperUpdateBlockEnd) +
            "[ \\t]*\\r?\\n?",
    )
    val cleaned = original.replace(blockRegex, "")

    val versionLine = Regex("(?m)^whisper[ \\t]*=[ \\t]*\"[^\"]*\"[ \\t]*$").find(cleaned)
        ?: return original

    val insertAt = versionLine.range.last + 1
    return cleaned.substring(0, insertAt) +
        "\n" + managedBlock + "\n" +
        cleaned.substring(insertAt).trimStart('\n')
}

val whisperDownloadTinyAsset: (String) -> File = { version ->
    val assetDir = file("src/main/assets")
    assetDir.mkdirs()
    val target = File(assetDir, "$tinyBaseName-$version.bin")

    if (target.exists() && target.length() > 0) {
        target
    } else {
        val url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/$tinyBaseName.bin"
        project.logger.lifecycle("[whisper] downloading tiny model for v$version from $url")

        val temp = File(assetDir, "${target.name}.part")
        val connection =
            (URI(url).toURL().openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 30_000
                readTimeout = 300_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "notes-whisper-asset-sync")
            }
        connection.inputStream.use { input ->
            temp.outputStream().buffered().use { output ->
                input.copyTo(output, bufferSize = 1 shl 16)
            }
        }
        check(temp.length() > 0) { "Downloaded tiny model is empty" }
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        project.logger.lifecycle(
            "[whisper] tiny model ready: ${target.name} (${target.length()} bytes)"
        )
        target
    }
}

val checkUpdatesOnBuild: Boolean =
    (project.findProperty("whisper.checkUpdates") as String?)?.toBoolean()
        ?: (System.getenv("CI") == null)

tasks.register("checkWhisperUpdates") {
    group = "whisper"
    description = "Annotates libs.versions.toml with the newest whisper.cpp release"

    outputs.upToDateWhen { false }

    doLast {
        val latest = whisperLatestUpstreamTag(whisperUpstreamCache.get().asFile)
        val original = whisperCatalogFile.readText()
        val annotated = whisperAnnotateCatalog(original, whisperVersion, latest)

        if (annotated != original) {
            whisperCatalogFile.writeText(annotated)
            logger.lifecycle("[whisper] updated the version check block in libs.versions.toml")
        }

        if (latest != null && whisperCompareVersions(latest, whisperVersion) > 0) {
            logger.warn(
                "[whisper] whisper.cpp v$latest is available (this build uses v$whisperVersion). " +
                    "Run ./gradlew updateWhisperCpp, or set whisper = \"$latest\" in " +
                    "gradle/libs.versions.toml."
            )
        } else if (latest != null) {
            logger.lifecycle("[whisper] whisper.cpp v$whisperVersion is up to date")
        } else {
            logger.info("[whisper] could not reach upstream — skipping the update check")
        }
    }
}

tasks.register("updateWhisperCpp") {
    group = "whisper"
    description = "Bumps whisper to the newest upstream release and syncs sources + assets"

    outputs.upToDateWhen { false }

    doLast {
        val latest = whisperLatestUpstreamTag(
            whisperUpstreamCache.get().asFile,
            forceRefresh = true,
        ) ?: error(
            "Could not resolve the latest whisper.cpp release. " +
                "Check the network connection and retry."
        )

        if (whisperCompareVersions(latest, whisperVersion) <= 0) {
            logger.lifecycle("[whisper] already on the newest release (v$whisperVersion)")
            return@doLast
        }

        val original = whisperCatalogFile.readText()
        val bumped = Regex("(?m)^(whisper[ \\t]*=[ \\t]*)\"[^\"]*\"")
            .replace(original) { match -> match.groupValues[1] + "\"$latest\"" }
        if (bumped != original) {
            whisperCatalogFile.writeText(bumped)
            logger.lifecycle("[whisper] catalog: v$whisperVersion -> v$latest")
        }

        fun git(vararg args: String): Int = providers.exec {
            workingDir = whisperCppDir
            commandLine(listOf("git") + args)
            isIgnoreExitValue = true
        }.result.get().exitValue

        val fetched = git("fetch", "--tags", "--force", "origin")
        if (fetched != 0) logger.warn("[whisper] git fetch returned $fetched; trying the checkout anyway")

        val checkedOut = git("checkout", "--detach", "--force", "v$latest")
        check(checkedOut == 0) {
            "git checkout v$latest failed. Is the tag available? Run 'git fetch --tags' in " +
                whisperCppDir.path
        }
        logger.lifecycle("[whisper] sources: checked out v$latest")

        whisperDownloadTinyAsset(latest)

        logger.lifecycle(
            "[whisper] done. Re-sync Gradle and rebuild; existing models will show as " +
                "'update available' on next launch."
        )
    }
}

tasks.register("syncWhisperCpp") {
    group = "whisper"
    description = "Checks out whisper.cpp v$whisperVersion in src/main/cpp/whisper.cpp"

    onlyIf { whisperCppDir.resolve(".git").exists() }

    doLast {
        val target = "v$whisperVersion"

        fun gitText(vararg args: String): String = providers.exec {
            workingDir = whisperCppDir
            commandLine(listOf("git") + args)
            isIgnoreExitValue = true
        }.standardOutput.asText.get().trim()

        fun git(vararg args: String): Int = providers.exec {
            workingDir = whisperCppDir
            commandLine(listOf("git") + args)
            isIgnoreExitValue = true
        }.result.get().exitValue

        if (gitText("describe", "--tags", "--exact-match") == target) {
            logger.info("[whisper] already at $target")
            return@doLast
        }

        if (gitText("tag", "--list", target).isEmpty()) {
            logger.lifecycle("[whisper] $target not in the local clone — fetching tags")
            val fetched = git("fetch", "--tags", "--force", "origin")
            if (fetched != 0) {
                logger.warn("[whisper] git fetch --tags failed (exit $fetched)")
            }
        }

        val checkedOut = git("checkout", "--detach", "--force", target)
        check(checkedOut == 0) {
            "Could not check out whisper.cpp $target. If the tag does not exist yet, " +
                "verify the version in gradle/libs.versions.toml (upstream releases: " +
                "https://github.com/ggml-org/whisper.cpp/releases)."
        }
        logger.lifecycle("[whisper] checked out $target")
    }
}

val upstreamBaseUrl = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/"
val tinyBaseName = "ggml-tiny"
val tinyAssetDir = file("src/main/assets")
val expectedTinyAsset = "$tinyBaseName-$whisperVersion.bin"

val downloadOnBump: Boolean =
    (project.findProperty("whisper.downloadOnBump") as String?)?.toBoolean() ?: true

tasks.register("syncWhisperAssets") {
    group = "whisper"
    description = "Ensures the bundled tiny model is stamped for whisper $whisperVersion"

    inputs.property("version", whisperVersion)
    inputs.property("downloadOnBump", downloadOnBump)

    outputs.upToDateWhen { false }

    doLast {
        val expected = File(tinyAssetDir, expectedTinyAsset)

        if (expected.exists() && expected.length() > 0) {
            logger.lifecycle("[whisper] tiny asset already stamped: ${expected.name}")
        } else if (downloadOnBump) {
            val downloaded = runCatching { whisperDownloadTinyAsset(whisperVersion) }
                .onFailure { failure ->
                    logger.warn(
                        "[whisper] download failed (${failure.message}); " +
                            "falling back to re-stamping a local copy"
                    )
                }
                .getOrNull()

            if (downloaded == null) restampTinyAsset(expected)
        } else {
            restampTinyAsset(expected)
        }

        tinyAssetDir.listFiles { f: File ->
            f.isFile && f.name.startsWith("$tinyBaseName-") &&
                f.name.endsWith(".bin") && f.name != expectedTinyAsset
        }?.forEach { stale ->
            logger.lifecycle("[whisper] pruning stale asset ${stale.name}")
            stale.delete()
        }

        check(expected.exists() && expected.length() > 0) {
            "Bundled tiny asset '$expectedTinyAsset' is missing after sync."
        }
    }
}

fun restampTinyAsset(expected: File) {
    val source = expected.parentFile?.listFiles { f: File ->
        f.isFile && f.name.startsWith(tinyBaseName) && f.name.endsWith(".bin") &&
            !f.name.endsWith(".part") && f != expected
    }?.maxByOrNull { it.length() }
        ?: expected.parentFile?.resolve("$tinyBaseName.bin")?.takeIf { it.exists() }

    check(source != null) {
        "No bundled tiny model found in ${expected.parentFile?.path} to re-stamp as " +
            "'${expected.name}'. Place a '$tinyBaseName-*.bin' there, or re-run with " +
            "-Pwhisper.downloadOnBump=true to fetch it. Upstream: " +
            "$upstreamBaseUrl$tinyBaseName.bin"
    }

    project.logger.lifecycle("[whisper] re-stamping ${source.name} -> ${expected.name}")
    source.copyTo(expected, overwrite = true)
}

tasks.matching { it.name.startsWith("merge") && it.name.endsWith("Assets") }.configureEach {
    dependsOn("syncWhisperAssets")
}

tasks.named("preBuild") {
    dependsOn("syncWhisperCpp")
    dependsOn("syncWhisperAssets")
    if (checkUpdatesOnBuild) dependsOn("checkWhisperUpdates")
}

configure<ApplicationExtension> {
    namespace = "com.xenonware.notes"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.xenonware.notes"
        minSdk = 29
        targetSdk = 37
        versionCode = 2
        versionName = "2.0-rc1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "XENON_COMMONS_VERSION", "\"${libs.versions.xenonCommons.get()}\"")
        buildConfigField("String", "XENON_UI_VERSION", "\"${libs.versions.xenonUi.get()}\"")
        buildConfigField("String", "WHISPER_CPP_VERSION", "\"$whisperVersion\"")
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }

        externalNativeBuild {
            cmake {
                arguments += listOf(
                    "-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON",
                    "-DWHISPER_CPP_VERSION=$whisperVersion",
                )
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    ndkVersion = "28.0.12433566"

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-d"
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
            buildConfigField("String", "XENON_COMMONS_VERSION", "\"${libs.versions.xenonCommons.get()}\"")
            buildConfigField("String", "XENON_UI_VERSION", "\"${libs.versions.xenonUi.get()}\"")
            buildConfigField("String", "WHISPER_CPP_VERSION", "\"$whisperVersion\"")
        }

        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
            buildConfigField("String", "XENON_COMMONS_VERSION", "\"${libs.versions.xenonCommons.get()}\"")
            buildConfigField("String", "XENON_UI_VERSION", "\"${libs.versions.xenonUi.get()}\"")
            buildConfigField("String", "WHISPER_CPP_VERSION", "\"$whisperVersion\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.xenon.commons)
    implementation(libs.reorderable)
    implementation(libs.androidx.material3.window.size.class1.android)
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database.ktx)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.firebase.database)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.androidx.compose.ui.graphics)

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.haze.blur)
    implementation(libs.haze.blur.materials)
    implementation(libs.androidx.animation.graphics)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.accompanist.systemuicontroller)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.ui)
    implementation(libs.androidx.appcompat)
    implementation(libs.mathparser.org.mxparser)
    implementation(libs.ui.graphics)
    implementation(libs.ui.tooling.preview)
    implementation(libs.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.vosk.android)

    implementation(libs.firebase.auth.ktx)
    implementation(libs.play.services.auth)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.androidx.compose.material3.window.size.class1)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.okhttp)

}
