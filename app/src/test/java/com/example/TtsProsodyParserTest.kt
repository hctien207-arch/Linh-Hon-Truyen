package com.example

import com.example.audio.ProsodySegment
import com.example.audio.TtsProsodyParser
import com.example.audio.VoiceMood
import com.example.data.StoryCatalog
import com.example.model.formatListenCount
import com.example.model.formatTotalDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TtsProsodyParserTest {

    @Test
    fun parsesMoodsPausesAndEllipsisWithoutLeakingRawTags() {
        val raw = "[calm] Gốc đa đầu làng... [pause=0.5] [whispering] Minh ơi... mở cửa đi con... [pause=0.8]"
        val segments = TtsProsodyParser.parseParagraph(raw)

        val speakSegments = segments.filterIsInstance<ProsodySegment.Speak>()
        val pauseSegments = segments.filterIsInstance<ProsodySegment.Pause>()

        assertTrue(speakSegments.any { it.mood == VoiceMood.CALM && it.text.contains("Gốc đa") })
        assertTrue(speakSegments.any { it.mood == VoiceMood.WHISPERING && it.text.contains("Minh ơi") })
        assertTrue(pauseSegments.any { it.durationSeconds == 0.5f })
        assertTrue(pauseSegments.any { it.durationSeconds == 0.8f })
        assertTrue(speakSegments.none { it.text.contains("[") || it.text.contains("]") })
    }

    @Test
    fun stripTagsRemovesAllDirectiveMarkers() {
        val raw = "[eerie] Bóng trắng lướt qua [pause=0.8] [whispering] đừng quay lại..."
        val clean = TtsProsodyParser.stripTags(raw)
        assertFalse(clean.contains("["))
        assertFalse(clean.contains("]"))
        assertEquals("Bóng trắng lướt qua đừng quay lại...", clean)
    }

    @Test
    fun allCatalogStoriesAreFullWithCompleteTenEpisodesAndProsodyDirections() {
        assertEquals(12, StoryCatalog.stories.size)
        val categories = com.example.model.StoryCategory.entries.filter {
            it != com.example.model.StoryCategory.ALL
        }
        categories.forEach { category ->
            val countInCat = StoryCatalog.stories.count { it.category == category }
            assertEquals("Expected 3 stories in ${category.name}", 3, countInCat)
        }

        val seenStoryIds = mutableSetOf<String>()
        val seenEpisodeIds = mutableSetOf<String>()
        StoryCatalog.stories.forEach { story ->
            assertTrue(seenStoryIds.add(story.id))
            assertEquals("Charon", story.narrator)
            assertEquals("Full", story.badgeText)
            assertEquals(10, story.episodes.size)
            story.episodes.forEachIndexed { index, ep ->
                assertEquals(story.id, ep.storyId)
                assertEquals(index + 1, ep.number)
                assertTrue(seenEpisodeIds.add(ep.id))
                assertTrue(ep.paragraphs.size >= 4)
                val joined = ep.paragraphs.joinToString(" ")
                assertTrue(joined.contains("[whispering]") || joined.contains("[calm]"))
                val pure = TtsProsodyParser.sanitizePureNarrationScript(ep.paragraphs.joinToString("\n\n"))
                assertFalse(pure.contains("["))
                assertFalse(pure.contains("]"))
            }
        }
        assertEquals(120, seenEpisodeIds.size)
    }

    @Test
    fun liveDurationAndListenCountReflectRealtimeChanges() {
        val base = StoryCatalog.stories.first()
        assertEquals("184.200 lượt nghe", base.viewCountText)
        val incremented = base.copy(listenCount = base.listenCount + 1L)
        assertEquals("184.201 lượt nghe", incremented.viewCountText)

        val updatedEp = base.episodes.first().copy(durationSeconds = 300)
        val updatedStory = base.copy(episodes = listOf(updatedEp) + base.episodes.drop(1))
        assertEquals(base.totalDurationSeconds + (300 - base.episodes.first().durationSeconds), updatedStory.totalDurationSeconds)
        assertEquals("16 phút 20 giây", formatTotalDuration(980))
        assertEquals("1 lượt nghe", formatListenCount(1L))
    }

    @Test
    fun sanitizePureNarrationScriptStripsAllBracketsWhilePreservingPunctuationAndBreaks() {
        val raw = "(thở dài) Đêm xuống lạnh buốt... [im lặng 3 giây]\n\nTiếng bước chân. Gần hơn — ngay sau lưng... [hạ giọng]"
        val sanitized = TtsProsodyParser.sanitizePureNarrationScript(raw)
        assertFalse(sanitized.contains("("))
        assertFalse(sanitized.contains(")"))
        assertFalse(sanitized.contains("["))
        assertFalse(sanitized.contains("]"))
        assertTrue(sanitized.contains("Đêm xuống lạnh buốt..."))
        assertTrue(sanitized.contains("\n\n"))
        assertTrue(sanitized.contains("Gần hơn — ngay sau lưng..."))
        assertEquals("2026", com.example.ui.CREATOR_ADMIN_PIN)
        assertEquals(
            listOf("Charon", "Kore", "Fenrir", "Aoede"),
            com.example.model.TtsEngineType.geminiVoices.map { it.geminiVoice?.apiName }
        )
    }

    @Test
    fun gitHubConfigAndVoiceMappingSupportCacheBustingAndNewVoices() {
        val cfg = com.example.model.GitHubSyncConfig(
            username = "daica",
            repoName = "kho-truyen-audio",
            branch = "main",
            personalAccessToken = "ghp_test_token"
        )
        assertTrue(cfg.isReadConfigured)
        assertTrue(cfg.isPublishConfigured)
        assertEquals(
            "https://raw.githubusercontent.com/daica/kho-truyen-audio/main/stories.json?t=1700000000",
            cfg.buildRawStoriesJsonUrl(1700000000L)
        )
        assertEquals(
            "https://raw.githubusercontent.com/daica/kho-truyen-audio/main/audio/truyen-ma-dan-gian/story1-ep1.wav",
            cfg.buildRawAudioUrl(com.example.model.StoryCategory.FOLKLORE.slug, "story1-ep1.wav")
        )
        assertEquals(
            com.example.model.TtsEngineType.GEMINI_KORE,
            com.example.model.TtsEngineType.fromRaw("GEMINI_KORE")
        )
        assertEquals(
            com.example.model.TtsEngineType.GEMINI_FENRIR,
            com.example.model.TtsEngineType.fromRaw("GEMINI_FENRIR")
        )
        assertEquals(
            com.example.model.TtsEngineType.GEMINI_AOEDE,
            com.example.model.TtsEngineType.fromRaw("GEMINI_AOEDE")
        )
        assertEquals(
            com.example.model.TtsEngineType.GEMINI_CHARON,
            com.example.model.TtsEngineType.fromRaw("DEVICE_UNLIMITED")
        )
    }

    @Test
    fun appConfigHardcodesDefaultGitHubRepoAndLeavesPatEmpty() {
        assertEquals(
            "https://raw.githubusercontent.com/hctien207-arch/Linh-Hon-Truyen/main/stories.json",
            com.example.config.AppConfig.DEFAULT_STORIES_URL
        )
        val defaultCfg = com.example.model.GitHubSyncConfig()
        assertEquals("hctien207-arch", defaultCfg.username)
        assertEquals("Linh-Hon-Truyen", defaultCfg.repoName)
        assertEquals("main", defaultCfg.branch)
        assertEquals("", defaultCfg.personalAccessToken)
        assertTrue(defaultCfg.isReadConfigured)
        assertFalse(defaultCfg.isPublishConfigured)
        assertEquals(
            "https://raw.githubusercontent.com/hctien207-arch/Linh-Hon-Truyen/main/stories.json?t=1700000000",
            defaultCfg.buildRawStoriesJsonUrl(1700000000L)
        )
        assertEquals(
            "Đang cập nhật kho truyện, vui lòng kiểm tra kết nối mạng và thử lại",
            com.example.ui.FRIENDLY_CATALOG_EMPTY_OR_OFFLINE
        )
    }

    @Test
    fun mergeCatalogSourcesKeepsAllTwelveTenEpisodeStoriesWhenGitHubIsEmptyAndOverlaysLiveAudioUrl() {
        val offlineMerged = com.example.ui.mergeCatalogSources(
            firestoreStories = emptyList(),
            githubStories = emptyList()
        )
        assertEquals(12, offlineMerged.size)
        assertTrue(offlineMerged.all { it.episodes.size == 10 })
        assertEquals("story_ban_muong", offlineMerged.first().id)

        val firstStory = StoryCatalog.stories.first()
        val liveAudioUrl = "https://raw.githubusercontent.com/hctien207-arch/Linh-Hon-Truyen/main/audio/tam-linh-co-that/story_ban_muong-ep_bm_1.wav"
        val ghPartialStory = firstStory.copy(
            listenCount = firstStory.listenCount + 50L,
            episodes = listOf(firstStory.episodes.first().copy(audioUrl = liveAudioUrl))
        )
        val mergedWithGh = com.example.ui.mergeCatalogSources(
            firestoreStories = emptyList(),
            githubStories = listOf(ghPartialStory)
        )
        assertEquals(12, mergedWithGh.size)
        val updatedFirst = mergedWithGh.first { it.id == firstStory.id }
        assertEquals(10, updatedFirst.episodes.size)
        assertEquals(liveAudioUrl, updatedFirst.episodes.first().audioUrl)
        assertEquals(firstStory.listenCount + 50L, updatedFirst.listenCount)

        val afterDelete = com.example.ui.mergeCatalogSources(
            firestoreStories = emptyList(),
            githubStories = emptyList(),
            deletedStoryIds = setOf("story_gieng_co")
        )
        assertEquals(11, afterDelete.size)
        assertFalse(afterDelete.any { it.id == "story_gieng_co" })
    }
}
