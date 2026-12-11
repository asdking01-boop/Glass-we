package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val changelog: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val latestVersion: String) : UpdateCheckResult
    data class NoReleasesYet(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState
    data class ReadyToInstall(val apkFile: File) : UpdateDownloadState
    data class Error(val message: String) : UpdateDownloadState
}

object AppUpdater {

    private const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/asdking01-boop/Glass-we/releases/latest"
    private const val UPDATES_DIR_NAME = "updates"
    private const val APK_FILE_NAME = "glassify-update.apk"
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 5

    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME

    /**
     * Checks the latest GitHub Release on Dispatchers.IO and compares its semantic version
     * against BuildConfig.VERSION_NAME.
     */
    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(LATEST_RELEASE_API_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Glassify-Android/$currentVersionName")
            }

            val statusCode = connection.responseCode
            if (statusCode == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckResult.NoReleasesYet(currentVersionName)
            }
            if (statusCode !in 200..299) {
                return@withContext UpdateCheckResult.Error("GitHub returned HTTP $statusCode")
            }

            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(payload)

            val rawTag = json.optString("tag_name", "").trim()
            val remoteVersion = normalizeVersion(rawTag)
            if (remoteVersion.isEmpty()) {
                return@withContext UpdateCheckResult.Error("Latest release is missing a version tag.")
            }

            val releaseTitle = json.optString("name", "").trim().ifBlank { "Glassify v$remoteVersion" }
            val changelog = json.optString("body", "").trim()
                .ifBlank { "Performance improvements, widget refinements, and bug fixes." }
            val htmlUrl = json.optString("html_url", "")

            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            var apkSize = -1L
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.startsWith("https://")) {
                        apkUrl = downloadUrl
                        apkSize = asset.optLong("size", -1L)
                        break
                    }
                }
            }

            if (!isRemoteNewer(remoteVersion, currentVersionName)) {
                return@withContext UpdateCheckResult.UpToDate(
                    currentVersion = currentVersionName,
                    latestVersion = remoteVersion
                )
            }

            if (apkUrl == null) {
                return@withContext UpdateCheckResult.Error(
                    "Release v$remoteVersion is available, but no APK asset is attached yet."
                )
            }

            UpdateCheckResult.UpdateAvailable(
                ReleaseInfo(
                    tagName = rawTag,
                    versionName = remoteVersion,
                    releaseTitle = releaseTitle,
                    changelog = changelog,
                    apkDownloadUrl = apkUrl,
                    apkSizeBytes = apkSize,
                    htmlUrl = htmlUrl
                )
            )
        } catch (e: IOException) {
            UpdateCheckResult.Error("Unable to reach GitHub. Check your internet connection.")
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.message ?: "Failed to check for updates.")
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Streams the APK from GitHub Releases (following cross-host HTTPS redirects)
     * into cacheDir/updates/glassify-update.apk while emitting live progress updates.
     */
    fun downloadUpdate(context: Context, release: ReleaseInfo): Flow<UpdateDownloadState> = flow {
        val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }
        val targetFile = File(updatesDir, APK_FILE_NAME)
        val tempFile = File(updatesDir, "$APK_FILE_NAME.part")

        if (tempFile.exists()) tempFile.delete()

        emit(UpdateDownloadState.Downloading(progressPercent = 0, downloadedBytes = 0L, totalBytes = release.apkSizeBytes))

        var connection: HttpURLConnection? = null
        try {
            connection = openFollowingHttpsRedirects(release.apkDownloadUrl)
            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                emit(UpdateDownloadState.Error("Download failed with HTTP $statusCode"))
                return@flow
            }

            val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            var downloadedBytes = 0L
            var lastEmittedPercent = -1
            var lastEmitTimeMs = 0L

            BufferedInputStream(connection.inputStream).use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read

                        val percent = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            -1
                        }
                        val nowMs = System.currentTimeMillis()
                        if (percent != lastEmittedPercent || nowMs - lastEmitTimeMs >= 150L) {
                            lastEmittedPercent = percent
                            lastEmitTimeMs = nowMs
                            emit(
                                UpdateDownloadState.Downloading(
                                    progressPercent = percent.coerceAtLeast(0),
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes
                                )
                            )
                        }
                    }
                    output.flush()
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            emit(UpdateDownloadState.ReadyToInstall(targetFile))
        } catch (e: IOException) {
            tempFile.delete()
            emit(UpdateDownloadState.Error("Download interrupted. Please try again."))
        } catch (e: Exception) {
            tempFile.delete()
            emit(UpdateDownloadState.Error(e.message ?: "Failed to download update."))
        } finally {
            connection?.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createUnknownSourcesSettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
    }

    /**
     * Triggers the Android package installer for the downloaded APK using FileProvider.
     */
    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            true
        }.getOrDefault(false)
    }

    internal fun normalizeVersion(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V").trim()
    }

    internal fun isRemoteNewer(remoteVersion: String, localVersion: String): Boolean {
        val remoteParts = parseNumericParts(remoteVersion)
        val localParts = parseNumericParts(localVersion)
        val count = max(remoteParts.size, localParts.size)
        for (i in 0 until count) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    private fun parseNumericParts(version: String): List<Int> {
        val core = normalizeVersion(version).substringBefore('-').substringBefore('+')
        return core.split('.').map { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    private fun openFollowingHttpsRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            if (!currentUrl.startsWith("https://")) {
                throw IOException("Refusing non-HTTPS update URL.")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "Glassify-Android/$currentVersionName")
                setRequestProperty("Accept", "application/octet-stream")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 ||
                code == 308
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IOException("Redirect response missing Location header.")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects while downloading update.")
    }
}
