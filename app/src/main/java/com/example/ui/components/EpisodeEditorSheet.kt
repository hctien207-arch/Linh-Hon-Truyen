package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.TtsEngineType
import com.example.model.formatDuration
import com.example.ui.theme.AshMuted
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ParchmentText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodeEditorBottomSheet(
    episode: Episode?,
    pickedAudioInfo: Pair<String, Int>?,
    onPickLocalAudioClick: () -> Unit,
    onDeleteEpisode: (() -> Unit)? = null,
    onSave: (
        title: String,
        durationSeconds: Int,
        rawScript: String,
        audioSourceLabel: String?,
        narrationEngine: TtsEngineType,
        voiceSpeed: Float,
        voicePitch: Float,
        playAfterSave: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isCreate = episode == null
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var titleText by remember(episode?.id) {
        mutableStateOf(episode?.title ?: "")
    }
    var durationSecondsText by remember(episode?.id) {
        mutableStateOf((episode?.durationSeconds ?: 180).toString())
    }
    var scriptText by remember(episode?.id) {
        mutableStateOf(
            episode?.paragraphs?.joinToString("\n\n")
                ?: "Đêm khuya sương xuống lạnh buốt... Ngọn đèn hành lang nhấp nháy rồi tắt hẳn.\n\nTiếng bước chân. Chậm rãi. Dừng lại ngay trước cửa..."
        )
    }
    var selectedEngine by remember(episode?.id) {
        mutableStateOf(
            episode?.narrationEngine?.takeIf { it.geminiVoice != null } ?: TtsEngineType.GEMINI_CHARON
        )
    }
    var voiceSpeed by remember(episode?.id) {
        mutableFloatStateOf(episode?.voiceSpeed ?: 1.0f)
    }
    var voicePitch by remember(episode?.id) {
        mutableFloatStateOf(episode?.voicePitch ?: 1.0f)
    }
    var audioLabelText by remember(episode?.id) {
        mutableStateOf(episode?.audioSourceLabel ?: TtsEngineType.GEMINI_CHARON.label)
    }

    LaunchedEffect(pickedAudioInfo) {
        if (pickedAudioInfo != null) {
            val (fileName, measuredSecs) = pickedAudioInfo
            durationSecondsText = measuredSecs.toString()
            audioLabelText = "File: $fileName"
            selectedEngine = TtsEngineType.LOCAL_FILE
        }
    }

    val quickPunctuation = listOf(
        "..." to "Ngắt nhịp ...",
        "—" to "Cao trào —",
        "\n\n" to "Tách đoạn"
    )

    val parsedDuration = durationSecondsText.toIntOrNull()?.coerceIn(1, 43200) ?: 180

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalCard,
        contentColor = ParchmentText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.CloudSync,
                        contentDescription = null,
                        tint = CandleAmberGlow,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCreate) "Thêm tập & đồng bộ audio" else "Chỉnh sửa tập & audio",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ParchmentText
                    )
                }

                if (!isCreate && onDeleteEpisode != null) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonGlow),
                        modifier = Modifier.testTag("editor_delete_episode_button")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Xóa tập", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Xóa tập", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Cập nhật lời kể, chọn giọng Gemini (Charon, Kore, Fenrir, Aoede) hoặc tải file MP3/WAV và tự động cộng tổng thời lượng.",
                style = MaterialTheme.typography.bodySmall,
                color = MistGray
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Tên tập truyện") },
                placeholder = { Text("VD: Tập 5: Tiếng chuông chùa cổ", color = AshMuted) },
                singleLine = true,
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
                    .testTag("editor_episode_title_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Nguồn giọng đọc Gemini TTS",
                style = MaterialTheme.typography.labelMedium,
                color = MistGray
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                TtsEngineType.geminiVoices.forEach { engine ->
                    val active = selectedEngine == engine
                    val voiceName = engine.geminiVoice?.displayName ?: engine.label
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
                                selectedEngine = engine
                                audioLabelText = engine.label
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("editor_voice_chip_${engine.name.lowercase()}")
                    ) {
                        Text(
                            text = voiceName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) CandleAmberGlow else ParchmentText
                        )
                    }
                }
            }

            if (selectedEngine != TtsEngineType.LOCAL_FILE) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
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
                        Text("Tốc độ kể", style = MaterialTheme.typography.labelMedium, color = MistGray)
                        Text("${"%.2f".format(voiceSpeed)}x", style = MaterialTheme.typography.labelMedium, color = CandleAmberGlow)
                    }
                    Slider(
                        value = voiceSpeed,
                        onValueChange = { voiceSpeed = it },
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
                        Text("${"%.2f".format(voicePitch)}", style = MaterialTheme.typography.labelMedium, color = CandleAmberGlow)
                    }
                    Slider(
                        value = voicePitch,
                        onValueChange = { voicePitch = it },
                        valueRange = 0.55f..1.15f,
                        colors = SliderDefaults.colors(
                            thumbColor = CandleAmberGlow,
                            activeTrackColor = CrimsonAccent,
                            inactiveTrackColor = MysticBorder
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = durationSecondsText,
                    onValueChange = { input ->
                        durationSecondsText = input.filter { it.isDigit() }.take(5)
                    },
                    label = { Text("Thời lượng (giây)") },
                    supportingText = {
                        Text(
                            text = "Hiển thị: ${formatDuration(parsedDuration)}",
                            color = CandleAmberGlow
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        .weight(1f)
                        .testTag("editor_episode_duration_input")
                )

                OutlinedButton(
                    onClick = onPickLocalAudioClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CandleAmberGlow),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("editor_pick_audio_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AudioFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chọn MP3/WAV", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (audioLabelText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Nguồn audio đồng bộ: $audioLabelText",
                    style = MaterialTheme.typography.labelMedium,
                    color = CandleAmberGlow
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                quickPunctuation.forEach { (symbol, label) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, CandleAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable {
                                scriptText = if (symbol == "\n\n") {
                                    "$scriptText\n\n"
                                } else {
                                    "$scriptText$symbol "
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = CandleAmberGlow
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = scriptText,
                onValueChange = { scriptText = it },
                label = { Text("Lời kể (ngắt nhịp tự nhiên bằng dấu ..., — và xuống dòng)") },
                minLines = 5,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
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
                    .testTag("editor_episode_script_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        if (titleText.isNotBlank() && scriptText.isNotBlank()) {
                            onSave(
                                titleText,
                                parsedDuration,
                                scriptText,
                                audioLabelText,
                                selectedEngine,
                                voiceSpeed,
                                voicePitch,
                                false
                            )
                        }
                    },
                    enabled = titleText.isNotBlank() && scriptText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ParchmentText),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editor_save_only_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lưu đồng bộ", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = {
                        if (titleText.isNotBlank() && scriptText.isNotBlank()) {
                            onSave(
                                titleText,
                                parsedDuration,
                                scriptText,
                                audioLabelText,
                                selectedEngine,
                                voiceSpeed,
                                voicePitch,
                                true
                            )
                        }
                    },
                    enabled = titleText.isNotBlank() && scriptText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = ParchmentText
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editor_save_and_play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lưu & Phát", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showDeleteConfirm && onDeleteEpisode != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CharcoalCard,
            titleContentColor = ParchmentText,
            textContentColor = MistGray,
            title = { Text("Xóa tập truyện?") },
            text = { Text("Tập \"${titleText.ifBlank { episode?.title.orEmpty() }}\" sẽ bị xóa vĩnh viễn và tổng thời lượng truyện sẽ tự động trừ đi.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteEpisode()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = ParchmentText
                    )
                ) {
                    Text("Xóa tập")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Hủy", color = MistGray)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryEditorBottomSheet(
    story: Story,
    onSave: (
        title: String,
        subtitle: String,
        category: StoryCategory,
        badgeText: String,
        synopsis: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var titleText by remember(story.id) { mutableStateOf(story.title) }
    var subtitleText by remember(story.id) { mutableStateOf(story.subtitle) }
    var selectedCategory by remember(story.id) {
        mutableStateOf(
            if (story.category == StoryCategory.ALL) StoryCategory.FOLKLORE else story.category
        )
    }
    var badgeText by remember(story.id) { mutableStateOf(story.badgeText) }
    var synopsisText by remember(story.id) { mutableStateOf(story.synopsis) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalCard,
        contentColor = ParchmentText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = CandleAmberGlow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chỉnh sửa thông tin truyện",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ParchmentText
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Tên truyện") },
                singleLine = true,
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
                    .testTag("editor_story_title_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = subtitleText,
                onValueChange = { subtitleText = it },
                label = { Text("Phụ đề") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSurface,
                    unfocusedContainerColor = ElevatedSurface,
                    focusedBorderColor = CandleAmber,
                    unfocusedBorderColor = MysticBorder,
                    focusedTextColor = ParchmentText,
                    unfocusedTextColor = ParchmentText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = badgeText,
                onValueChange = { badgeText = it.take(24) },
                label = { Text("Nhãn trạng thái (Full / Mới / Đang ra)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSurface,
                    unfocusedContainerColor = ElevatedSurface,
                    focusedBorderColor = CandleAmber,
                    unfocusedBorderColor = MysticBorder,
                    focusedTextColor = ParchmentText,
                    unfocusedTextColor = ParchmentText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Thể loại",
                style = MaterialTheme.typography.labelMedium,
                color = MistGray
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                StoryCategory.entries.filter { it != StoryCategory.ALL }.forEach { cat ->
                    val selected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) CrimsonAccent else ElevatedSurface)
                            .border(
                                1.dp,
                                if (selected) CrimsonAccent else MysticBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = cat }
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
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = synopsisText,
                onValueChange = { synopsisText = it },
                label = { Text("Văn án truyện") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ElevatedSurface,
                    unfocusedContainerColor = ElevatedSurface,
                    focusedBorderColor = CandleAmber,
                    unfocusedBorderColor = MysticBorder,
                    focusedTextColor = ParchmentText,
                    unfocusedTextColor = ParchmentText
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    if (titleText.isNotBlank()) {
                        onSave(titleText, subtitleText, selectedCategory, badgeText, synopsisText)
                    }
                },
                enabled = titleText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAccent,
                    contentColor = ParchmentText
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("editor_story_save_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lưu & Đồng bộ tức thì", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
