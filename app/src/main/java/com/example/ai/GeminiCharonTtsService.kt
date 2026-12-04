package com.example.ai

import android.content.Context
import android.util.Log
import com.example.audio.ProsodySegment
import com.example.audio.TtsProsodyParser
import com.example.audio.VoiceMood
import com.example.model.Episode
import com.example.model.GeminiVoice
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.SpeechMetadata
import com.google.firebase.ai.type.TextPart
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "GeminiTtsService"
private const val PRIMARY_TTS_TIMEOUT_MS = 35_000L
private const val FALLBACK_TTS_TIMEOUT_MS = 45_000L
private const val PRIMARY_TTS_MODEL = "gemini-3.8-flash-tts"
private const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-lite-tts"

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val RETRY_DELAY_REGEX = Regex("""retry in (\d+)h(\d+)m""", RegexOption.IGNORE_CASE)
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

@OptIn(PublicPreviewAPI::class)
class GeminiCharonTtsService(private val context: Context) {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val inFlightJobs = ConcurrentHashMap<String, Deferred<Result<File>>>()
    private val modelCache = ConcurrentHashMap<Pair<String, String>, GenerativeModel>()

    private fun getOrCreateTtsModel(modelName: String, voice: GeminiVoice): GenerativeModel {
        return modelCache.computeIfAbsent(modelName to voice.apiName) {
            Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = modelName,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(
                        voice = Voice(voice.apiName),
                        languageCode = "vi-VN"
                    )
                }
            )
        }
    }

    // Store synthesized episode WAVs in filesDir so they persist across restarts and never re-spend quota.
    private val persistentAudioDir: File by lazy {
        File(context.filesDir, "gemini_tts_episodes").apply { mkdirs() }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    suspend fun synthesizeEpisodeToFile(
        episode: Episode,
        voice: GeminiVoice = episode.selectedVoice
    ): Result<File> = withContext(Dispatchers.IO) {
        val rawCombined = episode.paragraphs.joinToString("\n\n").trim()
        val cleanText = TtsProsodyParser.stripTags(rawCombined)
        if (cleanText.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Nội dung tập truyện trống."))
        }

        val cacheKey = sha256Short("${episode.id}_${voice.apiName}_$rawCombined")
        val cachedWav = File(persistentAudioDir, "gemini_${voice.apiName.lowercase()}_$cacheKey.wav")
        if (cachedWav.exists() && cachedWav.length() > 64L) {
            return@withContext Result.success(cachedWav)
        }
        val cachedMp3 = File(persistentAudioDir, "gemini_${voice.apiName.lowercase()}_$cacheKey.mp3")
        if (cachedMp3.exists() && cachedMp3.length() > 64L) {
            return@withContext Result.success(cachedMp3)
        }

        // Deduplicate concurrent requests for the exact same episode + voice so quota is never wasted.
        val deferred = inFlightJobs.computeIfAbsent(cacheKey) {
            serviceScope.async {
                try {
                    performSingleRequestSynthesis(
                        voice = voice,
                        paragraphs = episode.paragraphs,
                        fallbackPlainText = cleanText,
                        cachedWav = cachedWav,
                        cachedMp3 = cachedMp3
                    )
                } finally {
                    inFlightJobs.remove(cacheKey)
                }
            }
        }
        deferred.await()
    }

    suspend fun synthesizePreviewToFile(
        sampleText: String,
        voice: GeminiVoice
    ): Result<File> = withContext(Dispatchers.IO) {
        val cleaned = TtsProsodyParser.sanitizePureNarrationScript(sampleText)
            .take(360)
            .trim()
        if (cleaned.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Nhập kịch bản trước khi nghe thử giọng."))
        }
        val cacheKey = sha256Short("preview_${voice.apiName}_$cleaned")
        val cachedWav = File(context.cacheDir, "preview_${voice.apiName.lowercase()}_$cacheKey.wav")
        if (cachedWav.exists() && cachedWav.length() > 64L) {
            return@withContext Result.success(cachedWav)
        }
        val cachedMp3 = File(context.cacheDir, "preview_${voice.apiName.lowercase()}_$cacheKey.mp3")
        if (cachedMp3.exists() && cachedMp3.length() > 64L) {
            return@withContext Result.success(cachedMp3)
        }
        performSingleRequestSynthesis(
            voice = voice,
            paragraphs = listOf(cleaned),
            fallbackPlainText = cleaned,
            cachedWav = cachedWav,
            cachedMp3 = cachedMp3
        )
    }

    fun invalidateCacheForEpisode(episode: Episode) {
        val rawCombined = episode.paragraphs.joinToString("\n\n").trim()
        GeminiVoice.entries.forEach { v ->
            val cacheKey = sha256Short("${episode.id}_${v.apiName}_$rawCombined")
            runCatching {
                File(persistentAudioDir, "gemini_${v.apiName.lowercase()}_$cacheKey.wav").delete()
                File(persistentAudioDir, "gemini_${v.apiName.lowercase()}_$cacheKey.mp3").delete()
            }
        }
    }

    private suspend fun performSingleRequestSynthesis(
        voice: GeminiVoice,
        paragraphs: List<String>,
        fallbackPlainText: String,
        cachedWav: File,
        cachedMp3: File
    ): Result<File> {
        val ttsPromptContent = buildEpisodeTtsContent(paragraphs, fallbackPlainText)
        val primaryModel = getOrCreateTtsModel(PRIMARY_TTS_MODEL, voice)
        val fallbackModel = getOrCreateTtsModel(FALLBACK_TTS_MODEL, voice)

        return try {
            val response = try {
                withTimeout(PRIMARY_TTS_TIMEOUT_MS) {
                    primaryModel.generateContent(ttsPromptContent)
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary TTS ($PRIMARY_TTS_MODEL / ${voice.apiName}) timed out; falling back to $FALLBACK_TTS_MODEL", e)
                withTimeout(FALLBACK_TTS_TIMEOUT_MS) {
                    fallbackModel.generateContent(ttsPromptContent)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) {
                    throw e
                }
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary TTS ($PRIMARY_TTS_MODEL / ${voice.apiName}) hit transient error; falling back to $FALLBACK_TTS_MODEL", e)
                withTimeout(FALLBACK_TTS_TIMEOUT_MS) {
                    fallbackModel.generateContent(ttsPromptContent)
                }
            }

            val audioPart = response.inlineDataParts.firstOrNull {
                it.mimeType.startsWith("audio/", ignoreCase = true)
            } ?: response.inlineDataParts.firstOrNull()

            if (audioPart == null || audioPart.inlineData.isEmpty()) {
                return Result.failure(
                    IllegalStateException("Gemini TTS (${voice.displayName}) không trả về dữ liệu âm thanh.")
                )
            }

            val bytes = audioPart.inlineData
            val mime = audioPart.mimeType.lowercase()

            val targetFile = if (mime.contains("mpeg") || mime.contains("mp3")) {
                FileOutputStream(cachedMp3).use { it.write(bytes) }
                cachedMp3
            } else {
                val wavBytes = ensureWavContainer(bytes, mime)
                FileOutputStream(cachedWav).use { it.write(wavBytes) }
                cachedWav
            }

            Result.success(targetFile)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini TTS (${voice.apiName}) synthesis timed out after fallback", e)
            Result.failure(Exception("Quá thời gian tạo giọng ${voice.displayName}. Vui lòng thử lại."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini TTS (${voice.apiName}) synthesis failed", e)
            Result.failure(Exception(formatUserFriendlyTtsError(e, voice)))
        }
    }

    private fun formatUserFriendlyTtsError(e: Exception, voice: GeminiVoice): String {
        val raw = e.message.orEmpty()
        val lower = raw.lowercase()
        val isQuota = e is QuotaExceededException ||
            "quota" in lower ||
            "resource_exhausted" in lower ||
            "resource exhausted" in lower ||
            "rate limit" in lower ||
            "429" in lower

        if (isQuota) {
            val retryMatch = RETRY_DELAY_REGEX.find(raw)
            val retryText = if (retryMatch != null) {
                val hours = retryMatch.groupValues[1]
                val mins = retryMatch.groupValues[2]
                " khoảng $hours giờ $mins phút"
            } else {
                ""
            }
            return "Đã hết lượt tạo giọng ${voice.displayName} miễn phí hôm nay. Thử lại sau$retryText hoặc tải file âm thanh (.mp3/.wav)."
        }

        if ("app check" in lower || "403" in lower) {
            return "Lỗi xác thực Firebase App Check (403). Vui lòng kiểm tra lại cấu hình."
        }

        return e.localizedMessage?.take(220) ?: "Không thể kết nối Gemini TTS (${voice.displayName})."
    }

    private fun buildEpisodeTtsContent(paragraphs: List<String>, fallbackPlainText: String): Content {
        val groupedTurns = mutableListOf<Pair<VoiceMood, StringBuilder>>()
        var currentMood = VoiceMood.CALM

        paragraphs.forEachIndexed { idx, rawParagraph ->
            val segments = TtsProsodyParser.parseParagraph(rawParagraph, initialMood = currentMood)
            for (segment in segments) {
                when (segment) {
                    is ProsodySegment.Speak -> {
                        currentMood = segment.mood
                        val textPart = segment.text.trim()
                        if (textPart.isNotEmpty()) {
                            val lastTurn = groupedTurns.lastOrNull()
                            if (lastTurn != null && lastTurn.first == currentMood) {
                                lastTurn.second.append(' ').append(textPart)
                            } else {
                                groupedTurns.add(currentMood to StringBuilder(textPart))
                            }
                        }
                    }

                    is ProsodySegment.Pause -> {
                        val pauseTag = if (segment.durationSeconds >= 0.7f) "<long pause>" else "<short pause>"
                        val lastTurn = groupedTurns.lastOrNull()
                        if (lastTurn != null) {
                            lastTurn.second.append(' ').append(pauseTag)
                        }
                    }
                }
            }
            if (idx < paragraphs.lastIndex) {
                groupedTurns.lastOrNull()?.second?.append(" <long pause>")
            }
        }

        val validTurns = groupedTurns
            .map { (mood, sb) -> mood to sb.toString().trim() }
            .filter { (_, text) -> text.isNotEmpty() }

        if (validTurns.isEmpty()) {
            return Content(parts = listOf(TextPart(fallbackPlainText)))
        }

        return Content(
            parts = validTurns.map { (mood, text) ->
                TextPart(text, SpeechMetadata(style = mood.ttsStyle))
            }
        )
    }

    private fun ensureWavContainer(rawBytes: ByteArray, mimeType: String): ByteArray {
        val hasRiffHeader = rawBytes.size >= 12 &&
            rawBytes[0] == 'R'.code.toByte() &&
            rawBytes[1] == 'I'.code.toByte() &&
            rawBytes[2] == 'F'.code.toByte() &&
            rawBytes[3] == 'F'.code.toByte()
        if (hasRiffHeader) {
            return rawBytes
        }

        val rateMatch = Regex("""rate=(\d+)""").find(mimeType)
        val sampleRate = rateMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24_000
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = rawBytes.size
        val chunkSize = 36 + dataSize

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(chunkSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        return header + rawBytes
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(10).joinToString("") { "%02x".format(it) }
    }
}
