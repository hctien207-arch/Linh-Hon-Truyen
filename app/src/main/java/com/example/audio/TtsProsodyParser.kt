package com.example.audio

enum class VoiceMood(
    val tag: String,
    val labelVi: String,
    val rateMultiplier: Float,
    val pitch: Float,
    val volume: Float,
    val ttsStyle: String
) {
    CALM("calm", "Trầm ấm (Charon)", 0.96f, 0.80f, 0.95f, "calm, warm, deep audiobook narrator"),
    SLOW("slow", "Chậm rãi (Charon)", 0.85f, 0.77f, 0.92f, "speaking slowly, solemn, thoughtful storyteller"),
    SERIOUS("serious", "Nghiêm trang (Charon)", 0.90f, 0.74f, 0.95f, "serious, quiet, tense storytelling"),
    EERIE("eerie", "Rờn rợn (Charon)", 0.82f, 0.69f, 0.86f, "eerie, ominous, hushed suspense"),
    WHISPERING("whispering", "Thì thầm (Charon)", 0.78f, 0.62f, 0.48f, "whispering softly, eerie, hushed voice")
}

sealed interface ProsodySegment {
    data class Speak(
        val text: String,
        val mood: VoiceMood
    ) : ProsodySegment

    data class Pause(
        val durationSeconds: Float
    ) : ProsodySegment
}

object TtsProsodyParser {

    private val tagRegex = Regex("""\[(slow|calm|serious|eerie|whispering|pause=([0-9]+(?:\.[0-9]+)?))\]""")

    /**
     * Parses raw narrator script containing [slow], [calm], [serious], [eerie], [whispering],
     * and [pause=0.5]/[pause=0.8] tags into executable speech & silence segments.
     * Also adds subtle breathing pauses after ellipses ("...").
     */
    fun parseParagraph(raw: String, initialMood: VoiceMood = VoiceMood.CALM): List<ProsodySegment> {
        val segments = mutableListOf<ProsodySegment>()
        var currentMood = initialMood
        var cursor = 0

        for (match in tagRegex.findAll(raw)) {
            if (match.range.first > cursor) {
                val chunk = raw.substring(cursor, match.range.first)
                appendTextWithEllipsisPauses(chunk, currentMood, segments)
            }

            val fullTag = match.groupValues[1]
            val pauseValue = match.groupValues.getOrNull(2)?.toFloatOrNull()
            if (fullTag.startsWith("pause=") && pauseValue != null) {
                if (pauseValue > 0f) {
                    segments += ProsodySegment.Pause(pauseValue.coerceIn(0.1f, 5.0f))
                }
            } else {
                currentMood = VoiceMood.entries.find { it.tag == fullTag } ?: currentMood
            }

            cursor = match.range.last + 1
        }

        if (cursor < raw.length) {
            appendTextWithEllipsisPauses(raw.substring(cursor), currentMood, segments)
        }

        return segments
    }

    private fun appendTextWithEllipsisPauses(
        text: String,
        mood: VoiceMood,
        out: MutableList<ProsodySegment>
    ) {
        val parts = text.split("...")
        parts.forEachIndexed { index, part ->
            val cleaned = part.replace(Regex("""\s+"""), " ").trim()
            if (cleaned.isNotEmpty()) {
                out += ProsodySegment.Speak(cleaned, mood)
            }
            if (index < parts.lastIndex) {
                out += ProsodySegment.Pause(0.45f)
            }
        }
    }

    /**
     * Strips prosody tags for clean reading mode in Transcript, while keeping ellipses natural.
     */
    fun stripTags(raw: String): String {
        return raw
            .replace(tagRegex, "")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    /**
     * Formats tags into subtle Vietnamese visual cues when the listener inspects narration script.
     */
    fun formatVisualScript(raw: String): String {
        return raw
            .replace("[calm]", "[Trầm ấm]")
            .replace("[slow]", "[Chậm]")
            .replace("[serious]", "[Trang nghiêm]")
            .replace("[eerie]", "[U tịch]")
            .replace("[whispering]", "[Thì thầm]")
            .replace(Regex("""\[pause=([0-9]+(?:\.[0-9]+)?)\]""")) { m ->
                "[Ngừng ${m.groupValues[1]}s]"
            }
            .trim()
    }

    /**
     * Enforces the strict punctuation-only narration rule by removing any parenthetical
     * or bracketed stage directions (e.g., (thở dài), [im lặng 3 giây]) while preserving line breaks.
     */
    fun sanitizePureNarrationScript(raw: String): String {
        return raw
            .replace(Regex("""\[[^\]]*]"""), "")
            .replace(Regex("""\([^)]*\)"""), "")
            .lines()
            .joinToString("\n") { line ->
                line.replace(Regex("""[ \t]+"""), " ").trim()
            }
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }
}
