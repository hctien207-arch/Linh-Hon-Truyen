package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.config.AppConfig
import com.example.model.EpisodeProgress
import com.example.model.GitHubSyncConfig
import com.example.model.ListeningHistoryEntry
import com.example.model.Story
import com.example.model.StoryComment
import org.json.JSONArray
import org.json.JSONObject

class StoryPreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("dem_linh_storage_v1", Context.MODE_PRIVATE)

    fun loadGitHubConfig(): GitHubSyncConfig {
        return GitHubSyncConfig(
            username = prefs.getString(KEY_GH_USERNAME, null)?.takeIf { it.isNotBlank() }
                ?: AppConfig.DEFAULT_GITHUB_USERNAME,
            repoName = prefs.getString(KEY_GH_REPO, null)?.takeIf { it.isNotBlank() }
                ?: AppConfig.DEFAULT_GITHUB_REPO,
            branch = prefs.getString(KEY_GH_BRANCH, null)?.takeIf { it.isNotBlank() }
                ?: AppConfig.DEFAULT_GITHUB_BRANCH,
            personalAccessToken = prefs.getString(KEY_GH_PAT, "") ?: ""
        )
    }

    fun saveGitHubConfig(config: GitHubSyncConfig) {
        prefs.edit()
            .putString(KEY_GH_USERNAME, config.cleanUsername)
            .putString(KEY_GH_REPO, config.cleanRepoName)
            .putString(KEY_GH_BRANCH, config.cleanBranch)
            .putString(KEY_GH_PAT, config.cleanPat)
            .apply()
    }

    fun loadCachedGitHubStories(): List<Story> {
        val raw = prefs.getString(KEY_GH_STORIES_CACHE, null) ?: return emptyList()
        return runCatching { GitHubCatalogSyncService.parseStoriesJson(raw) }.getOrDefault(emptyList())
    }

    fun saveCachedGitHubStories(stories: List<Story>) {
        val serialized = runCatching { GitHubCatalogSyncService.serializeStoriesToJson(stories) }.getOrNull()
            ?: return
        prefs.edit().putString(KEY_GH_STORIES_CACHE, serialized).apply()
    }

    fun loadSavedStoryIds(): Set<String> {
        val raw = prefs.getString(KEY_SAVED_STORIES, null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        }.getOrDefault(emptySet())
    }

    fun saveSavedStoryIds(ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        prefs.edit().putString(KEY_SAVED_STORIES, arr.toString()).apply()
    }

    fun loadProgressMap(): Map<String, EpisodeProgress> {
        val raw = prefs.getString(KEY_EPISODE_PROGRESS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val item = obj.getJSONObject(key)
                    put(
                        key,
                        EpisodeProgress(
                            episodeId = item.getString("episodeId"),
                            storyId = item.getString("storyId"),
                            positionSeconds = item.getInt("positionSeconds"),
                            durationSeconds = item.getInt("durationSeconds"),
                            completed = item.getBoolean("completed"),
                            lastPlayedAt = item.getLong("lastPlayedAt")
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveProgressMap(progressMap: Map<String, EpisodeProgress>) {
        val obj = JSONObject()
        progressMap.forEach { (key, value) ->
            val item = JSONObject().apply {
                put("episodeId", value.episodeId)
                put("storyId", value.storyId)
                put("positionSeconds", value.positionSeconds)
                put("durationSeconds", value.durationSeconds)
                put("completed", value.completed)
                put("lastPlayedAt", value.lastPlayedAt)
            }
            obj.put(key, item)
        }
        prefs.edit().putString(KEY_EPISODE_PROGRESS, obj.toString()).apply()
    }

    fun loadHistory(): List<ListeningHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    add(
                        ListeningHistoryEntry(
                            storyId = item.getString("storyId"),
                            episodeId = item.getString("episodeId"),
                            playedAt = item.getLong("playedAt")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(entries: List<ListeningHistoryEntry>) {
        val arr = JSONArray()
        entries.take(50).forEach { entry ->
            val obj = JSONObject().apply {
                put("storyId", entry.storyId)
                put("episodeId", entry.episodeId)
                put("playedAt", entry.playedAt)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadUserComments(): Map<String, List<StoryComment>> {
        val raw = prefs.getString(KEY_COMMENTS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val storyId = keys.next()
                    val arr = obj.getJSONArray(storyId)
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            val item = arr.getJSONObject(i)
                            add(
                                StoryComment(
                                    id = item.getString("id"),
                                    storyId = item.getString("storyId"),
                                    author = item.getString("author"),
                                    content = item.getString("content"),
                                    createdAtText = item.getString("createdAtText")
                                )
                            )
                        }
                    }
                    put(storyId, list)
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveUserComments(commentsByStory: Map<String, List<StoryComment>>) {
        val obj = JSONObject()
        commentsByStory.forEach { (storyId, list) ->
            val arr = JSONArray()
            list.forEach { comment ->
                arr.put(
                    JSONObject().apply {
                        put("id", comment.id)
                        put("storyId", comment.storyId)
                        put("author", comment.author)
                        put("content", comment.content)
                        put("createdAtText", comment.createdAtText)
                    }
                )
            }
            obj.put(storyId, arr)
        }
        prefs.edit().putString(KEY_COMMENTS, obj.toString()).apply()
    }

    fun getCatalogSeedVersion(): Int = prefs.getInt(KEY_CATALOG_SEED_VERSION, 0)

    fun setCatalogSeedVersion(version: Int) {
        prefs.edit().putInt(KEY_CATALOG_SEED_VERSION, version).apply()
    }

    fun loadDeletedStoryIds(): Set<String> {
        val raw = prefs.getString(KEY_DELETED_STORY_IDS, null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        }.getOrDefault(emptySet())
    }

    fun addDeletedStoryId(storyId: String) {
        val updated = loadDeletedStoryIds() + storyId
        saveDeletedStoryIds(updated)
    }

    fun clearDeletedStoryId(storyId: String) {
        val current = loadDeletedStoryIds()
        if (storyId in current) {
            saveDeletedStoryIds(current - storyId)
        }
    }

    private fun saveDeletedStoryIds(ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        prefs.edit().putString(KEY_DELETED_STORY_IDS, arr.toString()).apply()
    }

    companion object {
        private const val KEY_SAVED_STORIES = "saved_story_ids"
        private const val KEY_EPISODE_PROGRESS = "episode_progress"
        private const val KEY_HISTORY = "listening_history"
        private const val KEY_COMMENTS = "user_comments"
        private const val KEY_GH_USERNAME = "github_sync_username"
        private const val KEY_GH_REPO = "github_sync_repo"
        private const val KEY_GH_BRANCH = "github_sync_branch"
        private const val KEY_GH_PAT = "github_sync_pat"
        private const val KEY_GH_STORIES_CACHE = "github_stories_cache_v1"
        private const val KEY_CATALOG_SEED_VERSION = "catalog_seed_version"
        private const val KEY_DELETED_STORY_IDS = "deleted_builtin_story_ids"
    }
}
