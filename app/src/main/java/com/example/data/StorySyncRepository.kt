package com.example.data

import com.example.R
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.EpisodeProgress
import com.example.model.GitHubSyncConfig
import com.example.model.ListeningHistoryEntry
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.StoryComment
import com.example.model.TtsEngineType
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class PublishEpisodeDraftInput(
    val draftId: String,
    val number: Int,
    val title: String,
    val durationSeconds: Int,
    val paragraphs: List<String>,
    val audioSourceLabel: String?,
    val narrationEngine: TtsEngineType,
    val voiceSpeed: Float,
    val voicePitch: Float,
    val audioUrl: String? = null
)

class StorySyncRepository(
    private val db: FirebaseFirestore
) {
    private val auth = Firebase.auth

    private val coverDrawableMap: Map<String, Int> = mapOf(
        "img_hero_ban_muong_1796315578030" to R.drawable.img_hero_ban_muong_1796315578030,
        "img_cover_gieng_co_1796315594778" to R.drawable.img_cover_gieng_co_1796315594778,
        "img_cover_deo_da_1796315595112" to R.drawable.img_cover_deo_da_1796315595112,
        "img_cover_phong_404_1796315596387" to R.drawable.img_cover_phong_404_1796315596387
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Vui lòng đăng nhập Google để đồng bộ dữ liệu.")
    }

    private fun storiesCol(uid: String) =
        db.collection("users").document(uid).collection("stories")

    private fun episodesCol(uid: String) =
        db.collection("users").document(uid).collection("episodes")

    private fun progressCol(uid: String) =
        db.collection("users").document(uid).collection("progress")

    private fun bookmarksCol(uid: String) =
        db.collection("users").document(uid).collection("bookmarks")

    private fun historyCol(uid: String) =
        db.collection("users").document(uid).collection("history")

    private fun commentsCol(uid: String) =
        db.collection("users").document(uid).collection("comments")

    private fun githubCatalogConfigDoc() =
        db.collection("app_config").document("github_catalog")

    fun observePublicGitHubConfig(): Flow<GitHubSyncConfig?> = flow {
        requireUserId()
        emitAll(
            githubCatalogConfigDoc()
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    val dto = snapshot.toObject(FirestoreGitHubCatalogConfigDto::class.java)
                        ?: return@map null
                    if (dto.username.isBlank() || dto.repoName.isBlank()) return@map null
                    GitHubSyncConfig(
                        username = dto.username,
                        repoName = dto.repoName,
                        branch = dto.branch.ifBlank { "main" },
                        personalAccessToken = ""
                    )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(null)
                }
        )
    }

    suspend fun savePublicGitHubConfig(config: GitHubSyncConfig): Result<Unit> {
        val docPath = "app_config/github_catalog"
        return try {
            requireUserId()
            if (!config.isReadConfigured) return Result.success(Unit)
            // Strictly persist ONLY public repository coordinates; NEVER store PAT in Firestore.
            githubCatalogConfigDoc().set(
                mapOf(
                    "username" to config.cleanUsername.take(80),
                    "repoName" to config.cleanRepoName.take(120),
                    "branch" to config.cleanBranch.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedCatalogIfEmpty(localStore: StoryPreferencesStore): Result<Unit> {
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stories"
        return try {
            val uid = requireUserId()
            currentPath = "users/$uid/stories"
            val existingSample = storiesCol(uid).limit(1).get().await()
            val deletedIds = localStore.loadDeletedStoryIds()

            val pendingOps = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()
            val updateOps = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()

            if (existingSample.isEmpty) {
                StoryCatalog.stories.forEach { story ->
                    if (story.id in deletedIds) return@forEach
                    val storyRef = storiesCol(uid).document(story.id)
                    val storyPayload = buildSeedStoryPayload(story)
                    pendingOps += storyRef to storyPayload

                    story.episodes.forEach { ep ->
                        val epRef = episodesCol(uid).document(ep.id)
                        pendingOps += epRef to buildSeedEpisodePayload(ep)
                    }
                }

                // Migrate any pre-existing local bookmarks/progress/history/comments on first cloud sync
                localStore.loadSavedStoryIds().take(40).forEach { storyId ->
                    if (isValidFirestoreId(storyId)) {
                        pendingOps += bookmarksCol(uid).document(storyId) to mapOf(
                            "storyId" to storyId,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    }
                }

                localStore.loadProgressMap().values.take(60).forEach { prog ->
                    if (isValidFirestoreId(prog.episodeId) && isValidFirestoreId(prog.storyId)) {
                        pendingOps += progressCol(uid).document(prog.episodeId) to mapOf(
                            "storyId" to prog.storyId,
                            "episodeId" to prog.episodeId,
                            "positionSeconds" to prog.positionSeconds.coerceIn(0, 43200).toLong(),
                            "durationSeconds" to prog.durationSeconds.coerceIn(1, 43200).toLong(),
                            "completed" to prog.completed,
                            "lastPlayedAt" to prog.lastPlayedAt.coerceAtLeast(0L),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                }

                localStore.loadHistory().take(40).forEach { entry ->
                    if (isValidFirestoreId(entry.episodeId) && isValidFirestoreId(entry.storyId)) {
                        pendingOps += historyCol(uid).document(entry.episodeId) to mapOf(
                            "storyId" to entry.storyId,
                            "episodeId" to entry.episodeId,
                            "playedAt" to entry.playedAt.coerceAtLeast(0L),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                }

                val existingComments = commentsCol(uid).limit(1).get().await()
                if (existingComments.isEmpty) {
                    StoryCatalog.initialComments.values.flatten().forEach { comment ->
                        val cid = comment.id.takeIf(::isValidFirestoreId) ?: "c_${shortUuid()}"
                        pendingOps += commentsCol(uid).document(cid) to mapOf(
                            "storyId" to comment.storyId,
                            "author" to comment.author.take(60),
                            "content" to comment.content.take(1000),
                            "createdAtText" to comment.createdAtText.take(40),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                    localStore.loadUserComments().values.flatten().take(40).forEach { comment ->
                        val cid = "uc_${shortUuid()}"
                        if (isValidFirestoreId(comment.storyId) && comment.content.isNotBlank()) {
                            pendingOps += commentsCol(uid).document(cid) to mapOf(
                                "storyId" to comment.storyId,
                                "author" to comment.author.ifBlank { "Thính giả ẩn danh" }.take(60),
                                "content" to comment.content.take(1000),
                                "createdAtText" to comment.createdAtText.ifBlank { "Đã đồng bộ" }.take(40),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        }
                    }
                }
            } else if (localStore.getCatalogSeedVersion() < CATALOG_SEED_VERSION) {
                val existingStoriesSnap = storiesCol(uid).get().await()
                val existingStoryIds = existingStoriesSnap.documents.map { it.id }.toSet()

                val existingEpisodesSnap = episodesCol(uid).get().await()
                val existingEpDtos = existingEpisodesSnap.toObjects(
                    FirestoreEpisodeDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                val existingEpIds = existingEpDtos.map { it.id }.toSet()
                val existingDurationsByStory = existingEpDtos
                    .groupBy { it.storyId }
                    .mapValues { (_, list) -> list.sumOf { it.durationSeconds.toInt().coerceAtLeast(1) } }

                val existingCommentIds = commentsCol(uid).get().await().documents.map { it.id }.toSet()

                StoryCatalog.stories.forEach { story ->
                    if (story.id in deletedIds) return@forEach
                    if (story.id !in existingStoryIds) {
                        pendingOps += storiesCol(uid).document(story.id) to buildSeedStoryPayload(story)
                    }
                    var addedDuration = 0
                    story.episodes.forEach { ep ->
                        if (ep.id !in existingEpIds) {
                            pendingOps += episodesCol(uid).document(ep.id) to buildSeedEpisodePayload(ep)
                            addedDuration += ep.durationSeconds.coerceAtLeast(1)
                        }
                    }
                    if (story.id in existingStoryIds && addedDuration > 0) {
                        val updatedTotal = (existingDurationsByStory[story.id] ?: 0) + addedDuration
                        updateOps += storiesCol(uid).document(story.id) to mapOf(
                            "totalDurationSeconds" to updatedTotal.toLong(),
                            "badgeText" to story.badgeText.take(30),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                }

                StoryCatalog.initialComments.values.flatten().forEach { comment ->
                    val cid = comment.id.takeIf(::isValidFirestoreId) ?: return@forEach
                    if (cid !in existingCommentIds && comment.storyId !in deletedIds) {
                        pendingOps += commentsCol(uid).document(cid) to mapOf(
                            "storyId" to comment.storyId,
                            "author" to comment.author.take(60),
                            "content" to comment.content.take(1000),
                            "createdAtText" to comment.createdAtText.take(40),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                }
            } else {
                return Result.success(Unit)
            }

            // Commit stories before episodes in chunks under Firestore's 500-operation limit per batch
            val storySetOps = pendingOps.filter { it.first.path.contains("/stories/") }
            val otherSetOps = pendingOps.filterNot { it.first.path.contains("/stories/") }
            val allSetAndUpdate = (storySetOps + otherSetOps).map { true to it } + updateOps.map { false to it }
            allSetAndUpdate.chunked(350).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (isSet, pair) ->
                    if (isSet) batch.set(pair.first, pair.second)
                    else batch.update(pair.first, pair.second)
                }
                batch.commit().await()
            }

            localStore.setCatalogSeedVersion(CATALOG_SEED_VERSION)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    private fun buildSeedStoryPayload(story: Story): Map<String, Any> = mapOf(
        "title" to story.title.trim().ifEmpty { "Truyện đêm khuya" }.take(140),
        "subtitle" to story.subtitle.trim().take(200),
        "category" to story.category.name,
        "narrator" to story.narrator.trim().ifEmpty { "Charon" }.take(60),
        "badgeText" to story.badgeText.trim().ifEmpty { "Full" }.take(30),
        "synopsis" to story.synopsis.trim().take(1500),
        "tags" to story.tags.map { it.trim() }.filter { it.isNotEmpty() }.take(12),
        "artwork" to story.artwork.name,
        "coverDrawableName" to story.coverDrawableName?.take(120),
        "featured" to story.isFeatured,
        "listenCount" to story.listenCount.coerceIn(0L, 100_000_000L),
        "totalDurationSeconds" to story.episodes.sumOf { it.durationSeconds }.coerceIn(0, 86400).toLong(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

    private fun buildSeedEpisodePayload(ep: Episode): Map<String, Any> = mapOf(
        "storyId" to ep.storyId,
        "number" to ep.number.toLong(),
        "title" to ep.title.take(160),
        "durationSeconds" to ep.durationSeconds.coerceIn(1, 43200).toLong(),
        "paragraphs" to ep.paragraphs.take(60),
        "audioSourceLabel" to "Giọng Charon",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun observeStories(): Flow<List<Story>> = flow {
        val uid = requireUserId()
        val storiesPath = "users/$uid/stories"
        val episodesPath = "users/$uid/episodes"

        val storyStream = storiesCol(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreStoryDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapAndRethrowIfNeeded(error, uid, storiesPath)
            }

        val episodeStream = episodesCol(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FirestoreEpisodeDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapAndRethrowIfNeeded(error, uid, episodesPath)
            }

        emitAll(
            combine(storyStream, episodeStream) { storyDtos, episodeDtos ->
                val episodesByStory = episodeDtos
                    .map { epDto ->
                        val engine = TtsEngineType.fromRaw(epDto.narrationEngine, epDto.audioSourceLabel)
                        Episode(
                            id = epDto.id,
                            storyId = epDto.storyId,
                            number = epDto.number.toInt().coerceAtLeast(1),
                            title = epDto.title,
                            durationSeconds = epDto.durationSeconds.toInt().coerceAtLeast(1),
                            paragraphs = epDto.paragraphs.ifEmpty { listOf("Chưa có lời thoại.") },
                            audioSourceLabel = epDto.audioSourceLabel,
                            narrationEngine = engine,
                            voiceSpeed = (epDto.voiceSpeed?.toFloat() ?: 1.0f).coerceIn(0.6f, 1.5f),
                            voicePitch = (epDto.voicePitch?.toFloat() ?: 1.0f).coerceIn(0.5f, 1.3f),
                            audioUrl = epDto.audioUrl
                        )
                    }
                    .groupBy { it.storyId }
                    .mapValues { (_, eps) -> eps.sortedBy { it.number } }

                val seedOrder = StoryCatalog.stories.mapIndexed { idx, s -> s.id to idx }.toMap()

                storyDtos
                    .map { dto ->
                        val cat = StoryCategory.entries.firstOrNull { it.name == dto.category }
                            ?: StoryCategory.FOLKLORE
                        val art = ArtworkStyle.entries.firstOrNull { it.name == dto.artwork }
                            ?: ArtworkStyle.RIVER_SHRINE
                        val coverRes = dto.coverDrawableName?.let { coverDrawableMap[it] }
                            ?: StoryCatalog.findStory(dto.id)?.coverDrawableRes
                        val epList = episodesByStory[dto.id].orEmpty()

                        Story(
                            id = dto.id,
                            title = dto.title,
                            subtitle = dto.subtitle,
                            category = cat,
                            narrator = dto.narrator.ifBlank { "Charon" },
                            listenCount = dto.listenCount.coerceAtLeast(0L),
                            badgeText = dto.badgeText.ifBlank { "Full" },
                            synopsis = dto.synopsis,
                            tags = dto.tags,
                            artwork = art,
                            coverDrawableRes = coverRes,
                            episodes = epList,
                            isFeatured = dto.featured,
                            coverDrawableName = dto.coverDrawableName,
                            totalDurationSecondsOverride = dto.totalDurationSeconds.toInt().coerceAtLeast(0)
                        )
                    }
                    .sortedWith(
                        compareBy<Story> { !it.isFeatured }
                            .thenBy { seedOrder[it.id] ?: -1 }
                            .thenByDescending { it.listenCount }
                    )
            }
        )
    }

    fun observeBookmarks(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            bookmarksCol(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreBookmarkDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.storyId.ifBlank { it.id } }.toSet()
                }
                .catch { error -> unwrapAndRethrowIfNeeded(error, uid, path) }
        )
    }

    fun observeProgress(): Flow<Map<String, EpisodeProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/progress"
        emitAll(
            progressCol(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreProgressDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associate { dto ->
                        val epId = dto.episodeId.ifBlank { dto.id }
                        epId to EpisodeProgress(
                            episodeId = epId,
                            storyId = dto.storyId,
                            positionSeconds = dto.positionSeconds.toInt().coerceAtLeast(0),
                            durationSeconds = dto.durationSeconds.toInt().coerceAtLeast(1),
                            completed = dto.completed,
                            lastPlayedAt = dto.lastPlayedAt
                        )
                    }
                }
                .catch { error -> unwrapAndRethrowIfNeeded(error, uid, path) }
        )
    }

    fun observeHistory(): Flow<List<ListeningHistoryEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/history"
        emitAll(
            historyCol(uid)
                .orderBy("playedAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreHistoryDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { dto ->
                        ListeningHistoryEntry(
                            storyId = dto.storyId,
                            episodeId = dto.episodeId.ifBlank { dto.id },
                            playedAt = dto.playedAt
                        )
                    }
                }
                .catch { error -> unwrapAndRethrowIfNeeded(error, uid, path) }
        )
    }

    fun observeComments(): Flow<Map<String, List<StoryComment>>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/comments"
        emitAll(
            commentsCol(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreCommentDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { dto ->
                        StoryComment(
                            id = dto.id,
                            storyId = dto.storyId,
                            author = dto.author,
                            content = dto.content,
                            createdAtText = dto.createdAtText
                        )
                    }.groupBy { it.storyId }
                }
                .catch { error -> unwrapAndRethrowIfNeeded(error, uid, path) }
        )
    }

    suspend fun incrementListenCount(storyId: String, fallbackStory: Story? = null): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stories/$storyId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId)) { "Mã truyện không hợp lệ." }
            val ref = storiesCol(uid).document(storyId)
            docPath = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "listenCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val seedStory = fallbackStory ?: StoryCatalog.findStory(storyId)
                if (seedStory != null) {
                    val payload = buildSeedStoryPayload(
                        seedStory.copy(listenCount = (seedStory.listenCount + 1L).coerceAtMost(100_000_000L))
                    )
                    ref.set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncResolvedAudioDuration(
        storyId: String,
        episodeId: String,
        actualDurationSeconds: Int,
        audioSourceLabel: String,
        currentStoryEpisodes: List<Episode>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/episodes/$episodeId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId) && isValidFirestoreId(episodeId)) {
                "Mã truyện hoặc tập không hợp lệ."
            }
            val epRef = episodesCol(uid).document(episodeId)
            val storyRef = storiesCol(uid).document(storyId)
            docPath = epRef.path
            if (!epRef.get().await().exists() || !storyRef.get().await().exists()) {
                return Result.success(Unit)
            }
            val safeDuration = actualDurationSeconds.coerceIn(1, 43200)
            val safeLabel = audioSourceLabel.trim().take(160).ifEmpty { "Giọng Charon" }
            val newTotalDuration = currentStoryEpisodes
                .map { if (it.id == episodeId) safeDuration else it.durationSeconds }
                .sum()
                .coerceIn(0, 86400)

            val batch = db.batch()
            batch.update(
                epRef,
                mapOf(
                    "durationSeconds" to safeDuration.toLong(),
                    "audioSourceLabel" to safeLabel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                storyRef,
                mapOf(
                    "totalDurationSeconds" to newTotalDuration.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEpisodeAudioAndDetails(
        storyId: String,
        episodeId: String,
        title: String,
        durationSeconds: Int,
        paragraphs: List<String>,
        audioSourceLabel: String?,
        currentStoryEpisodes: List<Episode>,
        narrationEngine: TtsEngineType? = null,
        voiceSpeed: Float? = null,
        voicePitch: Float? = null,
        audioUrl: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/episodes/$episodeId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId) && isValidFirestoreId(episodeId)) {
                "Mã tập truyện không hợp lệ."
            }
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 160) {
                "Tiêu đề tập phải từ 1 đến 160 ký tự."
            }
            val cleanParagraphs = paragraphs.map { it.trim() }.filter { it.isNotEmpty() }.take(60)
            require(cleanParagraphs.isNotEmpty()) {
                "Nội dung lời truyện không được để trống."
            }
            val safeDuration = durationSeconds.coerceIn(1, 43200)
            val newTotal = currentStoryEpisodes
                .map { if (it.id == episodeId) safeDuration else it.durationSeconds }
                .sum()
                .coerceIn(0, 86400)

            val epRef = episodesCol(uid).document(episodeId)
            val storyRef = storiesCol(uid).document(storyId)
            docPath = epRef.path

            val epUpdate = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "durationSeconds" to safeDuration.toLong(),
                "paragraphs" to cleanParagraphs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!audioSourceLabel.isNullOrBlank()) {
                epUpdate["audioSourceLabel"] = audioSourceLabel.trim().take(160)
            }
            if (narrationEngine != null) {
                epUpdate["narrationEngine"] = narrationEngine.name
            }
            if (voiceSpeed != null) {
                epUpdate["voiceSpeed"] = voiceSpeed.coerceIn(0.6f, 1.5f).toDouble()
            }
            if (voicePitch != null) {
                epUpdate["voicePitch"] = voicePitch.coerceIn(0.5f, 1.3f).toDouble()
            }
            val safeAudioUrl = audioUrl?.trim()?.take(500)?.takeIf { it.startsWith("https://") }
            if (safeAudioUrl != null) {
                epUpdate["audioUrl"] = safeAudioUrl
            }

            val batch = db.batch()
            batch.update(epRef, epUpdate)
            batch.update(
                storyRef,
                mapOf(
                    "totalDurationSeconds" to newTotal.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createEpisodeForStory(
        storyId: String,
        title: String,
        durationSeconds: Int,
        paragraphs: List<String>,
        audioSourceLabel: String?,
        currentStoryEpisodes: List<Episode>,
        narrationEngine: TtsEngineType = TtsEngineType.GEMINI_CHARON,
        voiceSpeed: Float = 1.0f,
        voicePitch: Float = 1.0f
    ): Result<Episode> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/episodes"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId)) { "Mã truyện không hợp lệ." }
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 160) {
                "Tiêu đề tập phải từ 1 đến 160 ký tự."
            }
            val cleanParagraphs = paragraphs.map { it.trim() }.filter { it.isNotEmpty() }.take(60)
            require(cleanParagraphs.isNotEmpty()) {
                "Lời kể của tập mới không được để trống."
            }

            val nextNumber = ((currentStoryEpisodes.maxOfOrNull { it.number } ?: 0) + 1).coerceIn(1, 500)
            val safeDuration = durationSeconds.coerceIn(1, 43200)
            val epId = "ep_${shortUuid()}"
            val newTotal = (currentStoryEpisodes.sumOf { it.durationSeconds } + safeDuration)
                .coerceIn(0, 86400)

            val epRef = episodesCol(uid).document(epId)
            val storyRef = storiesCol(uid).document(storyId)
            docPath = epRef.path

            val safeLabel = audioSourceLabel?.trim()?.take(160)?.ifEmpty { null } ?: narrationEngine.label
            val safeSpeed = voiceSpeed.coerceIn(0.6f, 1.5f)
            val safePitch = voicePitch.coerceIn(0.5f, 1.3f)
            val epPayload = mapOf(
                "storyId" to storyId,
                "number" to nextNumber.toLong(),
                "title" to cleanTitle,
                "durationSeconds" to safeDuration.toLong(),
                "paragraphs" to cleanParagraphs,
                "audioSourceLabel" to safeLabel,
                "narrationEngine" to narrationEngine.name,
                "voiceSpeed" to safeSpeed.toDouble(),
                "voicePitch" to safePitch.toDouble(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(epRef, epPayload)
            batch.update(
                storyRef,
                mapOf(
                    "totalDurationSeconds" to newTotal.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(
                Episode(
                    id = epId,
                    storyId = storyId,
                    number = nextNumber,
                    title = cleanTitle,
                    durationSeconds = safeDuration,
                    paragraphs = cleanParagraphs,
                    audioSourceLabel = safeLabel,
                    narrationEngine = narrationEngine,
                    voiceSpeed = safeSpeed,
                    voicePitch = safePitch
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishGeneratedStory(
        title: String,
        subtitle: String,
        category: StoryCategory,
        synopsis: String,
        tags: List<String>,
        badgeText: String,
        episodesInput: List<PublishEpisodeDraftInput>,
        customStoryId: String? = null,
        episodeIdOverrides: Map<String, String> = emptyMap(),
        narratorName: String = "Charon"
    ): Result<Pair<Story, Map<String, String>>> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stories"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifEmpty { "Truyện ma đêm khuya" }.take(140)
            val cleanSubtitle = subtitle.trim().ifEmpty { "Tác phẩm Studio Sáng Tạo" }.take(200)
            val cleanSynopsis = synopsis.trim().ifEmpty { "Kịch bản tâm linh dành riêng cho giờ khuya." }.take(1500)
            val safeCategory = if (category == StoryCategory.ALL) StoryCategory.FOLKLORE else category
            val safeTags = tags.map { it.trim().removePrefix("#") }.filter { it.isNotEmpty() }.take(12)
                .ifEmpty { listOf("Đêm khuya", "Tâm linh") }
            val safeBadge = badgeText.trim().take(30).ifEmpty { "Mới" }
            val safeNarrator = narratorName.trim().take(60).ifEmpty { "Charon" }
            require(episodesInput.isNotEmpty()) { "Cần ít nhất 1 tập để xuất bản." }

            val storyId = customStoryId?.takeIf(::isValidFirestoreId) ?: "story_creator_${shortUuid()}"
            val storyRef = storiesCol(uid).document(storyId)
            docPath = storyRef.path

            val artworkForCategory = when (safeCategory) {
                StoryCategory.FOLKLORE -> ArtworkStyle.WELL
                StoryCategory.TRUE_SPIRITUAL -> ArtworkStyle.HERO_BAN_MUONG
                StoryCategory.URBAN_MYSTERY -> ArtworkStyle.ROOM_404
                StoryCategory.BEDTIME_STRANGE -> ArtworkStyle.MOUNTAIN_PASS
                StoryCategory.ALL -> ArtworkStyle.RIVER_SHRINE
            }

            val draftIdToRealEpisodeId = mutableMapOf<String, String>()
            val createdEpisodes = mutableListOf<Episode>()
            val batch = db.batch()

            var totalDur = 0
            episodesInput.take(20).forEachIndexed { idx, epInput ->
                val epId = episodeIdOverrides[epInput.draftId]?.takeIf(::isValidFirestoreId)
                    ?: "ep_creator_${shortUuid()}"
                draftIdToRealEpisodeId[epInput.draftId] = epId
                val cleanEpTitle = epInput.title.trim().ifEmpty { "Tập ${idx + 1}" }.take(160)
                val cleanParagraphs = epInput.paragraphs.map { it.trim() }.filter { it.isNotEmpty() }.take(60)
                    .ifEmpty { listOf("Đêm nay sương xuống lạnh buốt...") }
                val safeDuration = epInput.durationSeconds.coerceIn(15, 43200)
                totalDur += safeDuration
                val safeSpeed = epInput.voiceSpeed.coerceIn(0.6f, 1.5f)
                val safePitch = epInput.voicePitch.coerceIn(0.5f, 1.3f)
                val safeLabel = epInput.audioSourceLabel?.trim()?.take(160)?.ifEmpty { null }
                    ?: epInput.narrationEngine.label
                val safeAudioUrl = epInput.audioUrl?.trim()?.take(500)
                    ?.takeIf { it.startsWith("https://") }

                val epRef = episodesCol(uid).document(epId)
                val epPayload = mutableMapOf<String, Any>(
                    "storyId" to storyId,
                    "number" to (idx + 1).toLong(),
                    "title" to cleanEpTitle,
                    "durationSeconds" to safeDuration.toLong(),
                    "paragraphs" to cleanParagraphs,
                    "audioSourceLabel" to safeLabel,
                    "narrationEngine" to epInput.narrationEngine.name,
                    "voiceSpeed" to safeSpeed.toDouble(),
                    "voicePitch" to safePitch.toDouble(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeAudioUrl != null) {
                    epPayload["audioUrl"] = safeAudioUrl
                }
                batch.set(epRef, epPayload)
                createdEpisodes += Episode(
                    id = epId,
                    storyId = storyId,
                    number = idx + 1,
                    title = cleanEpTitle,
                    durationSeconds = safeDuration,
                    paragraphs = cleanParagraphs,
                    audioSourceLabel = safeLabel,
                    narrationEngine = epInput.narrationEngine,
                    voiceSpeed = safeSpeed,
                    voicePitch = safePitch,
                    audioUrl = safeAudioUrl
                )
            }

            batch.set(
                storyRef,
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to cleanSubtitle,
                    "category" to safeCategory.name,
                    "narrator" to safeNarrator,
                    "badgeText" to safeBadge,
                    "synopsis" to cleanSynopsis,
                    "tags" to safeTags,
                    "artwork" to artworkForCategory.name,
                    "featured" to false,
                    "listenCount" to 0L,
                    "totalDurationSeconds" to totalDur.coerceIn(0, 86400).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            val createdStory = Story(
                id = storyId,
                title = cleanTitle,
                subtitle = cleanSubtitle,
                category = safeCategory,
                narrator = safeNarrator,
                listenCount = 0L,
                badgeText = safeBadge,
                synopsis = cleanSynopsis,
                tags = safeTags,
                artwork = artworkForCategory,
                coverDrawableRes = null,
                episodes = createdEpisodes
            )
            Result.success(createdStory to draftIdToRealEpisodeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStoryAndEpisodes(storyId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stories/$storyId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId)) { "Mã truyện không hợp lệ." }
            val storyRef = storiesCol(uid).document(storyId)
            docPath = storyRef.path

            val epSnap = episodesCol(uid).whereEqualTo("storyId", storyId).get().await()
            val progSnap = progressCol(uid).whereEqualTo("storyId", storyId).get().await()
            val histSnap = historyCol(uid).whereEqualTo("storyId", storyId).get().await()
            val commentSnap = commentsCol(uid).whereEqualTo("storyId", storyId).get().await()

            val refs = buildList {
                add(storyRef)
                add(bookmarksCol(uid).document(storyId))
                epSnap.documents.forEach { add(it.reference) }
                progSnap.documents.forEach { add(it.reference) }
                histSnap.documents.forEach { add(it.reference) }
                commentSnap.documents.forEach { add(it.reference) }
            }

            refs.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEpisode(
        storyId: String,
        episodeId: String,
        currentStoryEpisodes: List<Episode>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/episodes/$episodeId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId) && isValidFirestoreId(episodeId)) {
                "Mã tập truyện không hợp lệ."
            }
            val newTotal = currentStoryEpisodes
                .filterNot { it.id == episodeId }
                .sumOf { it.durationSeconds }
                .coerceIn(0, 86400)

            val epRef = episodesCol(uid).document(episodeId)
            val storyRef = storiesCol(uid).document(storyId)
            docPath = epRef.path

            val batch = db.batch()
            batch.delete(epRef)
            batch.update(
                storyRef,
                mapOf(
                    "totalDurationSeconds" to newTotal.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStoryDetails(
        storyId: String,
        title: String,
        subtitle: String,
        category: StoryCategory,
        badgeText: String,
        synopsis: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stories/$storyId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId)) { "Mã truyện không hợp lệ." }
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 140) {
                "Tên truyện phải từ 1 đến 140 ký tự."
            }
            val safeCategory = if (category == StoryCategory.ALL) StoryCategory.FOLKLORE else category
            val safeBadge = badgeText.trim().take(30).ifEmpty { "Full" }
            val ref = storiesCol(uid).document(storyId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to subtitle.trim().take(200),
                    "category" to safeCategory.name,
                    "badgeText" to safeBadge,
                    "synopsis" to synopsis.trim().take(1500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createCustomStudioStory(
        title: String,
        paragraphs: List<String>,
        estimatedDurationSeconds: Int
    ): Result<Pair<Story, Episode>> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stories"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifEmpty { "Lời kể bên hiên nhà tối đèn" }.take(140)
            val cleanParagraphs = paragraphs.map { it.trim() }.filter { it.isNotEmpty() }.take(60)
            require(cleanParagraphs.isNotEmpty()) { "Nội dung kịch bản trống." }
            val safeDuration = estimatedDurationSeconds.coerceIn(15, 43200)

            val suffix = shortUuid()
            val storyId = "story_studio_$suffix"
            val episodeId = "ep_studio_$suffix"

            val storyRef = storiesCol(uid).document(storyId)
            val epRef = episodesCol(uid).document(episodeId)
            docPath = storyRef.path

            val storyPayload = mapOf(
                "title" to cleanTitle,
                "subtitle" to "Tác phẩm phòng thu giọng Charon",
                "category" to StoryCategory.FOLKLORE.name,
                "narrator" to "Charon",
                "badgeText" to "Mới",
                "synopsis" to "Kịch bản tâm linh được sáng tác và đồng bộ trực tiếp từ Phòng thu lời kể Bắc Bộ, phát độc quyền bằng giọng trầm Charon.",
                "tags" to listOf("Phòng thu", "Charon", "Bắc Bộ"),
                "artwork" to ArtworkStyle.RIVER_SHRINE.name,
                "featured" to false,
                "listenCount" to 0L,
                "totalDurationSeconds" to safeDuration.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val epPayload = mapOf(
                "storyId" to storyId,
                "number" to 1L,
                "title" to "Tập 1: $cleanTitle".take(160),
                "durationSeconds" to safeDuration.toLong(),
                "paragraphs" to cleanParagraphs,
                "audioSourceLabel" to "Giọng Charon • Phòng thu",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(storyRef, storyPayload)
            batch.set(epRef, epPayload)
            batch.commit().await()

            val ep = Episode(
                id = episodeId,
                storyId = storyId,
                number = 1,
                title = "Tập 1: $cleanTitle".take(160),
                durationSeconds = safeDuration,
                paragraphs = cleanParagraphs,
                audioSourceLabel = "Giọng Charon • Phòng thu"
            )
            val story = Story(
                id = storyId,
                title = cleanTitle,
                subtitle = "Tác phẩm phòng thu giọng Charon",
                category = StoryCategory.FOLKLORE,
                narrator = "Charon",
                listenCount = 0L,
                badgeText = "Mới",
                synopsis = "Kịch bản tâm linh được sáng tác và đồng bộ trực tiếp từ Phòng thu lời kể Bắc Bộ, phát độc quyền bằng giọng trầm Charon.",
                tags = listOf("Phòng thu", "Charon", "Bắc Bộ"),
                artwork = ArtworkStyle.RIVER_SHRINE,
                coverDrawableRes = null,
                episodes = listOf(ep)
            )
            Result.success(story to ep)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(storyId: String, currentlySaved: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$storyId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId)) { "Mã truyện không hợp lệ." }
            val ref = bookmarksCol(uid).document(storyId)
            docPath = ref.path
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "storyId" to storyId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertProgress(progress: EpisodeProgress): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/progress/${progress.episodeId}"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(progress.episodeId) && isValidFirestoreId(progress.storyId))
            val ref = progressCol(uid).document(progress.episodeId)
            docPath = ref.path
            val pos = progress.positionSeconds.coerceIn(0, 43200).toLong()
            val dur = progress.durationSeconds.coerceIn(1, 43200).toLong()
            val playedAt = progress.lastPlayedAt.coerceAtLeast(0L)
            db.runTransaction { tx ->
                val existing = tx.get(ref)
                if (existing.exists()) {
                    tx.update(
                        ref,
                        mapOf(
                            "positionSeconds" to pos,
                            "durationSeconds" to dur,
                            "completed" to progress.completed,
                            "lastPlayedAt" to playedAt,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        ref,
                        mapOf(
                            "storyId" to progress.storyId,
                            "episodeId" to progress.episodeId,
                            "positionSeconds" to pos,
                            "durationSeconds" to dur,
                            "completed" to progress.completed,
                            "lastPlayedAt" to playedAt,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordHistory(storyId: String, episodeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/history/$episodeId"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId) && isValidFirestoreId(episodeId))
            val ref = historyCol(uid).document(episodeId)
            docPath = ref.path
            val nowMs = System.currentTimeMillis()
            db.runTransaction { tx ->
                val existing = tx.get(ref)
                if (existing.exists()) {
                    tx.update(
                        ref,
                        mapOf(
                            "storyId" to storyId,
                            "playedAt" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        ref,
                        mapOf(
                            "storyId" to storyId,
                            "episodeId" to episodeId,
                            "playedAt" to nowMs,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addComment(storyId: String, author: String, content: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/comments"
        return try {
            val uid = requireUserId()
            require(isValidFirestoreId(storyId)) { "Mã truyện không hợp lệ." }
            val cleanContent = content.trim().take(1000)
            require(cleanContent.isNotEmpty()) { "Nội dung chia sẻ không được để trống." }
            val cleanAuthor = author.trim().ifEmpty { "Thính giả ẩn danh" }.take(60)
            val commentId = "uc_${shortUuid()}"
            val ref = commentsCol(uid).document(commentId)
            docPath = ref.path
            ref.set(
                mapOf(
                    "storyId" to storyId,
                    "author" to cleanAuthor,
                    "content" to cleanContent,
                    "createdAtText" to "Vừa xong",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private fun unwrapAndRethrowIfNeeded(error: Throwable, expectedUid: String, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    private fun shortUuid(): String = UUID.randomUUID().toString().replace("-", "").take(12)

    private fun isValidFirestoreId(id: String): Boolean =
        id.isNotEmpty() && id.length <= 128 && VALID_ID_REGEX.matches(id)

    companion object {
        private const val CATALOG_SEED_VERSION = 2
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
    }
}
