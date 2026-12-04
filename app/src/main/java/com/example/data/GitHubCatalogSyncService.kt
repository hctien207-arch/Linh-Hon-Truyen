package com.example.data

import android.content.Context
import android.util.Base64
import com.example.R
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.GitHubSyncConfig
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.TtsEngineType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class GitHubCatalogSyncService(private val context: Context) {

    private val githubAudioCacheDir: File by lazy {
        File(context.filesDir, "github_audio_cache").apply { mkdirs() }
    }

    suspend fun fetchStories(config: GitHubSyncConfig): Result<List<Story>> = withContext(Dispatchers.IO) {
        if (!isValidSegment(config.cleanUsername) ||
            !isValidSegment(config.cleanRepoName) ||
            !isValidSegment(config.cleanBranch)
        ) {
            return@withContext Result.failure(
                IllegalArgumentException("Cấu hình GitHub (Username / Repo / Branch) không hợp lệ.")
            )
        }

        val urlStr = config.buildRawStoriesJsonUrl(System.currentTimeMillis())
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                useCaches = false
                setRequestProperty("Cache-Control", "no-store, no-cache, max-age=0")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("Accept", "application/json")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext Result.success(emptyList())
            }
            if (code !in 200..299) {
                return@withContext Result.failure(
                    Exception("Không thể tải stories.json từ GitHub (HTTP $code).")
                )
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (body.isBlank()) {
                return@withContext Result.success(emptyList())
            }
            Result.success(parseStoriesJson(body))
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi kết nối GitHub: ${e.localizedMessage ?: "Không xác định"}"))
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun downloadAudioToCache(
        audioUrl: String,
        forceRefresh: Boolean = false
    ): Result<File> = withContext(Dispatchers.IO) {
        val parsed = runCatching { URL(audioUrl.trim()) }.getOrNull()
        val host = parsed?.host?.lowercase().orEmpty()
        if (parsed == null ||
            parsed.protocol != "https" ||
            host !in ALLOWED_AUDIO_HOSTS
        ) {
            return@withContext Result.failure(
                IllegalArgumentException("Liên kết âm thanh GitHub không hợp lệ.")
            )
        }

        val ext = if (parsed.path.lowercase().endsWith(".mp3")) "mp3" else "wav"
        val cacheName = "gh_${sha256Short(audioUrl)}.$ext"
        val targetFile = File(githubAudioCacheDir, cacheName)
        if (!forceRefresh && targetFile.exists() && targetFile.length() > 64L) {
            return@withContext Result.success(targetFile)
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (parsed.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                useCaches = false
                instanceFollowRedirects = true
                setRequestProperty("Cache-Control", "no-store, no-cache, max-age=0")
                setRequestProperty("Pragma", "no-cache")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(
                    Exception("Không thể tải tệp âm thanh từ GitHub (HTTP $code).")
                )
            }
            val tempFile = File(githubAudioCacheDir, "$cacheName.tmp")
            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (tempFile.length() <= 64L) {
                tempFile.delete()
                return@withContext Result.failure(Exception("Tệp âm thanh tải về bị rỗng."))
            }
            if (targetFile.exists()) targetFile.delete()
            tempFile.renameTo(targetFile)
            Result.success(targetFile)
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi tải âm thanh: ${e.localizedMessage ?: "Không xác định"}"))
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun uploadAudioFile(
        config: GitHubSyncConfig,
        categorySlug: String,
        storyId: String,
        episodeId: String,
        fileExtension: String,
        audioBytes: ByteArray
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!config.isPublishConfigured) {
            return@withContext Result.failure(
                IllegalStateException("Vui lòng nhập đầy đủ GitHub Username, Repository, Branch và PAT.")
            )
        }
        val cleanExt = fileExtension.lowercase().trimStart('.')
        if (!isValidSegment(config.cleanUsername) ||
            !isValidSegment(config.cleanRepoName) ||
            !isValidSegment(config.cleanBranch) ||
            !isValidSegment(categorySlug) ||
            !isValidSegment(storyId) ||
            !isValidSegment(episodeId) ||
            cleanExt !in setOf("wav", "mp3")
        ) {
            return@withContext Result.failure(
                IllegalArgumentException("Tham số đường dẫn GitHub không hợp lệ.")
            )
        }
        if (audioBytes.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Dữ liệu âm thanh trống."))
        }

        val fileName = "$storyId-$episodeId.$cleanExt"
        val repoPath = "audio/$categorySlug/$fileName"

        val existingResult = fetchRepoFileInfo(config, repoPath)
        if (existingResult.isFailure) {
            return@withContext Result.failure(
                existingResult.exceptionOrNull() ?: Exception("Lỗi kiểm tra file trên GitHub.")
            )
        }
        val existingSha = existingResult.getOrNull()?.sha

        val encodedBase64 = Base64.encodeToString(audioBytes, Base64.NO_WRAP)
        val payload = JSONObject().apply {
            put("message", "Upload audio $fileName")
            put("content", encodedBase64)
            put("branch", config.cleanBranch)
            if (!existingSha.isNullOrBlank()) {
                put("sha", existingSha)
            }
        }

        val putRes = putRepoFile(config, repoPath, payload.toString())
        if (putRes.isFailure) {
            return@withContext Result.failure(
                putRes.exceptionOrNull() ?: Exception("Không thể tải audio lên GitHub.")
            )
        }

        Result.success(config.buildRawAudioUrl(categorySlug, fileName))
    }

    suspend fun upsertStoryInStoriesJson(
        config: GitHubSyncConfig,
        story: Story
    ): Result<List<Story>> = withContext(Dispatchers.IO) {
        if (!config.isPublishConfigured ||
            !isValidSegment(config.cleanUsername) ||
            !isValidSegment(config.cleanRepoName) ||
            !isValidSegment(config.cleanBranch)
        ) {
            return@withContext Result.failure(
                IllegalStateException("Cấu hình GitHub chưa đầy đủ hoặc không hợp lệ.")
            )
        }

        val existingResult = fetchRepoFileInfo(config, "stories.json")
        if (existingResult.isFailure) {
            return@withContext Result.failure(
                existingResult.exceptionOrNull() ?: Exception("Không thể đọc stories.json hiện tại trên GitHub.")
            )
        }
        val existingInfo = existingResult.getOrNull()
        val existingDecoded = existingInfo?.decodedContent
        val currentList = if (!existingDecoded.isNullOrBlank()) {
            runCatching { parseStoriesJson(existingDecoded) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val mergedList = listOf(story) + currentList.filterNot { it.id == story.id }
        val updatedJson = serializeStoriesToJson(mergedList)
        val encodedBase64 = Base64.encodeToString(updatedJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

        val payload = JSONObject().apply {
            put("message", "Publish ${story.title.take(60)} (${story.episodes.size} ep)")
            put("content", encodedBase64)
            put("branch", config.cleanBranch)
            val existingSha = existingInfo?.sha
            if (!existingSha.isNullOrBlank()) {
                put("sha", existingSha)
            }
        }

        val putRes = putRepoFile(config, "stories.json", payload.toString())
        if (putRes.isFailure) {
            return@withContext Result.failure(
                putRes.exceptionOrNull() ?: Exception("Không thể cập nhật stories.json lên GitHub.")
            )
        }
        Result.success(mergedList)
    }

    suspend fun deleteStoryFromStoriesJson(
        config: GitHubSyncConfig,
        storyId: String
    ): Result<List<Story>> = withContext(Dispatchers.IO) {
        if (!config.isPublishConfigured || !isValidSegment(storyId)) {
            return@withContext Result.success(emptyList())
        }
        val existingInfo = fetchRepoFileInfo(config, "stories.json").getOrNull()
            ?: return@withContext Result.success(emptyList())
        val currentList = runCatching { parseStoriesJson(existingInfo.decodedContent) }
            .getOrDefault(emptyList())
        if (currentList.none { it.id == storyId }) {
            return@withContext Result.success(currentList)
        }
        val remaining = currentList.filterNot { it.id == storyId }
        val updatedJson = serializeStoriesToJson(remaining)
        val encodedBase64 = Base64.encodeToString(updatedJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

        val payload = JSONObject().apply {
            put("message", "Remove story $storyId from stories.json")
            put("content", encodedBase64)
            put("branch", config.cleanBranch)
            put("sha", existingInfo.sha)
        }
        val putRes = putRepoFile(config, "stories.json", payload.toString())
        if (putRes.isFailure) {
            return@withContext Result.failure(
                putRes.exceptionOrNull() ?: Exception("Không thể xóa truyện khỏi stories.json.")
            )
        }
        Result.success(remaining)
    }

    private data class RepoFileInfo(
        val sha: String,
        val decodedContent: String
    )

    private fun fetchRepoFileInfo(config: GitHubSyncConfig, repoPath: String): Result<RepoFileInfo?> {
        val urlStr =
            "https://api.github.com/repos/${config.cleanUsername}/${config.cleanRepoName}/contents/$repoPath?ref=${config.cleanBranch}"
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                useCaches = false
                setRequestProperty("Authorization", "Bearer ${config.cleanPat}")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "DemLinhAudio-Android")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return Result.success(null)
            }
            if (code !in 200..299) {
                return Result.failure(Exception(formatGitHubApiError(code, repoPath)))
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val sha = json.optString("sha", "")
            val contentB64 = json.optString("content", "").replace("\n", "").replace("\r", "")
            val decoded = if (contentB64.isNotEmpty()) {
                String(Base64.decode(contentB64, Base64.DEFAULT), Charsets.UTF_8)
            } else {
                ""
            }
            Result.success(RepoFileInfo(sha = sha, decodedContent = decoded))
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi kết nối GitHub API: ${e.localizedMessage ?: "Không xác định"}"))
        } finally {
            connection?.disconnect()
        }
    }

    private fun putRepoFile(config: GitHubSyncConfig, repoPath: String, jsonBody: String): Result<Unit> {
        val urlStr =
            "https://api.github.com/repos/${config.cleanUsername}/${config.cleanRepoName}/contents/$repoPath"
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 20_000
                readTimeout = 35_000
                useCaches = false
                doOutput = true
                setRequestProperty("Authorization", "Bearer ${config.cleanPat}")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("User-Agent", "DemLinhAudio-Android")
            }

            connection.outputStream.use { out ->
                out.write(jsonBody.toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode
            if (code in 200..299) {
                Result.success(Unit)
            } else {
                val errBody = runCatching {
                    connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull().orEmpty()
                val errMsg = runCatching {
                    JSONObject(errBody).optString("message", "")
                }.getOrDefault("")
                Result.failure(Exception(formatGitHubApiError(code, repoPath, errMsg)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Lỗi đẩy file lên GitHub: ${e.localizedMessage ?: "Không xác định"}"))
        } finally {
            connection?.disconnect()
        }
    }

    private fun formatGitHubApiError(code: Int, repoPath: String, detail: String = ""): String {
        val suffix = if (detail.isNotBlank()) " ($detail)" else ""
        return when (code) {
            401 -> "GitHub PAT không hợp lệ hoặc đã hết hạn (401)."
            403 -> "GitHub PAT thiếu quyền Contents (Read/Write) hoặc bị giới hạn (403)$suffix."
            404 -> "Không tìm thấy kho chứa hoặc nhánh trên GitHub khi truy cập $repoPath (404)."
            409, 422 -> "Xung đột phiên bản hoặc dữ liệu không hợp lệ trên $repoPath ($code)$suffix."
            else -> "Lỗi GitHub API ($code) tại $repoPath$suffix."
        }
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val SAFE_GITHUB_SEGMENT = Regex("^[a-zA-Z0-9._-]+$")
        private val ALLOWED_AUDIO_HOSTS = setOf(
            "raw.githubusercontent.com",
            "github.com",
            "objects.githubusercontent.com"
        )

        private val COVER_DRAWABLE_MAP: Map<String, Int> = mapOf(
            "img_hero_ban_muong_1796315578030" to R.drawable.img_hero_ban_muong_1796315578030,
            "img_cover_gieng_co_1796315594778" to R.drawable.img_cover_gieng_co_1796315594778,
            "img_cover_deo_da_1796315595112" to R.drawable.img_cover_deo_da_1796315595112,
            "img_cover_phong_404_1796315596387" to R.drawable.img_cover_phong_404_1796315596387
        )

        fun isValidSegment(segment: String): Boolean {
            val trimmed = segment.trim()
            return trimmed.isNotEmpty() &&
                trimmed != "." &&
                trimmed != ".." &&
                SAFE_GITHUB_SEGMENT.matches(trimmed)
        }

        fun serializeStoriesToJson(stories: List<Story>): String {
            val arr = JSONArray()
            stories.forEach { story ->
                val epArr = JSONArray()
                story.episodes.forEach { ep ->
                    val paraArr = JSONArray().apply {
                        ep.paragraphs.forEach { put(it) }
                    }
                    epArr.put(
                        JSONObject().apply {
                            put("id", ep.id)
                            put("storyId", ep.storyId)
                            put("number", ep.number)
                            put("title", ep.title)
                            put("durationSeconds", ep.durationSeconds)
                            put("paragraphs", paraArr)
                            put("audioSourceLabel", ep.audioSourceLabel ?: ep.narrationEngine.label)
                            put("narrationEngine", ep.narrationEngine.name)
                            put("voiceSpeed", ep.voiceSpeed.toDouble())
                            put("voicePitch", ep.voicePitch.toDouble())
                            if (!ep.audioUrl.isNullOrBlank()) {
                                put("audioUrl", ep.audioUrl)
                            }
                        }
                    )
                }
                val tagsArr = JSONArray().apply {
                    story.tags.forEach { put(it) }
                }
                arr.put(
                    JSONObject().apply {
                        put("id", story.id)
                        put("title", story.title)
                        put("subtitle", story.subtitle)
                        put("category", story.category.name)
                        put("categorySlug", story.category.slug)
                        put("narrator", story.narrator)
                        put("listenCount", story.listenCount)
                        put("badgeText", story.badgeText)
                        put("synopsis", story.synopsis)
                        put("tags", tagsArr)
                        put("artwork", story.artwork.name)
                        if (!story.coverDrawableName.isNullOrBlank()) {
                            put("coverDrawableName", story.coverDrawableName)
                        }
                        put("isFeatured", story.isFeatured)
                        put("totalDurationSeconds", story.totalDurationSeconds)
                        put("episodes", epArr)
                    }
                )
            }
            return JSONObject().apply {
                put("updatedAt", System.currentTimeMillis())
                put("stories", arr)
            }.toString(2)
        }

        fun parseStoriesJson(rawJson: String): List<Story> {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) return emptyList()
            val arr = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                JSONObject(trimmed).optJSONArray("stories") ?: JSONArray()
            }

            return buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val storyId = obj.optString("id", "").trim()
                    val title = obj.optString("title", "").trim()
                    if (storyId.isEmpty() || title.isEmpty()) continue

                    val catName = obj.optString("category", StoryCategory.FOLKLORE.name)
                    val category = StoryCategory.entries.firstOrNull {
                        it.name.equals(catName, ignoreCase = true) || it.slug.equals(catName, ignoreCase = true)
                    } ?: StoryCategory.FOLKLORE

                    val artName = obj.optString("artwork", ArtworkStyle.RIVER_SHRINE.name)
                    val artwork = ArtworkStyle.entries.firstOrNull { it.name == artName } ?: ArtworkStyle.RIVER_SHRINE

                    val coverName = obj.optString("coverDrawableName", "").ifBlank { null }
                    val coverRes = coverName?.let { COVER_DRAWABLE_MAP[it] }
                        ?: StoryCatalog.findStory(storyId)?.coverDrawableRes

                    val tagsJson = obj.optJSONArray("tags")
                    val tags = buildList {
                        if (tagsJson != null) {
                            for (t in 0 until tagsJson.length()) {
                                val tagVal = tagsJson.optString(t, "").trim()
                                if (tagVal.isNotEmpty()) add(tagVal)
                            }
                        }
                    }

                    val epJson = obj.optJSONArray("episodes")
                    val episodes = buildList {
                        if (epJson != null) {
                            for (eIdx in 0 until epJson.length()) {
                                val epObj = epJson.optJSONObject(eIdx) ?: continue
                                val epId = epObj.optString("id", "ep_${storyId}_${eIdx + 1}").trim()
                                val epTitle = epObj.optString("title", "Tập ${eIdx + 1}").trim()
                                val pArr = epObj.optJSONArray("paragraphs")
                                val paragraphs = buildList {
                                    if (pArr != null) {
                                        for (pIdx in 0 until pArr.length()) {
                                            val line = pArr.optString(pIdx, "").trim()
                                            if (line.isNotEmpty()) add(line)
                                        }
                                    }
                                }.ifEmpty { listOf("Đang cập nhật kịch bản...") }

                                val sourceLabel = epObj.optString("audioSourceLabel", "").ifBlank { null }
                                val rawEngine = epObj.optString("narrationEngine", "").ifBlank { null }
                                val engine = TtsEngineType.fromRaw(rawEngine, sourceLabel)
                                val rawAudioUrl = epObj.optString("audioUrl", "").ifBlank { null }

                                add(
                                    Episode(
                                        id = epId,
                                        storyId = storyId,
                                        number = epObj.optInt("number", eIdx + 1).coerceAtLeast(1),
                                        title = epTitle,
                                        durationSeconds = epObj.optInt("durationSeconds", 60).coerceAtLeast(1),
                                        paragraphs = paragraphs,
                                        audioSourceLabel = sourceLabel,
                                        narrationEngine = engine,
                                        voiceSpeed = epObj.optDouble("voiceSpeed", 1.0).toFloat().coerceIn(0.6f, 1.5f),
                                        voicePitch = epObj.optDouble("voicePitch", 1.0).toFloat().coerceIn(0.5f, 1.3f),
                                        audioUrl = rawAudioUrl
                                    )
                                )
                            }
                        }
                    }.sortedBy { it.number }

                    add(
                        Story(
                            id = storyId,
                            title = title,
                            subtitle = obj.optString("subtitle", ""),
                            category = category,
                            narrator = obj.optString("narrator", "Charon").ifBlank { "Charon" },
                            listenCount = obj.optLong("listenCount", 0L).coerceAtLeast(0L),
                            badgeText = obj.optString("badgeText", "Mới").ifBlank { "Mới" },
                            synopsis = obj.optString("synopsis", ""),
                            tags = tags,
                            artwork = artwork,
                            coverDrawableRes = coverRes,
                            episodes = episodes,
                            isFeatured = obj.optBoolean("isFeatured", false),
                            coverDrawableName = coverName,
                            totalDurationSecondsOverride = obj.optInt("totalDurationSeconds", 0)
                        )
                    )
                }
            }
        }
    }
}
