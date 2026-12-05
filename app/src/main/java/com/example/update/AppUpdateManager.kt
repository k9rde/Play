package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class UpdateReleaseInfo(
    val version: String,
    val versionCode: Int,
    val releaseDate: String,
    val sizeMb: Double,
    val apkUrl: String,
    val pageUrl: String,
    val changelog: List<String>,
)

sealed interface InAppUpdateState {
    data object Hidden : InAppUpdateState
    data object Checking : InAppUpdateState
    data class UpToDate(val currentVersion: String) : InAppUpdateState
    data class Available(val info: UpdateReleaseInfo) : InAppUpdateState
    data class Downloading(
        val info: UpdateReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progress: Float,
    ) : InAppUpdateState
    data class ReadyToInstall(
        val info: UpdateReleaseInfo,
        val apkFile: File,
        val needsInstallPermission: Boolean,
    ) : InAppUpdateState
    data class Error(
        val info: UpdateReleaseInfo?,
        val message: String,
    ) : InAppUpdateState
}

class AppUpdateManager(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<InAppUpdateState>(InAppUpdateState.Hidden)
    val state: StateFlow<InAppUpdateState> = _state.asStateFlow()

    private var downloadJob: Job? = null
    private var hasAutoChecked = false

    companion object {
        const val VERSION_MANIFEST_URL = "https://k9rde.github.io/Play/version.json"
        const val DEFAULT_APK_URL = "https://k9rde.github.io/Play/barra-alsalfah.apk"

        internal fun isRemoteNewer(
            remoteVersion: String,
            remoteVersionCode: Int,
            localVersionName: String = BuildConfig.VERSION_NAME,
            localVersionCode: Int = BuildConfig.VERSION_CODE,
        ): Boolean {
            if (remoteVersionCode > localVersionCode) return true
            return compareSemVer(remoteVersion, localVersionName) > 0
        }

        internal fun compareSemVer(remoteRaw: String, localRaw: String): Int {
            val rParts = remoteRaw.trim().removePrefix("v").removePrefix("V")
                .split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
            val lParts = localRaw.trim().removePrefix("v").removePrefix("V")
                .split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
            val maxLen = maxOf(rParts.size, lParts.size)
            for (i in 0 until maxLen) {
                val r = rParts.getOrElse(i) { 0 }
                val l = lParts.getOrElse(i) { 0 }
                if (r != l) return r.compareTo(l)
            }
            return 0
        }

        fun formatMegabytes(bytes: Long): String {
            val mb = bytes.toDouble() / (1024.0 * 1024.0)
            return String.format(Locale.US, "%.1f MB", mb)
        }
    }

    fun checkForUpdatesOnLaunch(autoCheckEnabled: Boolean, isEn: Boolean) {
        if (!autoCheckEnabled || hasAutoChecked) return
        hasAutoChecked = true
        checkForUpdates(userInitiated = false, isEn = isEn)
    }

    fun checkForUpdates(userInitiated: Boolean, isEn: Boolean) {
        if (_state.value is InAppUpdateState.Downloading) return
        if (userInitiated) {
            _state.value = InAppUpdateState.Checking
        }

        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { fetchReleaseManifest() }
            }
            result.onSuccess { info ->
                val newer = isRemoteNewer(info.version, info.versionCode)
                if (newer) {
                    val cachedApk = apkFileFor(info.version)
                    if (cachedApk.exists() && cachedApk.length() > 1_000_000L) {
                        _state.value = InAppUpdateState.ReadyToInstall(
                            info = info,
                            apkFile = cachedApk,
                            needsInstallPermission = needsUnknownSourcesPermission(),
                        )
                    } else {
                        _state.value = InAppUpdateState.Available(info)
                    }
                } else if (userInitiated) {
                    _state.value = InAppUpdateState.UpToDate("v${BuildConfig.VERSION_NAME}")
                }
            }.onFailure { err ->
                if (userInitiated) {
                    _state.value = InAppUpdateState.Error(
                        info = null,
                        message = if (isEn) {
                            "Could not check GitHub updates: ${err.localizedMessage ?: "Network error"}"
                        } else {
                            "تعذّر التحقق من التحديثات على GitHub: تأكد من اتصالك بالإنترنت وحاول مجدداً."
                        },
                    )
                }
            }
        }
    }

    fun startDownload(info: UpdateReleaseInfo, isEn: Boolean) {
        if (_state.value is InAppUpdateState.Downloading) return
        downloadJob?.cancel()

        val estimatedTotal = (info.sizeMb * 1024.0 * 1024.0).toLong().coerceAtLeast(1L)
        _state.value = InAppUpdateState.Downloading(
            info = info,
            downloadedBytes = 0L,
            totalBytes = estimatedTotal,
            progress = 0f,
        )

        downloadJob = scope.launch {
            val targetFile = apkFileFor(info.version)
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    targetFile.parentFile?.mkdirs()
                    if (tempFile.exists()) tempFile.delete()

                    val baseApkUrl = info.apkUrl.ifBlank { DEFAULT_APK_URL }
                    val sep = if ('?' in baseApkUrl) "&" else "?"
                    val freshApkUrl = "$baseApkUrl${sep}v=${info.versionCode}"
                    val connection = openFollowingRedirects(freshApkUrl)
                    try {
                        val code = connection.responseCode
                        if (code !in 200..299) {
                            error("HTTP $code")
                        }
                        val contentLength = connection.contentLengthLong
                            .takeIf { it > 0L } ?: estimatedTotal

                        var downloaded = 0L
                        var lastUiUpdateMs = 0L
                        connection.inputStream.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                while (isActive) {
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    downloaded += read
                                    val now = System.currentTimeMillis()
                                    if (now - lastUiUpdateMs >= 80L || downloaded >= contentLength) {
                                        lastUiUpdateMs = now
                                        val ratio = (downloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 0.99f)
                                        _state.value = InAppUpdateState.Downloading(
                                            info = info,
                                            downloadedBytes = downloaded,
                                            totalBytes = contentLength.coerceAtLeast(downloaded),
                                            progress = ratio,
                                        )
                                    }
                                }
                            }
                        }

                        if (!isActive) throw CancellationException("Download cancelled")
                        if (tempFile.length() < 512_000L) {
                            error("Invalid APK file size")
                        }
                        if (targetFile.exists()) targetFile.delete()
                        if (!tempFile.renameTo(targetFile)) {
                            tempFile.copyTo(targetFile, overwrite = true)
                            tempFile.delete()
                        }
                        targetFile
                    } finally {
                        connection.disconnect()
                    }
                }
            }

            result.onSuccess { file ->
                _state.value = InAppUpdateState.ReadyToInstall(
                    info = info,
                    apkFile = file,
                    needsInstallPermission = needsUnknownSourcesPermission(),
                )
            }.onFailure { err ->
                if (tempFile.exists()) tempFile.delete()
                if (err is CancellationException) {
                    _state.value = InAppUpdateState.Hidden
                } else {
                    _state.value = InAppUpdateState.Error(
                        info = info,
                        message = if (isEn) {
                            "Update download failed: ${err.localizedMessage ?: "Network interrupted"}"
                        } else {
                            "فشل تنزيل التحديث. تحقق من الإنترنت وأعد المحاولة."
                        },
                    )
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _state.value = InAppUpdateState.Hidden
    }

    fun dismiss() {
        if (_state.value is InAppUpdateState.Downloading) return
        _state.value = InAppUpdateState.Hidden
    }

    fun refreshInstallPermissionState() {
        val current = _state.value
        if (current is InAppUpdateState.ReadyToInstall) {
            val stillNeeds = needsUnknownSourcesPermission()
            if (current.needsInstallPermission != stillNeeds) {
                _state.value = current.copy(needsInstallPermission = stillNeeds)
            }
        }
    }

    fun triggerInstall(apkFile: File) {
        if (needsUnknownSourcesPermission()) {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
            return
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(installIntent) }
    }

    private fun needsUnknownSourcesPermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
    }

    private fun apkFileFor(version: String): File {
        val safe = version.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val dir = File(context.cacheDir, "updates")
        return File(dir, "barra-alsalfah-$safe.apk")
    }

    private fun fetchReleaseManifest(): UpdateReleaseInfo {
        val bustUrl = "$VERSION_MANIFEST_URL?t=${System.currentTimeMillis()}"
        val connection = openFollowingRedirects(bustUrl)
        return try {
            if (connection.responseCode !in 200..299) {
                error("HTTP ${connection.responseCode}")
            }
            val raw = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(raw)
            val changelogArr = json.optJSONArray("changelog")
            val notes = buildList {
                if (changelogArr != null) {
                    for (i in 0 until changelogArr.length()) {
                        changelogArr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                    }
                }
            }
            UpdateReleaseInfo(
                version = json.optString("version", "v${BuildConfig.VERSION_NAME}"),
                versionCode = json.optInt("versionCode", BuildConfig.VERSION_CODE),
                releaseDate = json.optString("releaseDate", ""),
                sizeMb = json.optDouble("sizeMb", 45.0),
                apkUrl = json.optString("apkUrl", DEFAULT_APK_URL),
                pageUrl = json.optString("pageUrl", "https://k9rde.github.io/Play/"),
                changelog = notes,
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        repeat(5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) return conn
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects")
    }
}
