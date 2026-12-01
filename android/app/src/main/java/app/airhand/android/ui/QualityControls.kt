package app.airhand.android.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.airhand.android.R
import app.airhand.android.core.Quality

/** 分辨率短边上限文字（0 = 原始） */
@Composable
fun resolutionLabel(maxShort: Int): String = when (maxShort) {
    0 -> stringResource(R.string.quality_native)
    2160 -> "4K"
    else -> "${maxShort}p"
}

/** 自定义画质参数摘要，例如 "原始 · 120 fps · 30 Mbps" */
@Composable
fun qualitySpecSummary(fps: Int, kbps: Int, maxShort: Int): String =
    "${resolutionLabel(maxShort)} · $fps fps · ${Quality.formatBitrate(kbps)}"

/**
 * 自定义画质调节面板（分辨率上限、帧率 15–120 fps、码率上限 0.5–100 Mbps、自适应码率）。
 * 会话内画质菜单与首页默认画质弹窗共用同一套控件。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomQualityControls(
    fps: Int,
    kbps: Int,
    maxShort: Int,
    adaptive: Boolean,
    horizontalPadding: Dp = 24.dp,
    onChange: (fps: Int, kbps: Int, maxShort: Int, adaptive: Boolean) -> Unit,
) {
    var draftKbps by remember(kbps) { mutableIntStateOf(kbps.coerceIn(Quality.MIN_KBPS, Quality.MAX_KBPS)) }

    Column(Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = 4.dp)) {
        Text(
            stringResource(R.string.quality_resolution),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Quality.RESOLUTION_OPTIONS.forEach { res ->
                FilterChip(
                    selected = maxShort == res,
                    onClick = { onChange(fps, kbps, res, adaptive) },
                    label = { Text(resolutionLabel(res)) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.quality_fps),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Quality.FPS_OPTIONS.forEach { option ->
                FilterChip(
                    selected = fps == option,
                    onClick = { onChange(option, kbps, maxShort, adaptive) },
                    label = { Text("$option") },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.quality_bitrate), style = MaterialTheme.typography.titleSmall)
            Text(
                Quality.formatBitrate(draftKbps),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = Quality.bitrateToSlider(draftKbps),
            onValueChange = { draftKbps = Quality.bitrateFromSlider(it) },
            onValueChangeFinished = {
                if (draftKbps != kbps) onChange(fps, draftKbps, maxShort, adaptive)
            },
            valueRange = 0f..1f,
        )

        Row(
            Modifier
                .fillMaxWidth()
                .clickable { onChange(fps, kbps, maxShort, !adaptive) }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.quality_adaptive), style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.quality_adaptive_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = adaptive,
                onCheckedChange = { onChange(fps, kbps, maxShort, it) },
            )
        }
    }
}
