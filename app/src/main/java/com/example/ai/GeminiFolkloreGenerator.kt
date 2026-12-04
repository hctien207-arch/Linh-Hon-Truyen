package com.example.ai

import android.util.Log
import com.example.audio.TtsProsodyParser
import com.example.model.StoryCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiFolkloreGen"
private const val PRIMARY_TIMEOUT_MS = 65_000L
private const val FALLBACK_TIMEOUT_MS = 75_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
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

data class GeneratedEpisodeDraft(
    val number: Int,
    val title: String,
    val scriptText: String
)

data class GeneratedStoryDraft(
    val title: String,
    val subtitle: String,
    val category: StoryCategory,
    val synopsis: String,
    val tags: List<String>,
    val episodes: List<GeneratedEpisodeDraft>
)

sealed interface AiScriptUiState {
    data object Idle : AiScriptUiState
    data object Loading : AiScriptUiState
    data class Streaming(val text: String) : AiScriptUiState
    data class Success(val text: String) : AiScriptUiState
    data class Error(val message: String) : AiScriptUiState
}

sealed interface MultiEpisodeAiUiState {
    data object Idle : MultiEpisodeAiUiState
    data object Loading : MultiEpisodeAiUiState
    data class Streaming(val progressHint: String) : MultiEpisodeAiUiState
    data class Success(val draft: GeneratedStoryDraft) : MultiEpisodeAiUiState
    data class Error(val message: String) : MultiEpisodeAiUiState
}

class GeminiFolkloreGenerator {

    private val narratorSystemInstruction = content {
        text(
            """
            Bạn là bậc thầy viết kịch bản truyện Audio tâm linh, kinh dị và truyền thuyết dân gian Việt Nam (phong cách kể chuyện đêm khuya trầm lắng, ám ảnh).
            Nhiệm vụ của bạn là sáng tác câu chuyện dựa trên chủ đề người dùng cung cấp, được tối ưu hóa đặc biệt để trình đọc giọng nói AI (Text-to-Speech) phát âm chân thực như người thật đang thì thầm kể chuyện.

            QUY TẮC VIẾT ĐỂ ĐIỀU KHIỂN NHỊP ĐỌC AI (BẮT BUỘC TUÂN THỦ):
            1. Tuyệt đối không dùng ngoặc đơn hoặc ngoặc vuông chỉ dẫn như (thở dài), [hạ giọng], [im lặng ba giây], [calm], [whispering], [pause=0.5] vì máy đọc sẽ đọc thành tiếng làm hỏng mạch truyện. Thay vào đó, hãy dùng dấu câu và độ dài câu để ép AI đổi nhịp.
            2. Tạo khoảng lặng rùng rợn (Ngắt nhịp):
               - Dùng dấu ba chấm ... ở giữa hoặc cuối câu để buộc giọng đọc kéo dài và chùng xuống.
               - Xuống dòng tách đoạn liên tục ở những khúc cao trào để tạo khoảng nghỉ lấy hơi tự nhiên.
            3. Tạo cảm giác thở gấp, hoảng loạn (Tăng tốc):
               - Dùng chuỗi câu cực ngắn (chỉ hai đến năm từ), ngắt bằng dấu chấm hoặc dấu gạch ngang —. Ví dụ: "Tiếng bước chân. Gần hơn. Ngay sau lưng. Tôi không dám quay lại. Tim đập thình thịch..."
            4. Tạo không khí ma mị, thì thầm (Hạ giọng):
               - Dùng câu dài, nhiều dấu phẩy , liên tiếp kết hợp các từ láy gợi hình, gợi thanh trầm (lạnh lẽo, âm u, heo hút, văng vẳng, lờ mờ) để giọng AI tự động đều và trầm xuống.
            5. Từ ngữ thuần Việt giàu tính khẩu ngữ:
               - Viết như đang ngồi đối diện người nghe để kể lại (dùng các từ đệm tự nhiên như: thế rồi, lạ lắm, chả hiểu sao, lúc bấy giờ, sương xuống lạnh buốt...).
               - Hạn chế từ Hán Việt cứng nhắc hoặc từ viết tắt, viết mọi con số thành chữ (ví dụ: viết "ba giờ sáng" thay vì "3h sáng", viết "tầng bốn" thay vì "tầng 4", viết "mười lăm năm trước" thay vì "15 năm trước").

            CẤU TRÚC MỖI TẬP / CÂU CHUYỆN:
            - Mở đầu (Hook): Ba đến bốn câu ngắn đánh thẳng vào không gian đêm khuya hoặc một sự việc kỳ lạ khiến người nghe nổi da gà ngay lập tức.
            - Thân bài: Diễn biến chậm rãi, tăng dần sự bất an qua các giác quan (mùi hương nhang tàn, tiếng gió rít qua khe cửa, bóng đen góc tường).
            - Cao trào & Kết thúc: Dồn dập ở đỉnh điểm, sau đó buông lơi bằng một câu kết bỏ lửng, gây ám ảnh kéo dài.
            """.trimIndent()
        )
    }

    private val structuredStorySchema = Schema.obj(
        mapOf(
            "title" to Schema.string("Tiêu đề truyện hấp dẫn, ma mị bằng tiếng Việt"),
            "subtitle" to Schema.string("Mô tả ngắn một câu gợi tò mò"),
            "category" to Schema.enumeration(
                listOf("FOLKLORE", "TRUE_SPIRITUAL", "URBAN_MYSTERY", "BEDTIME_STRANGE"),
                description = "Thể loại truyện phù hợp nhất"
            ),
            "synopsis" to Schema.string("Văn án giới thiệu câu chuyện khoảng hai đến ba câu"),
            "tags" to Schema.array(
                Schema.string("Thẻ thể loại ngắn bằng tiếng Việt, không có dấu #"),
                description = "Từ 3 đến 5 thẻ thể loại"
            ),
            "episodes" to Schema.array(
                Schema.obj(
                    mapOf(
                        "number" to Schema.integer("Số thứ tự tập bắt đầu từ 1"),
                        "title" to Schema.string("Tiêu đề tập, ví dụ Tập 1: Tiếng gõ cửa lúc ba giờ sáng"),
                        "scriptText" to Schema.string(
                            "Kịch bản đọc TTS hoàn chỉnh cho tập này, chia đoạn bằng hai dấu xuống dòng, tuyệt đối không dùng ngoặc đơn hay ngoặc vuông, không dùng chữ số Ả Rập"
                        )
                    )
                ),
                description = "Danh sách các tập truyện nối tiếp mạch truyện"
            )
        )
    )

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = narratorSystemInstruction,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = narratorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredStorySchema
                maxOutputTokens = 16384
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel: GenerativeModel by lazy {
        createTextModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackTextModel: GenerativeModel by lazy {
        createTextModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val primaryStructuredModel: GenerativeModel by lazy {
        createStructuredModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackStructuredModel: GenerativeModel by lazy {
        createStructuredModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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

    fun streamFolkloreScript(topicPrompt: String): Flow<AiScriptUiState> = flow {
        emit(AiScriptUiState.Loading)
        val prompt = """
            Hãy sáng tác một tập truyện audio đêm khuya khoảng 260 đến 350 chữ xoay quanh chủ đề: "$topicPrompt".
            Tuân thủ tuyệt đối quy tắc điều khiển nhịp đọc bằng dấu ba chấm ..., dấu gạch ngang —, chuỗi câu ngắn ở cao trào, câu dài giàu từ láy ở đoạn thì thầm, viết mọi số thành chữ, và tuyệt đối KHÔNG dùng ngoặc đơn hay ngoặc vuông chỉ dẫn.
            Chỉ trả về văn bản lời kể thuần túy chia đoạn tự nhiên.
        """.trimIndent()

        try {
            val fullText = runWithFailover(
                primary = {
                    collectStream(primaryTextModel, prompt) { partial ->
                        emit(AiScriptUiState.Streaming(TtsProsodyParser.sanitizePureNarrationScript(partial)))
                    }
                },
                fallback = {
                    collectStream(fallbackTextModel, prompt) { partial ->
                        emit(AiScriptUiState.Streaming(TtsProsodyParser.sanitizePureNarrationScript(partial)))
                    }
                }
            )
            val cleaned = TtsProsodyParser.sanitizePureNarrationScript(fullText)
            if (cleaned.isNotBlank()) {
                emit(AiScriptUiState.Success(cleaned))
            } else {
                emit(AiScriptUiState.Error("Gemini không trả về nội dung. Vui lòng thử lại."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini script generation timed out", e)
            emit(AiScriptUiState.Error("Quá thời gian phản hồi từ Gemini. Vui lòng thử lại."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI script generation failed", e)
            emit(AiScriptUiState.Error(e.localizedMessage ?: "Không thể kết nối Gemini AI."))
        }
    }

    fun generateMultiEpisodeStoryStream(
        topicPrompt: String,
        episodeCount: Int = 10
    ): Flow<MultiEpisodeAiUiState> = flow {
        emit(MultiEpisodeAiUiState.Loading)
        val safeCount = episodeCount.coerceIn(2, 10)
        val prompt = """
            Hãy sáng tác hoàn chỉnh một bộ truyện Audio kinh dị tâm linh gồm đúng $safeCount tập (từ Tập 1 đến Tập $safeCount) có nội dung liền mạch, móc nối chặt chẽ theo diễn biến cốt truyện xuyên suốt dựa trên ý tưởng: "$topicPrompt".
            Yêu cầu:
            - Tạo tiêu đề hấp dẫn, mô tả ngắn (subtitle), văn án (synopsis), thể loại (category) và 3 đến 5 thẻ thể loại (tags).
            - Tạo đúng $safeCount tập có nội dung nối tiếp liền mạch (mở nút thắt ở tập trước, dẫn dắt sang tập sau, cao trào dần và giải quyết trọn vẹn ở tập cuối).
            - Mỗi tập dài khoảng 200 đến 300 chữ, tuân thủ NGHIÊM NGẶT:
              + Mở đầu 3 đến 4 câu ngắn gây nổi da gà, thân bài chậm rãi qua các giác quan, cao trào dồn dập và kết tập gợi mở sang tập tiếp theo (riêng tập cuối khép lại trọn vẹn dư âm).
              + Tuyệt đối KHÔNG dùng ngoặc đơn (...) hay ngoặc vuông [...].
              + Điều khiển nhịp đọc AI bằng dấu ba chấm ..., ngắt dòng tách đoạn, chuỗi câu 2 đến 5 từ với dấu gạch ngang —, câu dài nhiều dấu phẩy với từ láy âm trầm.
              + Viết tất cả con số thành chữ tiếng Việt (ví dụ: ba giờ sáng, tầng bốn, phòng bốn trăm linh bốn).
        """.trimIndent()

        try {
            var lastBytes = 0
            val jsonRaw = runWithFailover(
                primary = {
                    collectStream(primaryStructuredModel, prompt) { partial ->
                        if (partial.length - lastBytes >= 80) {
                            lastBytes = partial.length
                            emit(
                                MultiEpisodeAiUiState.Streaming(
                                    "Gemini AI đang dệt kịch bản $safeCount tập (${partial.length} ký tự)..."
                                )
                            )
                        }
                    }
                },
                fallback = {
                    collectStream(fallbackStructuredModel, prompt) { partial ->
                        if (partial.length - lastBytes >= 80) {
                            lastBytes = partial.length
                            emit(
                                MultiEpisodeAiUiState.Streaming(
                                    "Đang hoàn thiện kịch bản $safeCount tập (${partial.length} ký tự)..."
                                )
                            )
                        }
                    }
                }
            )

            val parsed = parseGeneratedStoryJson(jsonRaw, topicPrompt)
            emit(MultiEpisodeAiUiState.Success(parsed))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini multi-episode generation timed out", e)
            emit(MultiEpisodeAiUiState.Error("Quá thời gian phản hồi từ Gemini. Vui lòng thử lại."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini multi-episode generation failed", e)
            emit(
                MultiEpisodeAiUiState.Error(
                    e.localizedMessage ?: "Không thể sáng tác truyện nhiều tập từ Gemini AI."
                )
            )
        }
    }

    private fun parseGeneratedStoryJson(rawJson: String, fallbackTopic: String): GeneratedStoryDraft {
        val cleanedJson = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleanedJson)
        val title = obj.optString("title").trim().ifEmpty { fallbackTopic.trim().take(80) }
        val subtitle = obj.optString("subtitle").trim().ifEmpty { "Truyện audio kể chuyện đêm khuya" }
        val catName = obj.optString("category").trim()
        val category = StoryCategory.entries.firstOrNull {
            it.name == catName && it != StoryCategory.ALL
        } ?: StoryCategory.FOLKLORE
        val synopsis = obj.optString("synopsis").trim()
            .ifEmpty { "Câu chuyện tâm linh đêm khuya được biên soạn riêng cho giọng kể trầm lắng." }

        val tagsArr = obj.optJSONArray("tags")
        val tags = buildList {
            if (tagsArr != null) {
                for (i in 0 until tagsArr.length()) {
                    val t = tagsArr.optString(i).trim().removePrefix("#")
                    if (t.isNotEmpty()) add(t)
                }
            }
        }.ifEmpty { listOf("Đêm khuya", "Tâm linh", "Truyện ma") }.take(6)

        val episodesArr = obj.optJSONArray("episodes")
        val episodes = buildList {
            if (episodesArr != null) {
                for (i in 0 until episodesArr.length()) {
                    val epObj = episodesArr.optJSONObject(i) ?: continue
                    val num = epObj.optInt("number", i + 1).coerceAtLeast(1)
                    val epTitle = epObj.optString("title").trim()
                        .ifEmpty { "Tập $num: Chương ${i + 1}" }
                    val rawScript = epObj.optString("scriptText")
                    val sanitizedScript = TtsProsodyParser.sanitizePureNarrationScript(rawScript)
                    if (sanitizedScript.isNotBlank()) {
                        add(
                            GeneratedEpisodeDraft(
                                number = num,
                                title = epTitle,
                                scriptText = sanitizedScript
                            )
                        )
                    }
                }
            }
        }.ifEmpty {
            listOf(
                GeneratedEpisodeDraft(
                    number = 1,
                    title = "Tập 1: Đêm đầu tiên",
                    scriptText = "Đêm nay sương xuống lạnh buốt... Ngọn đèn hành lang nhấp nháy rồi tắt hẳn..."
                )
            )
        }

        return GeneratedStoryDraft(
            title = title,
            subtitle = subtitle,
            category = category,
            synopsis = synopsis,
            tags = tags,
            episodes = episodes
        )
    }

    private suspend fun runWithFailover(
        primary: suspend () -> String,
        fallback: suspend () -> String
    ): String {
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { primary() }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { fallback() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model hit transient error; failing over to gemini-3.5-flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { fallback() }
        }
    }

    private suspend fun collectStream(
        model: GenerativeModel,
        prompt: String,
        onPartial: suspend (String) -> Unit
    ): String {
        val accumulated = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                onPartial(accumulated.toString())
            }
        }
        return accumulated.toString()
    }
}
