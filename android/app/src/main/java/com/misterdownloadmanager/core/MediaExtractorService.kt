package com.misterdownloadmanager.core

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.misterdownloadmanager.BuildConfig
import com.misterdownloadmanager.domain.model.DownloadState
import com.misterdownloadmanager.domain.model.DownloadTask
import com.misterdownloadmanager.domain.model.FormatChoice
import com.misterdownloadmanager.domain.model.VideoMetadata
import com.misterdownloadmanager.util.FileUtils
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Real media stream extractor & downloader powered by yt-dlp + FFmpeg (youtubedl-android).
 *
 * - In the `full` flavor (GitHub / Direct APK): supports YouTube, Facebook, Instagram, TikTok,
 *   X/Twitter, Vimeo, Dailymotion, and 1,000+ sites with real resolution selection and FFmpeg muxing.
 * - In the `play` flavor (Google Play AAB): blocks YouTube hosts to stay strictly compliant with
 *   Google Play policies while keeping direct downloads and non-YouTube extraction functional.
 */
object MediaExtractorService {

    private const val TAG = "MediaExtractorService"
    const val YTDLP_FORMAT_PREFIX = "ytdlp:"
    private const val EXTRACTED_ID_START = 1_000_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initDeferred = CompletableDeferred<Boolean>()
    private val nextId = AtomicLong(EXTRACTED_ID_START)
    private val gson = Gson()

    private val _downloads = MutableStateFlow<List<DownloadTask>>(emptyList())
    val downloads: StateFlow<List<DownloadTask>> = _downloads.asStateFlow()

    private val activeProcesses = ConcurrentHashMap<Long, String>()
    private var persistenceFile: File? = null
    private var appContext: Context? = null

    private val YOUTUBE_HOSTS = setOf(
        "youtube.com",
        "youtu.be",
        "youtube-nocookie.com",
        "googlevideo.com"
    )

    private val PROGRESS_SIZE_REGEX = Regex(
        """of\s+~?([\d.]+)\s*(KiB|MiB|GiB|KB|MB|GB|B)""",
        RegexOption.IGNORE_CASE
    )
    private val PROGRESS_SPEED_REGEX = Regex(
        """at\s+([\d.]+)\s*(KiB|MiB|GiB|KB|MB|GB|B)/s""",
        RegexOption.IGNORE_CASE
    )

    fun initAsync(context: Context) {
        val app = context.applicationContext
        appContext = app
        persistenceFile = File(File(app.filesDir, "mdm_state").apply { mkdirs() }, "extracted_downloads.json")
        restorePersistedDownloads()

        scope.launch {
            try {
                YoutubeDL.getInstance().init(app)
                try {
                    FFmpeg.getInstance().init(app)
                } catch (e: Throwable) {
                    Log.w(TAG, "FFmpeg initialization warning: ${e.message}")
                }
                initDeferred.complete(true)
                Log.i(TAG, "YoutubeDL & FFmpeg initialized (${BuildConfig.EDITION_NAME})")
            } catch (e: Throwable) {
                Log.e(TAG, "Failed to initialize YoutubeDL: ${e.message}", e)
                initDeferred.complete(false)
            }
        }
    }

    fun isYouTubeUrl(url: String): Boolean {
        return try {
            val host = (Uri.parse(url).host ?: return false).lowercase().removePrefix("www.")
            YOUTUBE_HOSTS.any { host == it || host.endsWith(".$it") }
        } catch (_: Exception) {
            false
        }
    }

    fun isBlockedByEdition(url: String): Boolean {
        return !BuildConfig.ALLOW_YOUTUBE && isYouTubeUrl(url)
    }

    fun isExtractedDownloadId(id: Long): Boolean = id >= EXTRACTED_ID_START

    /**
     * Inspects a URL:
     * 1. Enforces Google Play edition YouTube restriction if active.
     * 2. Tries fast Rust direct-file probe first (for direct .mp4/.zip/.pdf/etc.).
     * 3. Falls back to real yt-dlp extraction for YouTube (full), Facebook, TikTok, Instagram, X, Vimeo, etc.
     */
    suspend fun extractMetadata(url: String): VideoMetadata? = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return@withContext null
        }

        // Enforce Google Play edition policy
        if (isBlockedByEdition(trimmed)) {
            return@withContext VideoMetadata(
                url = trimmed,
                title = "YouTube",
                videoId = null,
                uploader = null,
                durationSecs = null,
                thumbnailUrl = null,
                formats = emptyList(),
                isDirectFile = false
            )
        }

        // 1. Fast path: Rust direct HTTP/HTML5 media probe
        val rustMeta = MdmNativeBridge.extractVideoMetadata(trimmed)
        if (rustMeta != null && rustMeta.isDirectFile) {
            return@withContext rustMeta
        }

        // 2. Real video site extraction via yt-dlp (YouTube in full, Facebook, Instagram, TikTok, X, Vimeo, etc.)
        val ready = initDeferred.await()
        if (!ready) {
            return@withContext rustMeta
        }

        try {
            val request = YoutubeDLRequest(trimmed).apply {
                addOption("--no-playlist")
                addOption("--no-warnings")
            }
            val info = YoutubeDL.getInstance().getInfo(request)
            val title = info.title?.takeIf { it.isNotBlank() }
                ?: rustMeta?.title
                ?: "Video"

            val rawFormats = info.formats.orEmpty()
            val maxHeight = rawFormats
                .mapNotNull { f -> if (f.height > 0) f.height else null }
                .maxOrNull() ?: 1080

            val choices = mutableListOf<FormatChoice>()

            fun addVideoChoice(height: Int, label: String) {
                val matching = rawFormats
                    .filter { it.height in (height - 120)..(height + 60) }
                    .maxByOrNull { it.fileSize }
                val approxSize = matching?.fileSize?.takeIf { it > 0 }
                    ?: matching?.fileSizeApproximate?.takeIf { it > 0 }
                val selector =
                    "bv*[height<=$height][ext=mp4]+ba[ext=m4a]/b[height<=$height][ext=mp4]/bv*[height<=$height]+ba/b[height<=$height]/best"
                choices.add(
                    FormatChoice(
                        id = "${YTDLP_FORMAT_PREFIX}video:$selector",
                        label = label,
                        ext = "mp4",
                        resolution = "${height}p",
                        width = null,
                        height = height,
                        videoCodec = "MP4",
                        audioCodec = "AAC",
                        isVideo = true,
                        isAudio = true,
                        sizeBytes = approxSize,
                        bitrateKbps = null,
                        fps = null,
                        downloadUrl = trimmed
                    )
                )
            }

            if (maxHeight >= 1080) addVideoChoice(1080, "1080p Full HD (MP4)")
            if (maxHeight >= 720) addVideoChoice(720, "720p HD (MP4)")
            if (maxHeight >= 480) addVideoChoice(480, "480p SD (MP4)")
            if (maxHeight >= 360 || choices.isEmpty()) addVideoChoice(360, "360p Standard (MP4)")

            // Always offer a Best Available automatic choice if none matched standard tiers
            if (choices.isEmpty()) {
                choices.add(
                    FormatChoice(
                        id = "${YTDLP_FORMAT_PREFIX}video:bv*[ext=mp4]+ba[ext=m4a]/b[ext=mp4]/bv*+ba/best",
                        label = "Best Quality (MP4)",
                        ext = "mp4",
                        resolution = null,
                        width = null,
                        height = null,
                        videoCodec = "MP4",
                        audioCodec = "AAC",
                        isVideo = true,
                        isAudio = true,
                        sizeBytes = null,
                        bitrateKbps = null,
                        fps = null,
                        downloadUrl = trimmed
                    )
                )
            }

            // Audio-only options (extracted via FFmpeg)
            choices.add(
                FormatChoice(
                    id = "${YTDLP_FORMAT_PREFIX}audio:m4a",
                    label = "Audio Only (M4A)",
                    ext = "m4a",
                    resolution = null,
                    width = null,
                    height = null,
                    videoCodec = null,
                    audioCodec = "AAC",
                    isVideo = false,
                    isAudio = true,
                    sizeBytes = null,
                    bitrateKbps = null,
                    fps = null,
                    downloadUrl = trimmed
                )
            )
            choices.add(
                FormatChoice(
                    id = "${YTDLP_FORMAT_PREFIX}audio:mp3",
                    label = "Audio Only (MP3)",
                    ext = "mp3",
                    resolution = null,
                    width = null,
                    height = null,
                    videoCodec = null,
                    audioCodec = "MP3",
                    isVideo = false,
                    isAudio = true,
                    sizeBytes = null,
                    bitrateKbps = null,
                    fps = null,
                    downloadUrl = trimmed
                )
            )

            VideoMetadata(
                url = trimmed,
                title = title,
                videoId = info.id,
                uploader = info.uploader,
                durationSecs = info.duration.takeIf { it > 0 }?.toDouble(),
                thumbnailUrl = info.thumbnail,
                formats = choices,
                isDirectFile = true
            )
        } catch (e: Throwable) {
            Log.w(TAG, "yt-dlp getInfo failed for $trimmed: ${e.message}")
            rustMeta
        }
    }

    /**
     * Starts an extracted video/audio download using yt-dlp + FFmpeg and streams live progress
     * into [downloads] so it renders seamlessly in Dashboard and DownloadsScreen.
     */
    fun startDownload(
        url: String,
        destPath: String,
        formatToken: String,
        onComplete: ((String) -> Unit)? = null
    ): Result<Long> {
        if (isBlockedByEdition(url)) {
            return Result.failure(
                IllegalStateException("YouTube downloads are disabled in the Google Play edition.")
            )
        }

        val id = nextId.getAndIncrement()
        val processId = "mdm_ytdlp_$id"
        val destFile = File(destPath)
        destFile.parentFile?.mkdirs()

        val initialTask = DownloadTask(
            id = id,
            url = url,
            filePath = destFile.absolutePath,
            state = DownloadState.PROBING,
            totalBytes = null,
            downloadedBytes = 0L,
            speedBytesPerSec = null,
            error = null,
            isResumable = false
        )
        upsertTask(initialTask)
        activeProcesses[id] = processId

        scope.launch {
            val ready = initDeferred.await()
            if (!ready) {
                updateTask(id) {
                    it.copy(
                        state = DownloadState.FAILED,
                        speedBytesPerSec = null,
                        error = "Media extractor failed to initialize."
                    )
                }
                activeProcesses.remove(id)
                persistDownloads()
                return@launch
            }

            try {
                val payload = formatToken.removePrefix(YTDLP_FORMAT_PREFIX)
                val isAudioOnly = payload.startsWith("audio:")
                val baseNoExt = destFile.absolutePath.substringBeforeLast('.')

                val request = YoutubeDLRequest(url).apply {
                    addOption("--no-playlist")
                    addOption("--no-mtime")
                    addOption("--newline")
                    if (isAudioOnly) {
                        val audioExt = payload.removePrefix("audio:").ifBlank { "m4a" }
                        addOption("-f", "bestaudio/best")
                        addOption("-x")
                        addOption("--audio-format", audioExt)
                        addOption("--audio-quality", "0")
                        addOption("-o", "$baseNoExt.%(ext)s")
                    } else {
                        val selector = payload.removePrefix("video:")
                            .ifBlank { "bv*[ext=mp4]+ba[ext=m4a]/b[ext=mp4]/bv*+ba/best" }
                        addOption("-f", selector)
                        addOption("--merge-output-format", "mp4")
                        addOption("--remux-video", "mp4")
                        addOption("-o", "$baseNoExt.%(ext)s")
                    }
                }

                updateTask(id) { it.copy(state = DownloadState.DOWNLOADING) }

                YoutubeDL.getInstance().execute(request, processId) { progress, _, line ->
                    val current = _downloads.value.find { it.id == id } ?: return@execute
                    if (current.state == DownloadState.CANCELLED) return@execute

                    val parsedTotal = parseBytes(PROGRESS_SIZE_REGEX, line) ?: current.totalBytes
                    val parsedSpeed = parseBytes(PROGRESS_SPEED_REGEX, line) ?: current.speedBytesPerSec
                    val pct = progress.coerceIn(0f, 100f)
                    val downloaded = if (parsedTotal != null && parsedTotal > 0 && pct >= 0f) {
                        ((parsedTotal.toDouble() * pct.toDouble()) / 100.0).toLong()
                    } else {
                        current.downloadedBytes
                    }

                    val nextState = if (line.contains("[Merger]", ignoreCase = true) ||
                        line.contains("[ExtractAudio]", ignoreCase = true) ||
                        line.contains("[VideoRemuxer]", ignoreCase = true)
                    ) {
                        DownloadState.COMPLETING
                    } else {
                        DownloadState.DOWNLOADING
                    }

                    updateTask(id) {
                        it.copy(
                            state = nextState,
                            totalBytes = parsedTotal,
                            downloadedBytes = downloaded,
                            speedBytesPerSec = if (nextState == DownloadState.DOWNLOADING) parsedSpeed else null
                        )
                    }
                }

                // Locate final muxed output file (exact path or sibling with expected ext)
                val finalFile = resolveFinalOutputFile(destFile, baseNoExt, isAudioOnly, payload)
                if (finalFile != null && finalFile.exists() && finalFile.length() > 0L) {
                    val finalSize = finalFile.length()
                    updateTask(id) {
                        it.copy(
                            filePath = finalFile.absolutePath,
                            state = DownloadState.DONE,
                            totalBytes = finalSize,
                            downloadedBytes = finalSize,
                            speedBytesPerSec = null,
                            error = null
                        )
                    }
                    appContext?.let { ctx -> FileUtils.scanMediaFile(ctx, finalFile.absolutePath) }
                    onComplete?.invoke(finalFile.absolutePath)
                } else {
                    val cur = _downloads.value.find { it.id == id }
                    if (cur?.state != DownloadState.CANCELLED) {
                        updateTask(id) {
                            it.copy(
                                state = DownloadState.FAILED,
                                speedBytesPerSec = null,
                                error = "Download finished but output media file was not found."
                            )
                        }
                    }
                }
            } catch (e: Throwable) {
                val cur = _downloads.value.find { it.id == id }
                if (cur?.state != DownloadState.CANCELLED) {
                    Log.e(TAG, "yt-dlp execution failed for $url: ${e.message}", e)
                    updateTask(id) {
                        it.copy(
                            state = DownloadState.FAILED,
                            speedBytesPerSec = null,
                            error = e.localizedMessage?.take(240) ?: "Video extraction failed"
                        )
                    }
                }
            } finally {
                activeProcesses.remove(id)
                persistDownloads()
            }
        }

        return Result.success(id)
    }

    fun cancelDownload(id: Long): Boolean {
        val pid = activeProcesses.remove(id)
        if (pid != null) {
            try {
                YoutubeDL.getInstance().destroyProcessById(pid)
            } catch (_: Throwable) {}
        }
        val exists = _downloads.value.any { it.id == id }
        if (exists) {
            updateTask(id) {
                it.copy(state = DownloadState.CANCELLED, speedBytesPerSec = null)
            }
            persistDownloads()
        }
        return exists
    }

    fun removeDownload(id: Long, deleteFileFromDisk: Boolean): Boolean {
        cancelDownload(id)
        val task = _downloads.value.find { it.id == id } ?: return false
        if (deleteFileFromDisk) {
            task.filePath?.let { path ->
                try {
                    val f = File(path)
                    if (f.exists()) f.delete()
                } catch (_: Throwable) {}
            }
        }
        _downloads.value = _downloads.value.filterNot { it.id == id }
        persistDownloads()
        return true
    }

    private fun resolveFinalOutputFile(
        destFile: File,
        baseNoExt: String,
        isAudioOnly: Boolean,
        payload: String
    ): File? {
        if (destFile.exists() && destFile.length() > 0L) return destFile
        val expectedExts = if (isAudioOnly) {
            listOf(payload.removePrefix("audio:"), "m4a", "mp3", "opus", "webm")
        } else {
            listOf("mp4", "mkv", "webm", "mov")
        }
        for (ext in expectedExts.distinct()) {
            val candidate = File("$baseNoExt.$ext")
            if (candidate.exists() && candidate.length() > 0L) return candidate
        }
        return null
    }

    private fun parseBytes(regex: Regex, line: String): Long? {
        val match = regex.find(line) ?: return null
        val value = match.groupValues.getOrNull(1)?.toDoubleOrNull() ?: return null
        val unit = match.groupValues.getOrNull(2)?.lowercase() ?: return null
        val multiplier = when (unit) {
            "b" -> 1.0
            "kb" -> 1_000.0
            "kib" -> 1024.0
            "mb" -> 1_000_000.0
            "mib" -> 1024.0 * 1024.0
            "gb" -> 1_000_000_000.0
            "gib" -> 1024.0 * 1024.0 * 1024.0
            else -> return null
        }
        return (value * multiplier).toLong()
    }

    private fun upsertTask(task: DownloadTask) {
        val list = _downloads.value.toMutableList()
        val idx = list.indexOfFirst { it.id == task.id }
        if (idx >= 0) list[idx] = task else list.add(0, task)
        _downloads.value = list
    }

    private fun updateTask(id: Long, transform: (DownloadTask) -> DownloadTask) {
        _downloads.value = _downloads.value.map { if (it.id == id) transform(it) else it }
    }

    private fun persistDownloads() {
        val file = persistenceFile ?: return
        try {
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(gson.toJson(_downloads.value))
            tmp.renameTo(file)
        } catch (_: Throwable) {}
    }

    private fun restorePersistedDownloads() {
        val file = persistenceFile ?: return
        if (!file.exists()) return
        try {
            val type = object : TypeToken<List<DownloadTask>>() {}.type
            val restored: List<DownloadTask> = gson.fromJson(file.readText(), type) ?: emptyList()
            val cleaned = restored.map { task ->
                if (task.state == DownloadState.DOWNLOADING ||
                    task.state == DownloadState.PROBING ||
                    task.state == DownloadState.COMPLETING
                ) {
                    task.copy(
                        state = DownloadState.FAILED,
                        speedBytesPerSec = null,
                        error = "Interrupted when app closed"
                    )
                } else {
                    task
                }
            }
            val maxId = cleaned.maxOfOrNull { it.id } ?: (EXTRACTED_ID_START - 1)
            if (maxId >= nextId.get()) {
                nextId.set(maxId + 1)
            }
            _downloads.value = cleaned
        } catch (_: Throwable) {}
    }
}
