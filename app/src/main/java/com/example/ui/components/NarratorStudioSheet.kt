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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.AiScriptUiState
import com.example.ui.theme.AshMuted
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText

private const val DEFAULT_STUDIO_SCRIPT =
    "[calm] Đêm nay sương phủ kín gốc đa đầu làng... Gió bấc thổi nhẹ qua mái ngói rêu phong. [pause=0.5]\n\n" +
        "[slow] Bà cụ khép lại cánh cửa gỗ lim, thắp ba nén nhang trầm trước bàn thờ tổ rồi dặn thật khẽ... [pause=0.8]\n\n" +
        "[eerie] Ngoài ngõ vắng bỗng có tiếng guốc gỗ gõ nhịp từng bước một... [whispering] Ai đang đứng ngoài bến đò sương thế... [pause=0.8]\n\n" +
        "[serious] Nhớ lấy lời người xưa... Nghe gọi tên sau giờ Tý, chớ bao giờ ngoái đầu lại."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NarratorStudioBottomSheet(
    aiScriptState: AiScriptUiState,
    onGenerateWithGemini: (topicPrompt: String) -> Unit,
    onPlayScript: (title: String, rawScript: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var topicPrompt by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("Đoạn kể bên hiên nhà tối đèn") }
    var scriptText by remember { mutableStateOf(DEFAULT_STUDIO_SCRIPT) }

    LaunchedEffect(aiScriptState) {
        when (aiScriptState) {
            is AiScriptUiState.Streaming -> {
                scriptText = aiScriptState.text
            }
            is AiScriptUiState.Success -> {
                scriptText = aiScriptState.text
                if (topicPrompt.isNotBlank()) {
                    titleText = topicPrompt.trim()
                }
            }
            else -> Unit
        }
    }

    val topicSuggestions = listOf(
        "Ngôi miếu đá bên bến đò sương",
        "Chiếc gương đồng trong nhà ngói năm gian",
        "Tiếng trống chầu lúc nửa đêm đình làng"
    )

    val quickTags = listOf(
        "[calm]",
        "[slow]",
        "[serious]",
        "[eerie]",
        "[whispering]",
        "[pause=0.5]",
        "[pause=0.8]"
    )

    val isGenerating = aiScriptState is AiScriptUiState.Loading || aiScriptState is AiScriptUiState.Streaming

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
                    imageVector = Icons.Filled.RecordVoiceOver,
                    contentDescription = null,
                    tint = CandleAmberGlow,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Phòng thu & Sáng tác Gemini AI",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ParchmentText
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Mọi bản thu mới chỉ sử dụng giọng Charon (Gemini TTS) kèm thẻ cảm xúc & khoảng lặng.",
                style = MaterialTheme.typography.bodySmall,
                color = MistGray
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Gemini AI Topic Input Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSurface)
                    .border(1.dp, CandleAmber.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = CandleAmberGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sáng tác kịch bản ma Bắc Bộ bằng Gemini AI",
                        style = MaterialTheme.typography.labelLarge,
                        color = CandleAmberGlow
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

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
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(8.dp))
                                .clickable { topicPrompt = idea }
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

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = topicPrompt,
                    onValueChange = { topicPrompt = it },
                    singleLine = true,
                    placeholder = { Text("Nhập ý tưởng truyện (VD: Đêm mưa ở bến đò cũ...)", color = AshMuted) },
                    shape = RoundedCornerShape(12.dp),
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
                        .testTag("studio_gemini_topic_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val chosenTopic = topicPrompt.trim()
                            .ifEmpty { topicSuggestions.first() }
                        if (topicPrompt.isBlank()) {
                            topicPrompt = chosenTopic
                        }
                        onGenerateWithGemini(chosenTopic)
                    },
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CandleAmberGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("studio_gemini_generate_button")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = CandleAmberGlow,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini đang viết lời kể...", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sáng tác kịch bản bằng Gemini AI", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (aiScriptState is AiScriptUiState.Error) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Lỗi Gemini AI: ${aiScriptState.message}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonGlow,
                        modifier = Modifier.testTag("studio_gemini_error_text")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                singleLine = true,
                placeholder = { Text("Tiêu đề đoạn truyện", color = AshMuted) },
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
                    .testTag("studio_title_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick tag chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                quickTags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, CandleAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable {
                                scriptText = if (scriptText.endsWith(" ") || scriptText.endsWith("\n") || scriptText.isEmpty()) {
                                    "$scriptText$tag "
                                } else {
                                    "$scriptText $tag "
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tag,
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
                minLines = 5,
                maxLines = 8,
                placeholder = { Text("Nhập lời kể kèm thẻ chỉ dẫn...", color = AshMuted) },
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
                    .testTag("studio_script_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = {
                    if (scriptText.isNotBlank()) {
                        onPlayScript(
                            titleText.trim().ifEmpty { "Lời kể thử nghiệm" },
                            scriptText.trim()
                        )
                    }
                },
                enabled = scriptText.isNotBlank() && !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAccent,
                    contentColor = ParchmentText
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("studio_play_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tạo & Phát bằng giọng Charon",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
