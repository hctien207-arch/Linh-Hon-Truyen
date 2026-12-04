package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.MultiEpisodeAiUiState
import com.example.model.GitHubPublishStatus
import com.example.model.GitHubSyncConfig
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.TtsEngineType
import com.example.model.formatDuration
import com.example.ui.CreatorDraftEpisode
import com.example.ui.CreatorStoryDraft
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
fun AdminPinDialog(
    pinError: String?,
    onUnlock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalCard,
        titleContentColor = ParchmentText,
        textContentColor = MistGray,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = CandleAmberGlow,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chế độ Nhà sáng lập",
                    style = MaterialTheme.typography.titleLarge,
                    color = ParchmentText
                )
            }
        },
        text = {
            Column(modifier = Modifier.testTag("admin_pin_dialog")) {
                Text(
                    text = "Nhập mã PIN quản trị viên để mở Studio Sáng Tạo, tạo kịch bản AI và quản lý kho truyện.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistGray
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { input ->
                        pinInput = input.filter { it.isDigit() }.take(8)
                    },
                    label = { Text("Mã PIN") },
                    placeholder = { Text("Nhập mã PIN quản trị", color = AshMuted) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSurface,
                        unfocusedContainerColor = ElevatedSurface,
                        focusedBorderColor = CandleAmber,
                        unfocusedBorderColor = MysticBorder,
                        focusedTextColor = ParchmentText,
                        unfocusedTextColor = ParchmentText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )
                if (!pinError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = pinError,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonGlow,
                        modifier = Modifier.testTag("admin_pin_error")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onUnlock(pinInput) },
                enabled = pinInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAccent,
                    contentColor = ParchmentText
                ),
                modifier = Modifier.testTag("admin_pin_unlock_button")
            ) {
                Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mở khóa")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("admin_pin_cancel_button")
            ) {
                Text("Hủy", color = MistGray)
            }
        }
    )
}

@Composable
fun CreatorStudioOverlay(
    draft: CreatorStoryDraft,
    githubConfig: GitHubSyncConfig,
    githubPublishStatus: GitHubPublishStatus,
    multiEpisodeAiState: MultiEpisodeAiUiState,
    allStories: List<Story>,
    isPublishing: Boolean,
    activePreviewDraftId: String?,
    loadingPreviewDraftId: String?,
    onClose: () -> Unit,
    onLockCreatorMode: () -> Unit,
    onUpdateGitHubConfig: (username: String, repoName: String, branch: String, pat: String) -> Unit,
    onGenerateWithAi: (topic: String, episodeCount: Int) -> Unit,
    onUpdateDraftMeta: (
        title: String,
        subtitle: String,
        category: StoryCategory,
        synopsis: String,
        tagsText: String,
        badgeText: String
    ) -> Unit,
    onAddDraftEpisode: () -> Unit,
    onRemoveDraftEpisode: (draftId: String) -> Unit,
    onUpdateDraftEpisode: (draftId: String, (CreatorDraftEpisode) -> CreatorDraftEpisode) -> Unit,
    onPickEpisodeAudio: (draftId: String) -> Unit,
    onToggleVoicePreview: (draftId: String) -> Unit,
    onPublishStory: () -> Unit,
    onLoadBuiltInStory: (Story) -> Unit,
    onPublishBuiltInStory: (Story) -> Unit,
    onPublishAllBuiltInStories: () -> Unit,
    onEditPublishedStory: (Story) -> Unit,
    onOpenPublishedStoryEpisodes: (Story) -> Unit,
    onDeletePublishedStory: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    var selectedStudioTab by remember { mutableIntStateOf(0) } // 0 = Create, 1 = Manage, 2 = Built-in 12x10 Presets
    var selectedPresetCategory by remember { mutableStateOf(StoryCategory.ALL) }
    var topicInput by remember { mutableStateOf("") }
    var episodeCountChoice by remember { mutableIntStateOf(10) }
    var storyPendingDelete by remember { mutableStateOf<Story?>(null) }

    val isGenerating = multiEpisodeAiState is MultiEpisodeAiUiState.Loading ||
        multiEpisodeAiState is MultiEpisodeAiUiState.Streaming

    val topicSuggestions = listOf(
        "Truyện ma ở ký túc xá cũ, giọng kể rùng rợn",
        "Đêm mưa qua bến đò cổ bên miếu hoang",
        "Căn phòng trọ khóa trái sau ba giờ sáng"
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("creator_studio_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Studio Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalCard)
                    .border(1.dp, MysticBorder)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("studio_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Đóng Studio",
                            tint = ParchmentText
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Studio Sáng Tạo",
                                style = MaterialTheme.typography.titleLarge,
                                color = ParchmentText
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldSpirit.copy(alpha = 0.18f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "NHÀ SÁNG LẬP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSpirit,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Trợ lý kịch bản Gemini • Âm thanh • Xuất bản",
                            style = MaterialTheme.typography.labelSmall,
                            color = CandleAmberGlow
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrimsonAccent.copy(alpha = 0.18f))
                        .border(1.dp, CrimsonAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onLockCreatorMode)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("studio_lock_admin_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Khóa Quản trị",
                        tint = CrimsonGlow,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Khóa",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentText
                    )
                }
            }

            // Segmented Tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                listOf(
                    Triple(0, "Sáng tác", "studio_tab_create"),
                    Triple(1, "Quản lý (${allStories.size})", "studio_tab_manage"),
                    Triple(2, "Kho mẫu (12×10)", "studio_tab_presets")
                ).forEach { (tabIdx, label, tag) ->
                    val selected = selectedStudioTab == tabIdx
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CrimsonAccent else CharcoalCard)
                            .border(
                                1.dp,
                                if (selected) CrimsonAccent else MysticBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedStudioTab = tabIdx }
                            .padding(vertical = 11.dp, horizontal = 6.dp)
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ParchmentText else MistGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (selectedStudioTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 0. GitHub Connection Settings Card
                    item {
                        GitHubConnectionSettingsCard(
                            config = githubConfig,
                            onUpdateConfig = onUpdateGitHubConfig
                        )
                    }

                    // 1. Gemini AI Assistant Card
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, CandleAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = CandleAmberGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Trợ lý AI Sáng tác Kịch bản Đa tập",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CandleAmberGlow
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tự động viết truyện ma đêm khuya chia nhiều tập, chuẩn nhịp đọc AI không ngoặc chú thích (ngắt nhịp bằng ..., — và câu ngắn).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistGray
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                topicSuggestions.forEach { idea ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSurface)
                                            .border(1.dp, MysticBorder, RoundedCornerShape(8.dp))
                                            .clickable { topicInput = idea }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = idea,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParchmentText
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { topicInput = it },
                                label = { Text("Nhập ý tưởng ngắn gọn") },
                                placeholder = {
                                    Text("VD: Truyện ma ở ký túc xá cũ, giọng kể rùng rợn", color = AshMuted)
                                },
                                minLines = 2,
                                maxLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                colors = studioFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("studio_ai_topic_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Số tập:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MistGray
                                )
                                listOf(3, 5, 10).forEach { count ->
                                    val active = episodeCountChoice == count
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (active) CandleAmber.copy(alpha = 0.24f) else ElevatedSurface)
                                            .border(
                                                1.dp,
                                                if (active) CandleAmber else MysticBorder,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { episodeCountChoice = count }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("studio_ep_count_$count")
                                    ) {
                                        Text(
                                            text = "$count tập",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) CandleAmberGlow else ParchmentText
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val chosen = topicInput.trim().ifEmpty { topicSuggestions.first() }
                                    if (topicInput.isBlank()) topicInput = chosen
                                    onGenerateWithAi(chosen, episodeCountChoice)
                                },
                                enabled = !isGenerating,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CandleAmber,
                                    contentColor = ObsidianBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("studio_ai_generate_button")
                            ) {
                                if (isGenerating) {
                                    CircularProgressIndicator(
                                        color = ObsidianBg,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val hint = (multiEpisodeAiState as? MultiEpisodeAiUiState.Streaming)?.progressHint
                                        ?: "Gemini đang sáng tác kịch bản..."
                                    Text(hint, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sáng tác truyện hoàn chỉnh (Gemini AI)", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            if (multiEpisodeAiState is MultiEpisodeAiUiState.Error) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Lỗi AI: ${multiEpisodeAiState.message}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonGlow,
                                    modifier = Modifier.testTag("studio_ai_error_text")
                                )
                            } else if (multiEpisodeAiState is MultiEpisodeAiUiState.Success) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldSpirit,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Đã tạo xong ${draft.episodes.size} tập! Bạn có thể chỉnh sửa & gắn âm thanh bên dưới.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldSpirit
                                    )
                                }
                            }
                        }
                    }

                    // 2. Story Metadata Editor Card
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Thông tin tác phẩm",
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentText
                            )

                            OutlinedTextField(
                                value = draft.title,
                                onValueChange = {
                                    onUpdateDraftMeta(it, draft.subtitle, draft.category, draft.synopsis, draft.tagsText, draft.badgeText)
                                },
                                label = { Text("Tiêu đề truyện") },
                                placeholder = { Text("VD: Đêm Trắng Ở Ký Túc Xá Cũ", color = AshMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = studioFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("studio_story_title_input")
                            )

                            OutlinedTextField(
                                value = draft.subtitle,
                                onValueChange = {
                                    onUpdateDraftMeta(draft.title, it, draft.category, draft.synopsis, draft.tagsText, draft.badgeText)
                                },
                                label = { Text("Mô tả ngắn") },
                                placeholder = { Text("Một câu gợi tò mò cho người nghe", color = AshMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = studioFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Thể loại",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistGray
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                StoryCategory.entries.filter { it != StoryCategory.ALL }.forEach { cat ->
                                    val selected = draft.category == cat
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) CrimsonAccent else ElevatedSurface)
                                            .border(
                                                1.dp,
                                                if (selected) CrimsonAccent else MysticBorder,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                onUpdateDraftMeta(draft.title, draft.subtitle, cat, draft.synopsis, draft.tagsText, draft.badgeText)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) ParchmentText else MistGray
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = draft.tagsText,
                                onValueChange = {
                                    onUpdateDraftMeta(draft.title, draft.subtitle, draft.category, draft.synopsis, it, draft.badgeText)
                                },
                                label = { Text("Thẻ thể loại (ngăn cách bằng dấu phẩy)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = studioFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = draft.synopsis,
                                onValueChange = {
                                    onUpdateDraftMeta(draft.title, draft.subtitle, draft.category, it, draft.tagsText, draft.badgeText)
                                },
                                label = { Text("Văn án giới thiệu") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(12.dp),
                                colors = studioFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 3. Episodes Header
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Các tập & Tạo / Gắn Âm thanh (${draft.episodes.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentText,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = onAddDraftEpisode,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CandleAmberGlow),
                                modifier = Modifier.testTag("studio_add_draft_episode_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Thêm tập", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    // Episode Draft Cards
                    itemsIndexed(draft.episodes, key = { _, ep -> ep.draftId }) { idx, ep ->
                        DraftEpisodeAudioCard(
                            index = idx,
                            episode = ep,
                            canDelete = draft.episodes.size > 1,
                            isPreviewing = activePreviewDraftId == ep.draftId,
                            isLoadingPreview = loadingPreviewDraftId == ep.draftId,
                            onUpdate = { transform -> onUpdateDraftEpisode(ep.draftId, transform) },
                            onDelete = { onRemoveDraftEpisode(ep.draftId) },
                            onPickAudioFile = { onPickEpisodeAudio(ep.draftId) },
                            onTogglePreview = { onToggleVoicePreview(ep.draftId) }
                        )
                    }

                    // 3-step Auto Publish Progress Status + 1-Click Button
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            when (githubPublishStatus) {
                                is GitHubPublishStatus.Running -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CandleAmber.copy(alpha = 0.14f))
                                            .border(1.dp, CandleAmber.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                            .testTag("studio_publish_progress_banner")
                                    ) {
                                        CircularProgressIndicator(
                                            color = CandleAmberGlow,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = githubPublishStatus.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CandleAmberGlow
                                        )
                                    }
                                }

                                is GitHubPublishStatus.Success -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(EmeraldSpirit.copy(alpha = 0.14f))
                                            .border(1.dp, EmeraldSpirit.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldSpirit,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = githubPublishStatus.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EmeraldSpirit
                                        )
                                    }
                                }

                                is GitHubPublishStatus.Error -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CrimsonAccent.copy(alpha = 0.16f))
                                            .border(1.dp, CrimsonAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = null,
                                            tint = CrimsonGlow,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = githubPublishStatus.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrimsonGlow
                                        )
                                    }
                                }

                                GitHubPublishStatus.Idle -> Unit
                            }

                            Button(
                                onClick = onPublishStory,
                                enabled = !isPublishing && !isGenerating && draft.title.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAccent,
                                    contentColor = ParchmentText
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("studio_publish_story_button")
                            ) {
                                if (isPublishing) {
                                    CircularProgressIndicator(
                                        color = ParchmentText,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val label = (githubPublishStatus as? GitHubPublishStatus.Running)?.message
                                        ?: "Đang tạo audio & đẩy lên GitHub..."
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Tạo Audio & Xuất Bản Trực Tiếp Lên GitHub",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (selectedStudioTab == 1) {
                // Manage Published Stories Tab
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(allStories, key = { _, s -> s.id }) { _, story ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                                .testTag("studio_manage_story_${story.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StoryArtwork(
                                    story = story,
                                    showVignette = false,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = story.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ParchmentText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${story.category.label} • ${story.episodes.size} tập • ${story.totalDurationText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CandleAmberGlow
                                    )
                                    Text(
                                        text = story.viewCountText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistGray
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onEditPublishedStory(story) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ParchmentText),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sửa thông tin", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onOpenPublishedStoryEpisodes(story) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CandleAmberGlow),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Quản lý tập", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                IconButton(
                                    onClick = { storyPendingDelete = story },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CrimsonAccent.copy(alpha = 0.16f))
                                        .border(1.dp, CrimsonAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .minimumInteractiveComponentSize()
                                        .testTag("studio_delete_story_${story.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Xóa ${story.title}",
                                        tint = CrimsonGlow
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Built-in 12 Stories x 10 Continuous Episodes Tab
                val presetStories = remember(selectedPresetCategory) {
                    val base = com.example.data.StoryCatalog.stories
                    if (selectedPresetCategory == StoryCategory.ALL) base
                    else base.filter { it.category == selectedPresetCategory }
                }
                val liveStoryIds = remember(allStories) { allStories.map { it.id }.toSet() }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, CandleAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Kho Truyện Tâm Linh Gốc (12 bộ • 120 tập)",
                                style = MaterialTheme.typography.titleMedium,
                                color = CandleAmberGlow
                            )
                            Text(
                                text = "Đầy đủ 4 chuyên mục, mỗi bộ gồm 10 tập nội dung liền mạch nhau. Bạn có thể nạp từng bộ vào Studio để tinh chỉnh hoặc xuất bản trực tiếp lên GitHub.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistGray
                            )
                            if (githubPublishStatus is GitHubPublishStatus.Running) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CandleAmber.copy(alpha = 0.14f))
                                        .padding(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = CandleAmberGlow,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = githubPublishStatus.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CandleAmberGlow
                                    )
                                }
                            } else if (githubPublishStatus is GitHubPublishStatus.Success) {
                                Text(
                                    text = githubPublishStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSpirit
                                )
                            } else if (githubPublishStatus is GitHubPublishStatus.Error) {
                                Text(
                                    text = githubPublishStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonGlow
                                )
                            }
                            Button(
                                onClick = onPublishAllBuiltInStories,
                                enabled = !isPublishing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAccent,
                                    contentColor = ParchmentText
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("studio_publish_all_presets_button")
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPublishing) "Đang xuất bản lên GitHub..." else "Xuất bản toàn bộ 12 bộ (120 tập) lên GitHub",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            StoryCategory.entries.forEach { cat ->
                                val selected = selectedPresetCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) CrimsonAccent else CharcoalCard)
                                        .border(
                                            1.dp,
                                            if (selected) CrimsonAccent else MysticBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedPresetCategory = cat }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) ParchmentText else MistGray
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(presetStories, key = { _, s -> "preset_${s.id}" }) { _, story ->
                        val alreadyLive = story.id in liveStoryIds
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                                .testTag("studio_preset_story_${story.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StoryArtwork(
                                    story = story,
                                    showVignette = false,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = story.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ParchmentText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${story.category.label} • ${story.episodes.size} tập • ${story.totalDurationText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CandleAmberGlow
                                    )
                                    if (alreadyLive) {
                                        Text(
                                            text = "Đã đồng bộ trên kho trang chủ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSpirit
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = story.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MistGray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onLoadBuiltInStory(story)
                                        selectedStudioTab = 0
                                    },
                                    enabled = !isPublishing,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ParchmentText),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("studio_load_preset_${story.id}")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Nạp vào Studio", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                                Button(
                                    onClick = { onPublishBuiltInStory(story) },
                                    enabled = !isPublishing,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CrimsonAccent,
                                        contentColor = ParchmentText
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("studio_publish_preset_${story.id}")
                                ) {
                                    Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Đẩy lên GitHub", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val targetDelete = storyPendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { storyPendingDelete = null },
            containerColor = CharcoalCard,
            titleContentColor = ParchmentText,
            textContentColor = MistGray,
            title = { Text("Xóa truyện đã đăng?") },
            text = {
                Text("Bạn có chắc muốn xóa \"${targetDelete.title}\" và toàn bộ ${targetDelete.episodes.size} tập khỏi Trang chủ?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePublishedStory(targetDelete.id)
                        storyPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = ParchmentText
                    )
                ) {
                    Text("Xóa vĩnh viễn")
                }
            },
            dismissButton = {
                TextButton(onClick = { storyPendingDelete = null }) {
                    Text("Hủy", color = MistGray)
                }
            }
        )
    }
}

@Composable
private fun GitHubConnectionSettingsCard(
    config: GitHubSyncConfig,
    onUpdateConfig: (username: String, repoName: String, branch: String, pat: String) -> Unit
) {
    var expanded by remember { mutableStateOf(!config.isPublishConfigured) }
    var showPat by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CharcoalCard)
            .border(
                1.dp,
                if (config.isPublishConfigured) EmeraldSpirit.copy(alpha = 0.55f) else MysticBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
            .testTag("studio_github_settings_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudUpload,
                    contentDescription = null,
                    tint = if (config.isPublishConfigured) EmeraldSpirit else CandleAmberGlow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Cài đặt kết nối GitHub",
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentText
                    )
                    Text(
                        text = if (config.isPublishConfigured) {
                            "Đã kết nối: ${config.cleanUsername}/${config.cleanRepoName} (${config.cleanBranch})"
                        } else {
                            "Tự động lưu trên thiết bị • Cần điền đủ để xuất bản"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (config.isPublishConfigured) EmeraldSpirit else AshMuted
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Thu gọn" else "Mở rộng",
                tint = MistGray
            )
        }

        if (expanded) {
            OutlinedTextField(
                value = config.username,
                onValueChange = { onUpdateConfig(it, config.repoName, config.branch, config.personalAccessToken) },
                label = { Text("GitHub Username") },
                placeholder = { Text(com.example.config.AppConfig.DEFAULT_GITHUB_USERNAME, color = AshMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = studioFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("github_username_input")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = config.repoName,
                    onValueChange = { onUpdateConfig(config.username, it, config.branch, config.personalAccessToken) },
                    label = { Text("Repository Name") },
                    placeholder = { Text(com.example.config.AppConfig.DEFAULT_GITHUB_REPO, color = AshMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = studioFieldColors(),
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("github_repo_input")
                )
                OutlinedTextField(
                    value = config.branch,
                    onValueChange = { onUpdateConfig(config.username, config.repoName, it, config.personalAccessToken) },
                    label = { Text("Branch") },
                    placeholder = { Text(com.example.config.AppConfig.DEFAULT_GITHUB_BRANCH, color = AshMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = studioFieldColors(),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("github_branch_input")
                )
            }

            OutlinedTextField(
                value = config.personalAccessToken,
                onValueChange = { onUpdateConfig(config.username, config.repoName, config.branch, it) },
                label = { Text("GitHub Token (PAT)") },
                placeholder = { Text("Nhập token cá nhân (để trống mặc định)", color = AshMuted) },
                singleLine = true,
                visualTransformation = if (showPat) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPat = !showPat }) {
                        Icon(
                            imageVector = if (showPat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (showPat) "Ẩn PAT" else "Hiện PAT",
                            tint = MistGray
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = studioFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("github_pat_input")
            )

            Text(
                text = "Đã gắn sẵn kho mặc định hctien207-arch/Linh-Hon-Truyen. Token PAT để trống và chỉ lưu cục bộ trên máy Admin.",
                style = MaterialTheme.typography.labelSmall,
                color = AshMuted
            )
        }
    }
}

@Composable
private fun DraftEpisodeAudioCard(
    index: Int,
    episode: CreatorDraftEpisode,
    canDelete: Boolean,
    isPreviewing: Boolean,
    isLoadingPreview: Boolean,
    onUpdate: ((CreatorDraftEpisode) -> CreatorDraftEpisode) -> Unit,
    onDelete: () -> Unit,
    onPickAudioFile: () -> Unit,
    onTogglePreview: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CharcoalCard)
            .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("studio_draft_episode_${episode.draftId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Tập ${index + 1}",
                style = MaterialTheme.typography.titleMedium,
                color = CandleAmberGlow
            )
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Xóa tập ${index + 1}",
                        tint = CrimsonGlow
                    )
                }
            }
        }

        OutlinedTextField(
            value = episode.title,
            onValueChange = { newTitle -> onUpdate { it.copy(title = newTitle) } },
            label = { Text("Tên tập") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = studioFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = episode.scriptText,
            onValueChange = { newScript -> onUpdate { it.copy(scriptText = newScript) } },
            label = { Text("Kịch bản lời kể (không dùng ngoặc chỉ dẫn)") },
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(12.dp),
            colors = studioFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Chọn giọng Gemini TTS hoặc tệp thu âm tập ${index + 1}:",
            style = MaterialTheme.typography.labelMedium,
            color = MistGray
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            (TtsEngineType.geminiVoices + TtsEngineType.LOCAL_FILE).forEach { engine ->
                val active = episode.narrationEngine == engine
                val chipLabel = engine.geminiVoice?.displayName ?: "Tải file .mp3/.wav"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) CandleAmber.copy(alpha = 0.22f) else ElevatedSurface)
                        .border(
                            1.dp,
                            if (active) CandleAmber else MysticBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            if (engine == TtsEngineType.LOCAL_FILE && episode.localAudioUri == null) {
                                onPickAudioFile()
                            } else {
                                onUpdate { it.copy(narrationEngine = engine) }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("studio_voice_chip_${engine.name.lowercase()}_${episode.draftId}")
                ) {
                    Text(
                        text = chipLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) CandleAmberGlow else ParchmentText
                    )
                }
            }
        }

        if (episode.narrationEngine == TtsEngineType.LOCAL_FILE) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSurface)
                    .border(1.dp, CandleAmber.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = episode.localFileName ?: "Chưa chọn file âm thanh",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (episode.localAudioUri != null) {
                        Text(
                            text = "Thời lượng đo được: ${formatDuration(episode.durationSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSpirit
                        )
                    }
                }
                OutlinedButton(
                    onClick = onPickAudioFile,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CandleAmberGlow),
                    modifier = Modifier.testTag("studio_ep_pick_audio_${episode.draftId}")
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chọn file", style = MaterialTheme.typography.labelMedium)
                }
            }
        } else {
            val activeVoice = episode.narrationEngine.geminiVoice ?: com.example.model.GeminiVoice.CHARON
            // Speed & Depth (Pitch) sliders + Listen Preview
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElevatedSurface)
                    .padding(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tốc độ phát", style = MaterialTheme.typography.labelMedium, color = MistGray)
                    Text(
                        text = "${"%.2f".format(episode.voiceSpeed)}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = CandleAmberGlow
                    )
                }
                Slider(
                    value = episode.voiceSpeed,
                    onValueChange = { spd -> onUpdate { it.copy(voiceSpeed = spd) } },
                    valueRange = 0.65f..1.35f,
                    colors = SliderDefaults.colors(
                        thumbColor = CandleAmberGlow,
                        activeTrackColor = CandleAmber,
                        inactiveTrackColor = MysticBorder
                    )
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Độ trầm giọng (Pitch)", style = MaterialTheme.typography.labelMedium, color = MistGray)
                    Text(
                        text = "${"%.2f".format(episode.voicePitch)} ${if (episode.voicePitch <= 0.85f) "• Trầm khuya" else "• Chuẩn"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CandleAmberGlow
                    )
                }
                Slider(
                    value = episode.voicePitch,
                    onValueChange = { pt -> onUpdate { it.copy(voicePitch = pt) } },
                    valueRange = 0.55f..1.15f,
                    colors = SliderDefaults.colors(
                        thumbColor = CandleAmberGlow,
                        activeTrackColor = CrimsonAccent,
                        inactiveTrackColor = MysticBorder
                    )
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gemini • ${activeVoice.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CandleAmberGlow
                        )
                        Text(
                            text = activeVoice.toneDescription,
                            style = MaterialTheme.typography.labelSmall,
                            color = MistGray
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onTogglePreview,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isPreviewing) CrimsonGlow else CandleAmberGlow
                        ),
                        modifier = Modifier.testTag("studio_ep_preview_${episode.draftId}")
                    ) {
                        if (isLoadingPreview) {
                            CircularProgressIndicator(
                                color = CandleAmberGlow,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đang tạo...", style = MaterialTheme.typography.labelMedium)
                        } else {
                            Icon(
                                imageVector = if (isPreviewing) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPreviewing) "Dừng thử" else "Nghe thử giọng",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun studioFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ElevatedSurface,
    unfocusedContainerColor = ElevatedSurface,
    focusedBorderColor = CandleAmber,
    unfocusedBorderColor = MysticBorder,
    focusedTextColor = ParchmentText,
    unfocusedTextColor = ParchmentText
)
