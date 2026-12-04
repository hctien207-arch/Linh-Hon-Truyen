package com.example.model

import androidx.annotation.DrawableRes
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class StoryCategory(val label: String) {
    ALL("Tất cả"),
    FOLKLORE("Truyện ma dân gian"),
    TRUE_SPIRITUAL("Tâm linh có thật"),
    URBAN_MYSTERY("Đô thị kỳ bí"),
    BEDTIME_STRANGE("Ngủ ngon cùng truyện lạ")
}

enum class ArtworkStyle {
    HERO_BAN_MUONG,
    WELL,
    MOUNTAIN_PASS,
    ROOM_404,
    AMULET_CURSE,
    RIVER_SHRINE,
    HOSPITAL_DIARY
}

enum class TtsEngineType(val label: String) {
    GEMINI_CHARON("Gemini Charon TTS"),
    DEVICE_UNLIMITED("Giọng AI Tiếng Việt (Không giới hạn)"),
    LOCAL_FILE("Tệp thu âm (.mp3/.wav)")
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
    val voiceSpeed: Float = 0.92f,
    val voicePitch: Float = 0.78f
)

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
