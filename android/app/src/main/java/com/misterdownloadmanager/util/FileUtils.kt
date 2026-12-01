package com.misterdownloadmanager.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

object FileUtils {

    private val VIDEO_EXTENSIONS = setOf(
        "mp4", "mkv", "webm", "avi", "mov", "3gp", "flv", "wmv", "m4v"
    )

    fun resolvePathFromUri(uri: Uri): String? {
        val path = uri.path ?: return null
        return if (path.contains(":")) {
            val split = path.substringAfterLast(":")
            File(Environment.getExternalStorageDirectory(), split).absolutePath
        } else {
            path
        }
    }

    fun isVideoFile(filePath: String?): Boolean {
        if (filePath == null) return false
        val ext = filePath.substringAfterLast('.', "").lowercase()
        if (ext in VIDEO_EXTENSIONS) return true
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
        return mime?.startsWith("video/") == true
    }

    fun getMimeType(filePath: String): String {
        val ext = filePath.substringAfterLast('.', "").lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }

    fun getDefaultDownloadDir(): File {
        val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val mdmDir = File(publicDir, "Mister Download Manager")
        if (!mdmDir.exists()) {
            mdmDir.mkdirs()
        }
        return mdmDir
    }

    fun getUniqueDestination(baseDir: File, desiredFileName: String): File {
        var candidate = File(baseDir, desiredFileName)
        if (!candidate.exists()) {
            return candidate
        }

        val nameWithoutExt = desiredFileName.substringBeforeLast('.')
        val ext = if (desiredFileName.contains('.')) ".${desiredFileName.substringAfterLast('.')}" else ""

        var counter = 1
        while (candidate.exists()) {
            candidate = File(baseDir, "$nameWithoutExt ($counter)$ext")
            counter++
        }
        return candidate
    }

    fun sanitizeFileName(name: String): String {
        val cleaned = name.replace(Regex("[/\\\\:*?\"<>|]"), "_")
            .replace("..", "")
            .trim()
        val withoutLeadingDots = cleaned.trimStart('.')
        return if (withoutLeadingDots.isNotBlank()) withoutLeadingDots else "download.bin"
    }

    private val URL_REGEX = Regex("https?://[^\\s\"'<>]+", RegexOption.IGNORE_CASE)

    fun extractFirstUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val match = URL_REGEX.find(text)
        return match?.value?.trimEnd('.', ',', ')', ']', ';')
    }

    /**
     * Shortens and formats a URL for user-facing previews in notifications or banners:
     * - Preserves scheme, domain/host, and first meaningful path segment.
     * - Strips tracking queries and long token strings.
     * - Uses an ellipsis if length exceeds maxPreviewLength.
     */
    fun formatShortUrlPreview(url: String, maxLength: Int = 45): String {
        return try {
            val uri = Uri.parse(url)
            val host = uri.host ?: ""
            val path = uri.path ?: ""
            if (host.isEmpty()) {
                return if (url.length > maxLength) url.take(maxLength - 3) + "..." else url
            }
            val cleanBase = if (path.isEmpty() || path == "/") host else "$host$path"
            if (cleanBase.length <= maxLength) {
                cleanBase
            } else {
                val headLen = maxLength - 12
                cleanBase.take(headLen) + "..." + cleanBase.takeLast(9)
            }
        } catch (_: Exception) {
            if (url.length > maxLength) url.take(maxLength - 3) + "..." else url
        }
    }

    fun extractFileNameFromUrl(url: String): String {
        return try {
            val cleanUrl = url.substringBefore('?').substringBefore('#')
            val rawName = cleanUrl.substringAfterLast('/')
            val decoded = URLDecoder.decode(rawName, StandardCharsets.UTF_8.name())
            if (decoded.isNotBlank() && decoded.contains('.')) {
                return sanitizeFileName(decoded)
            }

            // Check query parameters for possible filename or title (e.g. ?filename=... or ?title=... or ?file=...)
            val uri = Uri.parse(url)
            val queryFileName = uri.getQueryParameter("filename")
                ?: uri.getQueryParameter("file")
                ?: uri.getQueryParameter("title")
                ?: uri.getQueryParameter("name")

            if (!queryFileName.isNullOrBlank()) {
                val decodedQuery = URLDecoder.decode(queryFileName, StandardCharsets.UTF_8.name())
                if (decodedQuery.isNotBlank()) {
                    return sanitizeFileName(decodedQuery)
                }
            }

            if (decoded.isNotBlank() && decoded.contains('.')) {
                return sanitizeFileName(decoded)
            }
            "download.bin"
        } catch (_: Exception) {
            "download.bin"
        }
    }

    /**
     * Checks whether a downloaded file with a video/audio extension actually contains HTML
     * (for example, a webpage saved accidentally as .mp4) or is empty.
     */
    fun isLikelyHtmlDocument(file: File): Boolean {
        if (!file.exists() || file.length() == 0L) return false
        return try {
            val buffer = ByteArray(512)
            val bytesRead = FileInputStream(file).use { it.read(buffer) }
            if (bytesRead <= 0) return false
            val head = String(buffer, 0, bytesRead, StandardCharsets.UTF_8).trimStart().lowercase()
            head.startsWith("<!doctype html") ||
                head.startsWith("<html") ||
                head.startsWith("<head") ||
                head.startsWith("<?xml") && head.contains("<html")
        } catch (_: Exception) {
            false
        }
    }

    fun scanMediaFile(context: Context, filePath: String) {
        try {
            val file = File(filePath)
            if (file.exists()) {
                MediaScannerConnection.scanFile(
                    context.applicationContext,
                    arrayOf(file.absolutePath),
                    arrayOf(getMimeType(filePath)),
                    null
                )
            }
        } catch (_: Exception) {
            // Best-effort indexing
        }
    }

    fun openFileOrFolder(context: Context, filePath: String): Result<Unit> {
        return openFile(context, filePath)
    }

    fun openFile(context: Context, filePath: String): Result<Unit> {
        return try {
            val file = File(filePath)
            if (!file.exists()) {
                return Result.failure(IllegalStateException("File does not exist on storage: $filePath"))
            }
            if (file.length() == 0L) {
                return Result.failure(IllegalStateException("Downloaded file is empty (0 bytes)."))
            }
            if (isVideoFile(filePath) && isLikelyHtmlDocument(file)) {
                return Result.failure(
                    IllegalStateException(
                        "This file is a web page (HTML), not a playable video. Use a direct video file URL (.mp4, .mkv, .webm)."
                    )
                )
            }

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val mimeType = getMimeType(filePath)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                clipData = ClipData.newRawUri("", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                Result.success(Unit)
            } else {
                val chooser = Intent.createChooser(intent, "Open with...").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(chooser)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatFileSize(bytes: Long): String {
        val mb = bytes.toDouble() / 1_000_000.0
        return String.format(java.util.Locale.US, "%.2f MB", mb)
    }

    /**
     * Format storage capacity strictly in GB: bytes / 1,000,000,000.0
     */
    fun formatStorageGb(bytes: Long): String {
        val gb = bytes.toDouble() / 1_000_000_000.0
        return String.format(java.util.Locale.US, "%.2f GB", gb)
    }

    fun formatSpeed(bytesPerSec: Long): String {
        val mbPerSec = bytesPerSec.toDouble() / 1_000_000.0
        return String.format(java.util.Locale.US, "%.2f MB/s", mbPerSec)
    }

    fun formatDuration(seconds: Long): String {
        val s = seconds.coerceAtLeast(0)
        val hrs = s / 3600
        val mins = (s % 3600) / 60
        val secs = s % 60
        return if (hrs > 0) {
            String.format("%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format("%02d:%02d", mins, secs)
        }
    }
}

