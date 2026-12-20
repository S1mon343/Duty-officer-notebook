package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HandbookContent
import com.example.model.ChapterId
import com.example.ui.components.ChannelDirectoryBlock
import com.example.ui.components.PageAckTimerWidget
import com.example.ui.components.StatCardItem
import com.example.ui.theme.LocalHandbookColors
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.AckTimerState

@Composable
fun QuickRefScreen(
    isWideScreen: Boolean,
    ackTimerState: AckTimerState,
    onStartOrResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onAcknowledgeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSelectChapter: (ChapterId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bodyBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(
                horizontal = if (isWideScreen) 24.dp else 16.dp,
                vertical = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "quick_ref_header") {
                Column {
                    Text(
                        text = stringResource(R.string.quick_ref_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textMain,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.quick_ref_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                    )
                }
            }

            // Live 6-Minute Page Acknowledgment Timer
            item(key = "quick_ref_timer") {
                PageAckTimerWidget(
                    timerState = ackTimerState,
                    onStartOrResume = onStartOrResumeTimer,
                    onPause = onPauseTimer,
                    onAcknowledge = onAcknowledgeTimer,
                    onReset = onResetTimer,
                    compact = false,
                )
            }

            // Key Benchmarks Grid
            item(key = "quick_ref_benchmarks") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.mandatory_benchmark_title).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentRed,
                        )
                        HandbookContent.quickBenchmarks.chunked(if (isWideScreen) 3 else 2).forEach { rowCards ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowCards.forEach { card ->
                                    StatCardItem(
                                        card = card,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowCards.size == 1 && !isWideScreen) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Key Operational Channels
            item(key = "quick_ref_channels") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    ChannelDirectoryBlock(
                        title = stringResource(R.string.key_channels_title),
                        channels = HandbookContent.keyChannels,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }

            // Officer Phone Install Guide (Android & iOS PWA)
            item(key = "pwa_install_guide") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "OFFICER PHONE INSTALL GUIDE (ANDROID & iOS)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentRed,
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.subtleBg,
                            border = BorderStroke(1.dp, colors.borderSubtle),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhoneIphone,
                                        contentDescription = null,
                                        tint = colors.accentRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "iPhone / iPad (Safari PWA)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textMain,
                                    )
                                }
                                Text(
                                    text = "1. Open the hosted handbook link in Safari.\n2. Tap the Share button (square with up arrow).\n3. Tap 'Add to Home Screen' → 'Add' for offline access.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.subtleBg,
                            border = BorderStroke(1.dp, colors.borderSubtle),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.InstallMobile,
                                        contentDescription = null,
                                        tint = colors.accentRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Android Phone (Chrome PWA or APK)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textMain,
                                    )
                                }
                                Text(
                                    text = "1. Open the hosted handbook link in Chrome.\n2. Tap 'Install' in the header or tap ⋮ → 'Install app' / 'Add to Home screen'.\n3. Or install the exported Android APK directly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                )
                            }
                        }
                    }
                }
            }

            // Quick SOP Section Directory
            item(key = "quick_ref_sections") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.jump_to_section_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textMain,
                        )
                        ChapterId.entries.forEach { chapterId ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectChapter(chapterId) }
                                    .testTag("quick_ref_jump_${chapterId.key}"),
                                shape = RoundedCornerShape(10.dp),
                                color = colors.subtleBg,
                                border = BorderStroke(1.dp, colors.borderSubtle),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.alertBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = chapterId.badge,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = colors.accentRed,
                                        )
                                    }
                                    Text(
                                        text = chapterId.shortTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textMain,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
