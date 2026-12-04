package com.example.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.Episode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "VietnameseTtsEngine"

data class SynthesizedVietnameseAudio(
    val file: File,
    val pitchSpeedBakedIn: Boolean
)

private data class VietnameseSpeechChunk(
    val text: String,
    val pauseAfterMs: Int
)

/**
 * Unlimited native Vietnamese (vi-VN) TTS engine:
 * 1. Primary: Synthesizes genuine native Vietnamese speech per clause/sentence over HTTPS
 *    (zero daily quota) and stitches decoded PCM + eerie pauses into a cached .wav file.
 *    Playback pitch & speed are applied live via MediaPlayer PlaybackParams.
 * 2. Offline fallback: Uses Android TextToSpeech ONLY if a genuine vi-VN voice is installed
 *    on the device—never falls back to an English voice for Vietnamese scripts.
 */
class DeviceTtsEngine(private val context: Context) {

    private val onlineSynthMutex = Mutex()
    private val offlineInitMutex = Mutex()
    private val offlineSynthMutex = Mutex()

    @Volatile
    private var offlineTts: TextToSpeech? = null

    @Volatile
    private var offlineViReady: Boolean? = null

    @Volatile
    private var previewPlayer: MediaPlayer? = null

    private val utteranceWaiters = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()

    private val persistentDir: File by lazy {
        File(context.filesDir, "unlimited_vi_tts_episodes").apply { mkdirs() }
    }

    suspend fun synthesizeEpisodeToFile(
        episode: Episode,
        speed: Float = episode.voiceSpeed,
        pitch: Float = episode.voicePitch
    ): Result<SynthesizedVietnameseAudio> = withContext(Dispatchers.IO) {
        val cleanedParagraphs = episode.paragraphs
            .map { prepareForVietnameseSpeech(it) }
            .filter { it.isNotBlank() }

        if (cleanedParagraphs.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Nội dung tập truyện trống."))
        }

        val combinedText = cleanedParagraphs.joinToString("\n\n")
        val onlineCacheKey = sha256Short("vi_net_${episode.id}_$combinedText")
        val cachedOnlineWav = File(persistentDir, "vi_net_$onlineCacheKey.wav")
        if (cachedOnlineWav.exists() && cachedOnlineWav.length() > 64L) {
            return@withContext Result.success(SynthesizedVietnameseAudio(cachedOnlineWav, pitchSpeedBakedIn = false))
        }
        val cachedOnlineMp3 = File(persistentDir, "vi_net_$onlineCacheKey.mp3")
        if (cachedOnlineMp3.exists() && cachedOnlineMp3.length() > 64L) {
            return@withContext Result.success(SynthesizedVietnameseAudio(cachedOnlineMp3, pitchSpeedBakedIn = false))
        }

        // Primary path: Genuine Vietnamese (tl=vi) speech with zero daily quota
        val onlineResult = onlineSynthMutex.withLock {
            if (cachedOnlineWav.exists() && cachedOnlineWav.length() > 64L) {
                return@withLock Result.success(SynthesizedVietnameseAudio(cachedOnlineWav, pitchSpeedBakedIn = false))
            }
            if (cachedOnlineMp3.exists() && cachedOnlineMp3.length() > 64L) {
                return@withLock Result.success(SynthesizedVietnameseAudio(cachedOnlineMp3, pitchSpeedBakedIn = false))
            }
            synthesizeViaOnlineVietnameseTts(
                paragraphs = cleanedParagraphs,
                targetWav = cachedOnlineWav,
                targetMp3Fallback = cachedOnlineMp3
            )
        }
        if (onlineResult.isSuccess) {
            return@withContext onlineResult
        }

        val onlineError = onlineResult.exceptionOrNull()
        Log.w(TAG, "Online Vietnamese TTS failed, checking strict vi-VN offline TTS", onlineError)

        // Strict Vietnamese offline fallback (never English!)
        val offlineResult = synthesizeViaStrictOfflineVietnameseTts(
            episodeId = episode.id,
            paragraphs = cleanedParagraphs,
            speed = speed,
            pitch = pitch
        )
        if (offlineResult.isSuccess) {
            return@withContext offlineResult
        }

        Result.failure(
            IllegalStateException(
                "Không thể tạo giọng đọc tiếng Việt không giới hạn. Vui lòng kiểm tra kết nối mạng hoặc cài đặt gói giọng nói Tiếng Việt (vi-VN) trên máy."
            )
        )
    }

    suspend fun speakPreview(
        text: String,
        speed: Float,
        pitch: Float,
        onFinished: () -> Unit,
        onError: (String) -> Unit
    ) {
        stopPreview()
        val cleaned = prepareForVietnameseSpeech(text)
        if (cleaned.isBlank()) {
            onError("Nhập một đoạn kịch bản trước khi nghe thử.")
            return
        }

        val sampleParagraphs = listOf(cleaned.take(260))
        val previewKey = sha256Short("preview_vi_${sampleParagraphs.first()}")
        val previewWav = File(context.cacheDir, "vi_preview_$previewKey.wav")
        val previewMp3 = File(context.cacheDir, "vi_preview_$previewKey.mp3")

        val synthResult = withContext(Dispatchers.IO) {
            if (previewWav.exists() && previewWav.length() > 64L) {
                Result.success(SynthesizedVietnameseAudio(previewWav, pitchSpeedBakedIn = false))
            } else if (previewMp3.exists() && previewMp3.length() > 64L) {
                Result.success(SynthesizedVietnameseAudio(previewMp3, pitchSpeedBakedIn = false))
            } else {
                val online = synthesizeViaOnlineVietnameseTts(sampleParagraphs, previewWav, previewMp3)
                if (online.isSuccess) {
                    online
                } else {
                    synthesizeViaStrictOfflineVietnameseTts(
                        episodeId = "preview",
                        paragraphs = sampleParagraphs,
                        speed = speed,
                        pitch = pitch
                    )
                }
            }
        }

        synthResult.onSuccess { audio ->
            withContext(Dispatchers.Main) {
                val player = runCatching {
                    MediaPlayer().apply {
                        setDataSource(audio.file.absolutePath)
                        prepare()
                        if (!audio.pitchSpeedBakedIn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            val params = playbackParams
                            params.speed = speed.coerceIn(0.6f, 1.5f)
                            params.pitch = pitch.coerceIn(0.5f, 1.3f)
                            playbackParams = params
                        }
                        setOnCompletionListener {
                            stopPreview()
                            onFinished()
                        }
                        start()
                    }
                }.getOrNull()

                if (player == null) {
                    onError("Không thể phát giọng đọc tiếng Việt thử nghiệm.")
                } else {
                    previewPlayer = player
                }
            }
        }.onFailure { err ->
            withContext(Dispatchers.Main) {
                onError(err.message ?: "Không thể tạo giọng đọc thử tiếng Việt.")
            }
        }
    }

    fun stopPreview() {
        runCatching {
            previewPlayer?.stop()
            previewPlayer?.release()
        }
        previewPlayer = null
    }

    fun invalidateCacheForEpisode(episodeId: String) {
        runCatching {
            persistentDir.listFiles()?.forEach { file ->
                if (file.name.contains(episodeId) ||
                    file.lastModified() < System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
                ) {
                    file.delete()
                }
            }
        }
        Log.d(TAG, "Cleaned cached Vietnamese TTS files for $episodeId")
    }

    fun release() {
        stopPreview()
        utteranceWaiters.values.forEach { it.cancel() }
        utteranceWaiters.clear()
        runCatching {
            offlineTts?.stop()
            offlineTts?.shutdown()
        }
        offlineTts = null
        offlineViReady = null
    }

    private fun synthesizeViaOnlineVietnameseTts(
        paragraphs: List<String>,
        targetWav: File,
        targetMp3Fallback: File
    ): Result<SynthesizedVietnameseAudio> {
        val chunks = splitVietnameseChunks(paragraphs, maxChars = 165)
        if (chunks.isEmpty()) {
            return Result.failure(IllegalArgumentException("Kịch bản trống."))
        }

        val pcmStream = ByteArrayOutputStream()
        val rawMp3Stream = ByteArrayOutputStream()
        var wavFormat: WavFormat? = null
        var pcmDecodeFailed = false

        for ((index, chunk) in chunks.withIndex()) {
            val mp3Bytes = fetchVietnameseMp3Chunk(chunk.text)
                ?: return Result.failure(
                    IllegalStateException("Lỗi tải âm thanh tiếng Việt ở đoạn ${index + 1}.")
                )

            val strippedMp3 = stripId3v2Header(mp3Bytes)
            rawMp3Stream.write(strippedMp3)

            if (!pcmDecodeFailed) {
                val decoded = decodeMp3BytesToPcm(mp3Bytes, index)
                if (decoded != null) {
                    if (wavFormat == null) {
                        wavFormat = decoded.format
                    }
                    pcmStream.write(decoded.pcmData)
                    if (index < chunks.lastIndex && chunk.pauseAfterMs > 0) {
                        pcmStream.write(buildSilenceBytes(wavFormat, chunk.pauseAfterMs))
                    }
                } else {
                    pcmDecodeFailed = true
                }
            }
        }

        val finalFormat = wavFormat
        val finalPcm = pcmStream.toByteArray()
        if (!pcmDecodeFailed && finalFormat != null && finalPcm.isNotEmpty()) {
            val wavBytes = wrapPcmAsWav(finalPcm, finalFormat)
            FileOutputStream(targetWav).use { it.write(wavBytes) }
            return Result.success(SynthesizedVietnameseAudio(targetWav, pitchSpeedBakedIn = false))
        }

        val rawMp3 = rawMp3Stream.toByteArray()
        if (rawMp3.isNotEmpty()) {
            FileOutputStream(targetMp3Fallback).use { it.write(rawMp3) }
            return Result.success(SynthesizedVietnameseAudio(targetMp3Fallback, pitchSpeedBakedIn = false))
        }

        return Result.failure(IllegalStateException("Không tạo được dữ liệu âm thanh tiếng Việt."))
    }

    private fun fetchVietnameseMp3Chunk(text: String): ByteArray? {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val endpoints = listOf(
            "https://translate.google.com/translate_tts?ie=UTF-8&tl=vi&client=tw-ob&q=$encoded",
            "https://translate.googleapis.com/translate_tts?ie=UTF-8&tl=vi&client=gtx&q=$encoded"
        )
        for (urlStr in endpoints) {
            val bytes = runCatching {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 12_000
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                    )
                    setRequestProperty("Accept", "audio/mpeg, audio/*;q=0.9")
                    setRequestProperty("Referer", "https://translate.google.com/")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val contentType = conn.contentType.orEmpty().lowercase()
                        if (contentType.contains("text/html")) {
                            null
                        } else {
                            conn.inputStream.use { it.readBytes() }.takeIf { it.size > 128 }
                        }
                    } else {
                        Log.w(TAG, "TTS HTTP ${conn.responseCode} from $urlStr")
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()

            if (bytes != null) return bytes
        }
        return null
    }

    private fun decodeMp3BytesToPcm(mp3Bytes: ByteArray, index: Int): ParsedWav? {
        val tempFile = File(context.cacheDir, "vi_dec_${index}_${UUID.randomUUID()}.mp3")
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            FileOutputStream(tempFile).use { it.write(mp3Bytes) }
            extractor.setDataSource(tempFile.absolutePath)

            var audioTrackIdx = -1
            var trackFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIdx = i
                    trackFormat = fmt
                    break
                }
            }
            if (audioTrackIdx < 0 || trackFormat == null) return null

            extractor.selectTrack(audioTrackIdx)
            val mime = trackFormat.getString(MediaFormat.KEY_MIME) ?: return null
            codec = MediaCodec.createDecoderByType(mime).apply {
                configure(trackFormat, null, null, 0)
                start()
            }

            var sampleRate = trackFormat.getIntegerSafe(MediaFormat.KEY_SAMPLE_RATE, 24_000)
            var channels = trackFormat.getIntegerSafe(MediaFormat.KEY_CHANNEL_COUNT, 1)
            val pcmOut = ByteArrayOutputStream()
            val bufferInfo = MediaCodec.BufferInfo()
            var sawInputEos = false
            var sawOutputEos = false
            var loopSafety = 0

            while (!sawOutputEos && loopSafety < 2000) {
                loopSafety++
                if (!sawInputEos) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        val sampleSize = if (inBuf != null) extractor.readSampleData(inBuf, 0) else -1
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            sawInputEos = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        sampleRate = outFmt.getIntegerSafe(MediaFormat.KEY_SAMPLE_RATE, sampleRate)
                        channels = outFmt.getIntegerSafe(MediaFormat.KEY_CHANNEL_COUNT, channels)
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && bufferInfo.size > 0) {
                            val chunk = ByteArray(bufferInfo.size)
                            outBuf.position(bufferInfo.offset)
                            outBuf.get(chunk)
                            pcmOut.write(chunk)
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            sawOutputEos = true
                        }
                    }
                }
            }

            val pcm = pcmOut.toByteArray()
            if (pcm.isEmpty()) null else ParsedWav(WavFormat(sampleRate, channels, 16), pcm)
        } catch (e: Exception) {
            Log.w(TAG, "MP3 PCM decode failed for chunk $index, will fall back to raw MP3", e)
            null
        } finally {
            runCatching { codec?.stop(); codec?.release() }
            runCatching { extractor.release() }
            runCatching { tempFile.delete() }
        }
    }

    private fun MediaFormat.getIntegerSafe(key: String, default: Int): Int {
        return try {
            if (containsKey(key)) getInteger(key) else default
        } catch (_: Exception) {
            default
        }
    }

    private fun stripId3v2Header(bytes: ByteArray): ByteArray {
        if (bytes.size >= 10 &&
            bytes[0] == 'I'.code.toByte() &&
            bytes[1] == 'D'.code.toByte() &&
            bytes[2] == '3'.code.toByte()
        ) {
            val size = ((bytes[6].toInt() and 0x7F) shl 21) or
                ((bytes[7].toInt() and 0x7F) shl 14) or
                ((bytes[8].toInt() and 0x7F) shl 7) or
                (bytes[9].toInt() and 0x7F)
            val offset = (10 + size).coerceAtMost(bytes.size)
            if (offset < bytes.size) {
                return bytes.copyOfRange(offset, bytes.size)
            }
        }
        return bytes
    }

    private suspend fun ensureStrictVietnameseOfflineTts(): TextToSpeech? = offlineInitMutex.withLock {
        val current = offlineTts
        if (current != null && offlineViReady == true) {
            return@withLock current
        }
        val ready = CompletableDeferred<Boolean>()
        withContext(Dispatchers.Main) {
            runCatching { offlineTts?.shutdown() }
            var engineRef: TextToSpeech? = null
            engineRef = TextToSpeech(context.applicationContext) { status ->
                var ok = false
                if (status == TextToSpeech.SUCCESS) {
                    val viLocale = Locale.forLanguageTag("vi-VN")
                    val langResult = engineRef?.setLanguage(viLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    // Strict check: NEVER allow non-Vietnamese (e.g., en-US) fallback
                    if (langResult == TextToSpeech.LANG_AVAILABLE ||
                        langResult == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                        langResult == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
                    ) {
                        ok = true
                        runCatching {
                            val viVoices = engineRef?.voices?.filter {
                                it.locale.language.equals("vi", ignoreCase = true)
                            }.orEmpty()
                            val preferred = viVoices.firstOrNull {
                                val name = it.name.lowercase()
                                "vi-vn-x-gft" in name || "male" in name || "vid" in name || "vie" in name
                            } ?: viVoices.firstOrNull()
                            if (preferred != null) {
                                engineRef?.voice = preferred
                            }
                        }
                    } else {
                        Log.w(TAG, "Offline Android TTS has no vi-VN voice (code=$langResult)")
                    }
                }
                offlineViReady = ok
                if (!ready.isCompleted) ready.complete(ok)
            }
            engineRef.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    if (utteranceId != null) utteranceWaiters.remove(utteranceId)?.complete(true)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId != null) utteranceWaiters.remove(utteranceId)?.complete(false)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId != null) utteranceWaiters.remove(utteranceId)?.complete(false)
                }
            })
            offlineTts = engineRef
        }
        val initialized = withTimeoutOrNull(8_000L) { ready.await() } ?: false
        if (initialized) offlineTts else null
    }

    private suspend fun synthesizeViaStrictOfflineVietnameseTts(
        episodeId: String,
        paragraphs: List<String>,
        speed: Float,
        pitch: Float
    ): Result<SynthesizedVietnameseAudio> = withContext(Dispatchers.IO) {
        val safeSpeed = speed.coerceIn(0.6f, 1.5f)
        val safePitch = pitch.coerceIn(0.5f, 1.3f)
        val cacheKey = sha256Short("vi_off_${episodeId}_${paragraphs.joinToString()}_${"%.2f".format(safeSpeed)}_${"%.2f".format(safePitch)}")
        val targetWav = File(persistentDir, "vi_off_$cacheKey.wav")
        if (targetWav.exists() && targetWav.length() > 64L) {
            return@withContext Result.success(SynthesizedVietnameseAudio(targetWav, pitchSpeedBakedIn = true))
        }

        val engine = ensureStrictVietnameseOfflineTts()
            ?: return@withContext Result.failure(
                IllegalStateException("Máy chưa cài đặt gói giọng đọc Tiếng Việt (vi-VN) ngoại tuyến.")
            )

        val chunks = splitVietnameseChunks(paragraphs, maxChars = 750)
        offlineSynthMutex.withLock {
            if (targetWav.exists() && targetWav.length() > 64L) {
                return@withLock Result.success(SynthesizedVietnameseAudio(targetWav, pitchSpeedBakedIn = true))
            }

            withContext(Dispatchers.Main) {
                engine.setSpeechRate(safeSpeed)
                engine.setPitch(safePitch)
            }

            val pcmStream = ByteArrayOutputStream()
            var wavFormat: WavFormat? = null

            for ((index, chunk) in chunks.withIndex()) {
                val tempFile = File(context.cacheDir, "tts_off_${UUID.randomUUID()}.wav")
                try {
                    val utteranceId = "ep_${UUID.randomUUID()}"
                    val waiter = CompletableDeferred<Boolean>()
                    utteranceWaiters[utteranceId] = waiter

                    val queued = withContext(Dispatchers.Main) {
                        engine.synthesizeToFile(chunk.text, Bundle(), tempFile, utteranceId)
                    }
                    if (queued != TextToSpeech.SUCCESS) {
                        utteranceWaiters.remove(utteranceId)
                        return@withLock Result.failure(
                            IllegalStateException("Không thể tạo giọng tiếng Việt ngoại tuyến.")
                        )
                    }

                    val completed = withTimeoutOrNull(30_000L) { waiter.await() } ?: false
                    utteranceWaiters.remove(utteranceId)
                    if (!completed || !tempFile.exists() || tempFile.length() <= 44L) {
                        return@withLock Result.failure(
                            IllegalStateException("Không xuất được âm thanh ngoại tuyến ở đoạn ${index + 1}.")
                        )
                    }

                    val parsed = extractPcmFromWav(tempFile.readBytes())
                    if (parsed != null) {
                        if (wavFormat == null) wavFormat = parsed.format
                        pcmStream.write(parsed.pcmData)
                        if (index < chunks.lastIndex && chunk.pauseAfterMs > 0) {
                            pcmStream.write(buildSilenceBytes(wavFormat, chunk.pauseAfterMs))
                        }
                    }
                } finally {
                    runCatching { tempFile.delete() }
                }
            }

            val finalFormat = wavFormat
            val finalPcm = pcmStream.toByteArray()
            if (finalFormat == null || finalPcm.isEmpty()) {
                return@withLock Result.failure(IllegalStateException("Không tạo được WAV tiếng Việt ngoại tuyến."))
            }

            FileOutputStream(targetWav).use { it.write(wrapPcmAsWav(finalPcm, finalFormat)) }
            Result.success(SynthesizedVietnameseAudio(targetWav, pitchSpeedBakedIn = true))
        }
    }

    private fun prepareForVietnameseSpeech(raw: String): String {
        return TtsProsodyParser.stripTags(raw)
            .replace(Regex("""\([^)]*\)"""), "")
            .replace("—", ", ")
            .replace(Regex("""[ \t]+"""), " ")
            .trim()
    }

    private fun splitVietnameseChunks(
        paragraphs: List<String>,
        maxChars: Int
    ): List<VietnameseSpeechChunk> {
        val out = mutableListOf<VietnameseSpeechChunk>()
        paragraphs.forEachIndexed { pIndex, rawParagraph ->
            val para = rawParagraph.trim()
            if (para.isEmpty()) return@forEachIndexed

            val sentenceParts = para.split(Regex("""(?<=\.\.\.|[.!?])"""))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            sentenceParts.forEachIndexed { sIndex, sentence ->
                val isLastSentenceInPara = sIndex == sentenceParts.lastIndex
                val pauseAfterSentence = when {
                    isLastSentenceInPara -> 680
                    sentence.endsWith("...") -> 520
                    else -> 220
                }
                if (sentence.length <= maxChars) {
                    out += VietnameseSpeechChunk(sentence, pauseAfterSentence)
                } else {
                    var remaining = sentence
                    while (remaining.length > maxChars) {
                        var cut = remaining.lastIndexOf(',', maxChars)
                        if (cut < maxChars / 3) cut = remaining.lastIndexOf(' ', maxChars)
                        if (cut <= 0) cut = maxChars
                        val slice = remaining.substring(0, (cut + 1).coerceAtMost(remaining.length)).trim()
                        if (slice.isNotEmpty()) {
                            out += VietnameseSpeechChunk(slice, pauseAfterMs = 90)
                        }
                        remaining = remaining.substring((cut + 1).coerceAtMost(remaining.length)).trim()
                    }
                    if (remaining.isNotEmpty()) {
                        out += VietnameseSpeechChunk(remaining, pauseAfterSentence)
                    }
                }
            }
            if (pIndex == paragraphs.lastIndex && out.isNotEmpty()) {
                val last = out.removeAt(out.lastIndex)
                out += last.copy(pauseAfterMs = 0)
            }
        }
        return out
    }

    private data class WavFormat(
        val sampleRate: Int,
        val channels: Int,
        val bitsPerSample: Int
    )

    private data class ParsedWav(
        val format: WavFormat,
        val pcmData: ByteArray
    )

    private fun extractPcmFromWav(bytes: ByteArray): ParsedWav? {
        if (bytes.size < 44) return null
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val riff = String(bytes, 0, 4, Charsets.US_ASCII)
        val wave = String(bytes, 8, 4, Charsets.US_ASCII)
        if (riff != "RIFF" || wave != "WAVE") return null

        var offset = 12
        var channels = 1
        var sampleRate = 22_050
        var bitsPerSample = 16

        while (offset + 8 <= bytes.size) {
            val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
            val chunkSize = buf.getInt(offset + 4).coerceAtLeast(0)
            val dataStart = offset + 8
            if (chunkId == "fmt " && dataStart + 16 <= bytes.size) {
                channels = buf.getShort(dataStart + 2).toInt().coerceAtLeast(1)
                sampleRate = buf.getInt(dataStart + 4).coerceAtLeast(8000)
                bitsPerSample = buf.getShort(dataStart + 14).toInt().coerceAtLeast(8)
            } else if (chunkId == "data") {
                val safeEnd = (dataStart + chunkSize).coerceAtMost(bytes.size)
                if (safeEnd > dataStart) {
                    return ParsedWav(
                        format = WavFormat(sampleRate, channels, bitsPerSample),
                        pcmData = bytes.copyOfRange(dataStart, safeEnd)
                    )
                }
            }
            offset = dataStart + chunkSize + (chunkSize % 2)
        }
        return null
    }

    private fun buildSilenceBytes(format: WavFormat, durationMs: Int): ByteArray {
        val bytesPerSample = (format.bitsPerSample / 8).coerceAtLeast(1)
        val frameSize = format.channels * bytesPerSample
        val totalFrames = ((format.sampleRate.toLong() * durationMs) / 1000L).toInt().coerceAtLeast(1)
        return ByteArray(totalFrames * frameSize)
    }

    private fun wrapPcmAsWav(pcm: ByteArray, format: WavFormat): ByteArray {
        val byteRate = format.sampleRate * format.channels * format.bitsPerSample / 8
        val blockAlign = format.channels * format.bitsPerSample / 8
        val dataSize = pcm.size
        val chunkSize = 36 + dataSize

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(chunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(format.channels.toShort())
            putInt(format.sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(format.bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        return header + pcm
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(10).joinToString("") { "%02x".format(it) }
    }
}
