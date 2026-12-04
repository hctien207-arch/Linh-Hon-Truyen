package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientMixerState
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.ui.CatalogSyncState
import com.example.ui.FRIENDLY_CATALOG_EMPTY_OR_OFFLINE
import com.example.ui.components.StoryArtwork
import com.example.ui.theme.AshMuted
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.EmeraldSpirit
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText

@Composable
fun DiscoverScreen(
    featuredStory: Story?,
    stories: List<Story>,
    hasAnyStories: Boolean,
    selectedCategory: StoryCategory,
    searchQuery: String,
    ambientState: AmbientMixerState,
    syncState: CatalogSyncState,
    isCreatorMode: Boolean,
    isRefreshingCatalog: Boolean,
    githubCatalogError: String?,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onSelectCategory: (StoryCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenStory: (Story) -> Unit,
    onPlayFeatured: () -> Unit,
    onOpenAmbientMixer: () -> Unit,
    onOpenNarratorStudio: () -> Unit,
    onOpenAdminPinDialog: () -> Unit,
    onLockCreatorMode: () -> Unit,
    onRefreshClick: () -> Unit,
    onRetrySync: () -> Unit,
    onSignOutClick: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        val gridStories = stories.chunked(columns)

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Brand Header
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ĐÊM LINH AUDIO",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CandleAmberGlow
                                )
                                val badgeColor = when {
                                    isRefreshingCatalog -> CandleAmberGlow
                                    githubCatalogError != null -> CrimsonGlow
                                    hasAnyStories -> EmeraldSpirit
                                    else -> CandleAmberGlow
                                }
                                val badgeLabel = when {
                                    isRefreshingCatalog -> "Đang tải"
                                    githubCatalogError != null && !hasAnyStories -> "Chưa kết nối"
                                    githubCatalogError != null -> "Ngoại tuyến"
                                    hasAnyStories -> "Trực tiếp"
                                    else -> "Đang cập nhật"
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(badgeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            githubCatalogError != null -> Icons.Filled.CloudOff
                                            hasAnyStories && !isRefreshingCatalog -> Icons.Filled.CloudDone
                                            else -> Icons.Filled.CloudSync
                                        },
                                        contentDescription = null,
                                        tint = badgeColor,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor
                                    )
                                }
                            }
                            Text(
                                text = "Khám phá truyện khuya",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ParchmentText
                            )
                        }

                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("discover_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Đăng xuất",
                                tint = MistGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isCreatorMode) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CrimsonAccent.copy(alpha = 0.20f))
                                    .border(1.dp, CandleAmber.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenNarratorStudio)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("discover_studio_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.RecordVoiceOver,
                                        contentDescription = "Studio Sáng Tạo",
                                        tint = CandleAmberGlow,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Studio Sáng Tạo",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ParchmentText
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(ElevatedSurface)
                                .border(1.dp, MysticBorder, RoundedCornerShape(14.dp))
                                .clickable(enabled = !isRefreshingCatalog, onClick = onRefreshClick)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("discover_refresh_button")
                        ) {
                            if (isRefreshingCatalog) {
                                CircularProgressIndicator(
                                    color = CandleAmberGlow,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Làm mới",
                                    tint = CandleAmberGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRefreshingCatalog) "Đang tải..." else "Làm mới",
                                style = MaterialTheme.typography.labelLarge,
                                color = ParchmentText
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (ambientState.anyActive) CandleAmber.copy(alpha = 0.18f)
                                    else ElevatedSurface
                                )
                                .border(
                                    1.dp,
                                    if (ambientState.anyActive) CandleAmber else MysticBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(onClick = onOpenAmbientMixer)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("discover_ambient_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "Âm thanh nền",
                                tint = if (ambientState.anyActive) CandleAmberGlow else MistGray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (ambientState.anyActive) "Đang trộn (${ambientState.activeCount})" else "Âm nền đêm",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (ambientState.anyActive) CandleAmberGlow else ParchmentText
                            )
                        }
                    }

                    if (githubCatalogError != null && hasAnyStories) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CandleAmber.copy(alpha = 0.14f))
                                .border(1.dp, CandleAmber.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("discover_offline_banner")
                        ) {
                            Text(
                                text = githubCatalogError,
                                style = MaterialTheme.typography.bodySmall,
                                color = CandleAmberGlow,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onRefreshClick,
                                enabled = !isRefreshingCatalog,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAccent,
                                    contentColor = ParchmentText
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("discover_banner_reload_button")
                            ) {
                                Text("Tải lại", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else if (syncState is CatalogSyncState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrimsonAccent.copy(alpha = 0.16f))
                                .border(1.dp, CrimsonAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = syncState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonGlow,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onRetrySync) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Tải lại",
                                    tint = ParchmentText
                                )
                            }
                        }
                    }
                }
            }

            // Search Box
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "Tìm truyện ma, địa danh, giọng đọc...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AshMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Tìm kiếm",
                            tint = MistGray
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Xóa tìm kiếm",
                                    tint = MistGray
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CharcoalCard,
                        unfocusedContainerColor = CharcoalCard,
                        focusedBorderColor = CandleAmber,
                        unfocusedBorderColor = MysticBorder,
                        focusedTextColor = ParchmentText,
                        unfocusedTextColor = ParchmentText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )
            }

            // Featured Hero Banner
            if (featuredStory != null && searchQuery.isBlank() && selectedCategory == StoryCategory.ALL) {
                item {
                    FeaturedHeroBanner(
                        story = featuredStory,
                        onOpen = { onOpenStory(featuredStory) },
                        onPlayNow = onPlayFeatured
                    )
                }
            }

            // Category Filter Pills
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(StoryCategory.entries) { category ->
                        val selected = category == selectedCategory
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    if (selected) CrimsonAccent else CharcoalCard
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) CrimsonAccent else MysticBorder,
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("category_pill_${category.name.lowercase()}")
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ParchmentText else MistGray
                            )
                        }
                    }
                }
            }

            // Section Title
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (selectedCategory == StoryCategory.ALL) "Tuyển tập truyện đêm" else selectedCategory.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = ParchmentText
                    )
                    Text(
                        text = "${stories.size} tác phẩm",
                        style = MaterialTheme.typography.labelMedium,
                        color = AshMuted
                    )
                }
            }

            if (!hasAnyStories) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CharcoalCard)
                            .border(1.dp, CandleAmber.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .padding(28.dp)
                            .testTag("discover_empty_catalog_card")
                    ) {
                        if (isRefreshingCatalog) {
                            CircularProgressIndicator(
                                color = CandleAmberGlow,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Đang tải kho truyện mới nhất từ GitHub...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ParchmentText,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = CandleAmberGlow,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = githubCatalogError ?: FRIENDLY_CATALOG_EMPTY_OR_OFFLINE,
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentText,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onRefreshClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAccent,
                                    contentColor = ParchmentText
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("discover_reload_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tải lại", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else if (gridStories.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CharcoalCard)
                            .border(1.dp, MysticBorder, RoundedCornerShape(18.dp))
                            .padding(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headphones,
                            contentDescription = null,
                            tint = CandleAmberGlow,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Chưa tìm thấy truyện phù hợp",
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Thử tìm kiếm với từ khóa khác hoặc chọn lại thể loại.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistGray
                        )
                    }
                }
            } else {
                items(gridStories) { rowStories ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowStories.forEach { story ->
                            StoryGridCard(
                                story = story,
                                onClick = { onOpenStory(story) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowStories.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Discreet bottom-corner Creator/Admin gate button
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isCreatorMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElevatedSurface)
                                .border(1.dp, EmeraldSpirit.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .clickable(onClick = onLockCreatorMode)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("admin_mode_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LockOpen,
                                contentDescription = "Thoát chế độ Quản trị viên",
                                tint = EmeraldSpirit,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Quản trị viên (Nhấn để khóa)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSpirit
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenAdminPinDialog)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("admin_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Quản trị viên",
                                tint = AshMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Quản trị viên",
                                style = MaterialTheme.typography.labelSmall,
                                color = AshMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    story: Story,
    onOpen: () -> Unit,
    onPlayNow: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, CandleAmber.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
            .testTag("featured_hero_banner")
    ) {
        StoryArtwork(
            story = story,
            showVignette = false,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.18f),
                            ObsidianBg.copy(alpha = 0.65f),
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CandleAmber.copy(alpha = 0.24f))
                    .border(1.dp, CandleAmber.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = CandleAmberGlow,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TRUYỆN NỔI BẬT TUẦN NÀY",
                    style = MaterialTheme.typography.labelSmall,
                    color = CandleAmberGlow,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ParchmentText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Giọng đọc: ${story.narrator} • ${story.episodes.size} tập • ${story.totalDurationText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlayNow,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonAccent,
                            contentColor = ParchmentText
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = CrimsonAccent)
                            .testTag("hero_play_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Nghe ngay",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(ElevatedSurface.copy(alpha = 0.85f))
                            .border(1.dp, MysticBorder, RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpen)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Chi tiết",
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryGridCard(
    story: Story,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CharcoalCard)
            .border(1.dp, MysticBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("story_card_${story.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            StoryArtwork(
                story = story,
                modifier = Modifier.fillMaxSize()
            )
            // Status badge (Full / Mới)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (story.badgeText == "Mới") CrimsonAccent else CandleAmber
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = story.badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (story.badgeText == "Mới") ParchmentText else ObsidianBg,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ObsidianBg.copy(alpha = 0.82f))
                    .border(1.dp, CandleAmber.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Nghe truyện",
                    tint = CandleAmberGlow,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = story.title,
                style = MaterialTheme.typography.titleMedium,
                color = ParchmentText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = null,
                    tint = CandleAmberGlow,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = story.narrator,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = AshMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = story.totalDurationText,
                        style = MaterialTheme.typography.labelSmall,
                        color = AshMuted
                    )
                }
                Text(
                    text = story.viewCountText.replace(" lượt nghe", ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = CandleAmberGlow
                )
            }
        }
    }
}
