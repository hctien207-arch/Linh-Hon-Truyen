package com.example.model

import androidx.annotation.DrawableRes
import com.example.config.AppConfig
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class StoryCategory(val label: String, val slug: String) {
    ALL("Tất cả", "tong-hop"),
    FOLKLORE("Truyện ma dân gian", "truyen-ma-dan-gian"),
    TRUE_SPIRITUAL("Tâm linh có thật", "tam-linh-co-that"),
    URBAN_MYSTERY("Đô thị kỳ bí", "do-thi-ky-bi"),
    BEDTIME_STRANGE("Ngủ ngon cùng truyện lạ", "ngu-ngon-cung-truyen-la")
}

enum class ArtworkStyle {
    HERO_BAN_MUONG,
    WELL,
    MOUNTAIN_PASS,
    ROOM_404,
    AMULET_CURSE,
    RIVER_SHRINE,
    HOSPITAL_DIARY,
    FERRY_LANTERN,
    MIDNIGHT_TRAIN,
    ELEVATOR_B2,
    RAINY_TEAHOUSE,
    HOURGLASS_WINTER
}

enum class GeminiVoice(
    val apiName: String,
    val displayName: String,
    val toneDescription: String
) {
    CHARON("Charon", "Charon", "Trầm khàn • Ma mị đêm khuya"),
    KORE("Kore", "Kore", "Dịu nhẹ • Kể chuyện tâm tình"),
    FENRIR("Fenrir", "Fenrir", "Sâu sắc • Kịch tính rùng rợn"),
    AOEDE("Aoede", "Aoede", "Êm ái • Truyền thuyết dân gian");

    companion object {
        fun fromApiName(raw: String?): GeminiVoice {
            return entries.firstOrNull {
                it.apiName.equals(raw?.trim(), ignoreCase = true) ||
                    it.name.equals(raw?.trim(), ignoreCase = true)
            } ?: CHARON
        }
    }
}

enum class TtsEngineType(
    val label: String,
    val geminiVoice: GeminiVoice?
) {
    GEMINI_CHARON("Gemini • Charon", GeminiVoice.CHARON),
    GEMINI_KORE("Gemini • Kore", GeminiVoice.KORE),
    GEMINI_FENRIR("Gemini • Fenrir", GeminiVoice.FENRIR),
    GEMINI_AOEDE("Gemini • Aoede", GeminiVoice.AOEDE),
    LOCAL_FILE("Tệp thu âm (.mp3/.wav)", null);

    companion object {
        val geminiVoices: List<TtsEngineType>
            get() = listOf(GEMINI_CHARON, GEMINI_KORE, GEMINI_FENRIR, GEMINI_AOEDE)

        fun fromRaw(raw: String?, audioSourceLabel: String? = null): TtsEngineType {
            val matched = entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
            if (matched != null) return matched
            if (audioSourceLabel?.startsWith("File:") == true) return LOCAL_FILE
            val labelLower = audioSourceLabel.orEmpty().lowercase()
            return when {
                "kore" in labelLower -> GEMINI_KORE
                "fenrir" in labelLower -> GEMINI_FENRIR
                "aoede" in labelLower -> GEMINI_AOEDE
                else -> GEMINI_CHARON
            }
        }
    }
}

data class GitHubSyncConfig(
    val username: String = AppConfig.DEFAULT_GITHUB_USERNAME,
    val repoName: String = AppConfig.DEFAULT_GITHUB_REPO,
    val branch: String = AppConfig.DEFAULT_GITHUB_BRANCH,
    val personalAccessToken: String = ""
) {
    val cleanUsername: String get() = username.trim()
    val cleanRepoName: String get() = repoName.trim()
    val cleanBranch: String get() = branch.trim().ifEmpty { AppConfig.DEFAULT_GITHUB_BRANCH }
    val cleanPat: String get() = personalAccessToken.trim()

    val isReadConfigured: Boolean
        get() = cleanUsername.isNotEmpty() && cleanRepoName.isNotEmpty() && cleanBranch.isNotEmpty()

    val isPublishConfigured: Boolean
        get() = isReadConfigured && cleanPat.isNotEmpty()

    fun buildRawStoriesJsonUrl(timestampMs: Long = System.currentTimeMillis()): String {
        val baseUrl = if (
            cleanUsername == AppConfig.DEFAULT_GITHUB_USERNAME &&
            cleanRepoName == AppConfig.DEFAULT_GITHUB_REPO &&
            cleanBranch == AppConfig.DEFAULT_GITHUB_BRANCH
        ) {
            AppConfig.DEFAULT_STORIES_URL
        } else {
            "https://raw.githubusercontent.com/$cleanUsername/$cleanRepoName/$cleanBranch/stories.json"
        }
        return "$baseUrl?t=$timestampMs"
    }

    fun buildRawAudioUrl(categorySlug: String, fileName: String): String {
        return "https://raw.githubusercontent.com/$cleanUsername/$cleanRepoName/$cleanBranch/audio/$categorySlug/$fileName"
    }
}

sealed interface GitHubPublishStatus {
    data object Idle : GitHubPublishStatus
    data class Running(val step: Int, val totalSteps: Int = 3, val message: String) : GitHubPublishStatus
    data class Success(val message: String) : GitHubPublishStatus
    data class Error(val message: String) : GitHubPublishStatus
}

data class Episode(
    val id: String,
    val storyId: String,
    val number: Int,
    val title: String,
    val durationSeconds: Int,
    val paragraphs: List<String>,
    val audioSourceLabel: String? = null,
    val narrationEngine: TtsEngineType = TtsEngineType.GEMINI_CHARON,
    val voiceSpeed: Float = 1.0f,
    val voicePitch: Float = 1.0f,
    val audioUrl: String? = null
) {
    val selectedVoice: GeminiVoice
        get() = narrationEngine.geminiVoice ?: GeminiVoice.CHARON

    val isGeminiEngine: Boolean
        get() = narrationEngine.geminiVoice != null
}

data class Story(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: StoryCategory,
    val narrator: String,
    val listenCount: Long,
    val badgeText: String,
    val synopsis: String,
    val tags: List<String>,
    val artwork: ArtworkStyle,
    @DrawableRes val coverDrawableRes: Int?,
    val episodes: List<Episode>,
    val isFeatured: Boolean = false,
    val coverDrawableName: String? = null,
    val totalDurationSecondsOverride: Int? = null
) {
    val totalDurationSeconds: Int
        get() = if (episodes.isNotEmpty()) {
            episodes.sumOf { it.durationSeconds }
        } else {
            totalDurationSecondsOverride ?: 0
        }

    val totalDurationText: String
        get() = formatTotalDuration(totalDurationSeconds)

    val viewCountText: String
        get() = formatListenCount(listenCount)
}

data class EpisodeProgress(
    val episodeId: String,
    val storyId: String,
    val positionSeconds: Int,
    val durationSeconds: Int,
    val completed: Boolean,
    val lastPlayedAt: Long
) {
    val progressFraction: Float
        get() = if (durationSeconds <= 0) 0f
        else (positionSeconds.toFloat() / durationSeconds.toFloat()).coerceIn(0f, 1f)
}

data class ListeningHistoryEntry(
    val storyId: String,
    val episodeId: String,
    val playedAt: Long
)

data class StoryComment(
    val id: String,
    val storyId: String,
    val author: String,
    val content: String,
    val createdAtText: String
)

enum class AmbientChannel(val label: String, val subtitle: String) {
    RAIN("Mưa đêm", "Tiếng mưa rơi trên mái ngói khuya"),
    WIND("Gió rít", "Gió hun hút qua đèo vắng sương mù"),
    DRONE("Âm trầm", "Tần số đêm khuya sâu thẳm")
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
    OFF("Tắt", null),
    MIN_15("15 phút", 15),
    MIN_30("30 phút", 30),
    MIN_45("45 phút", 45),
    MIN_60("60 phút", 60),
    END_OF_EPISODE("Hết tập này", -1)
}

enum class NarrationSource {
    TTS_AI,
    LOCAL_FILE
}

fun formatDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

fun formatTotalDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return when {
        hours > 0 -> "${hours} giờ %02d phút".format(mins)
        mins > 0 && secs > 0 -> "$mins phút %02d giây".format(secs)
        mins > 0 -> "$mins phút"
        else -> "$secs giây"
    }
}

fun formatListenCount(count: Long): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = '.'
    }
    val formatted = DecimalFormat("#,###", symbols).format(count.coerceAtLeast(0L))
    return "$formatted lượt nghe"
}
