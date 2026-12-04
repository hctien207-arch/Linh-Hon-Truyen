package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientMixerState
import com.example.model.AmbientChannel
import com.example.model.SleepTimerOption
import com.example.model.formatDuration
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbientMixerBottomSheet(
    ambientState: AmbientMixerState,
    onToggleChannel: (AmbientChannel) -> Unit,
    onVolumeChange: (AmbientChannel, Float) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Hòa âm không gian đêm",
                style = MaterialTheme.typography.headlineSmall,
                color = ParchmentText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Kết hợp âm thanh tự nhiên tổng hợp theo thời gian thực cùng giọng kể chuyện.",
                style = MaterialTheme.typography.bodySmall,
                color = MistGray
            )
            Spacer(modifier = Modifier.height(16.dp))

            AmbientChannelRow(
                channel = AmbientChannel.RAIN,
                icon = Icons.Filled.WaterDrop,
                enabled = ambientState.rainEnabled,
                volume = ambientState.rainVolume,
                onToggle = { onToggleChannel(AmbientChannel.RAIN) },
                onVolumeChange = { onVolumeChange(AmbientChannel.RAIN, it) },
                tagPrefix = "ambient_rain"
            )
            Spacer(modifier = Modifier.height(12.dp))

            AmbientChannelRow(
                channel = AmbientChannel.WIND,
                icon = Icons.Filled.Air,
                enabled = ambientState.windEnabled,
                volume = ambientState.windVolume,
                onToggle = { onToggleChannel(AmbientChannel.WIND) },
                onVolumeChange = { onVolumeChange(AmbientChannel.WIND, it) },
                tagPrefix = "ambient_wind"
            )
            Spacer(modifier = Modifier.height(12.dp))

            AmbientChannelRow(
                channel = AmbientChannel.DRONE,
                icon = Icons.Filled.GraphicEq,
                enabled = ambientState.droneEnabled,
                volume = ambientState.droneVolume,
                onToggle = { onToggleChannel(AmbientChannel.DRONE) },
                onVolumeChange = { onVolumeChange(AmbientChannel.DRONE, it) },
                tagPrefix = "ambient_drone"
            )
        }
    }
}

@Composable
private fun AmbientChannelRow(
    channel: AmbientChannel,
    icon: ImageVector,
    enabled: Boolean,
    volume: Float,
    onToggle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    tagPrefix: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ElevatedSurface)
            .border(
                width = 1.dp,
                color = if (enabled) CandleAmber.copy(alpha = 0.55f) else MysticBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = channel.label,
                tint = if (enabled) CandleAmberGlow else MistGray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = ParchmentText
                )
                Text(
                    text = channel.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistGray
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBg,
                    checkedTrackColor = CandleAmberGlow,
                    uncheckedThumbColor = MistGray,
                    uncheckedTrackColor = CharcoalCard
                ),
                modifier = Modifier.testTag("${tagPrefix}_switch")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = if (enabled) CandleAmberGlow else MistGray,
                    activeTrackColor = if (enabled) CandleAmber else MistGray.copy(alpha = 0.4f),
                    inactiveTrackColor = MysticBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${tagPrefix}_slider")
            )
            Text(
                text = "${(volume * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) CandleAmberGlow else MistGray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    currentOption: SleepTimerOption,
    remainingSeconds: Int?,
    onSelectOption: (SleepTimerOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.NightsStay,
                    contentDescription = "Hẹn giờ tắt",
                    tint = CandleAmberGlow
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Hẹn giờ tắt âm thanh",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ParchmentText
                )
            }
            if (remainingSeconds != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Đang đếm ngược: ${formatDuration(remainingSeconds)} nữa sẽ tự động dừng",
                    style = MaterialTheme.typography.bodySmall,
                    color = CandleAmberGlow
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            SleepTimerOption.entries.forEach { option ->
                val selected = option == currentOption
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) CrimsonAccent.copy(alpha = 0.16f) else ElevatedSurface)
                        .border(
                            1.dp,
                            if (selected) CrimsonAccent else MysticBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectOption(option) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("sleep_timer_${option.name.lowercase()}")
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = ParchmentText,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Đang chọn",
                            tint = CrimsonAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
