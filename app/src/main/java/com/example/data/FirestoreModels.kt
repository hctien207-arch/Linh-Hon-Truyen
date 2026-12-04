package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreStoryDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "FOLKLORE",
    val narrator: String = "Charon",
    val badgeText: String = "Full",
    val synopsis: String = "",
    val tags: List<String> = emptyList(),
    val artwork: String = "RIVER_SHRINE",
    val coverDrawableName: String? = null,
    val featured: Boolean = false,
    val listenCount: Long = 0L,
    val totalDurationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreEpisodeDto(
    @DocumentId val id: String = "",
    val storyId: String = "",
    val number: Long = 1L,
    val title: String = "",
    val durationSeconds: Long = 60L,
    val paragraphs: List<String> = emptyList(),
    val audioSourceLabel: String? = null,
    val narrationEngine: String? = null,
    val voiceSpeed: Double? = null,
    val voicePitch: Double? = null,
    val audioUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreGitHubCatalogConfigDto(
    val username: String = "",
    val repoName: String = "",
    val branch: String = "main",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreProgressDto(
    @DocumentId val id: String = "",
    val storyId: String = "",
    val episodeId: String = "",
    val positionSeconds: Long = 0L,
    val durationSeconds: Long = 1L,
    val completed: Boolean = false,
    val lastPlayedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreBookmarkDto(
    @DocumentId val id: String = "",
    val storyId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreHistoryDto(
    @DocumentId val id: String = "",
    val storyId: String = "",
    val episodeId: String = "",
    val playedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCommentDto(
    @DocumentId val id: String = "",
    val storyId: String = "",
    val author: String = "",
    val content: String = "",
    val createdAtText: String = "Vừa xong",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
