package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalHandbookColors
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.AckTimerState
import com.example.viewmodel.AckTimerStatus

@Composable
fun PageAckTimerWidget(
    timerState: AckTimerState,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onAcknowledge: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = LocalHandbookColors.current
    val isUrgent = timerState.status == AckTimerStatus.EXPIRED ||
        (timerState.status == AckTimerStatus.RUNNING && timerState.remainingSeconds <= 120)

    val accentColor by animateColorAsState(
        targetValue = when {
            timerState.status == AckTimerStatus.ACKNOWLEDGED -> colors.accentGreen
            isUrgent -> colors.accentRed
            timerState.status == AckTimerStatus.RUNNING -> colors.accentAmber
            else -> colors.accentRed
        },
        label = "timer_accent",
    )

    val animatedProgress by animateFloatAsState(
        targetValue = timerState.progress,
        label = "timer_progress",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(if (compact) 12.dp else 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (timerState.status == AckTimerStatus.ACKNOWLEDGED) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Timer
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.timer_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textMain,
                        )
                        if (!compact) {
                            Text(
                                text = stringResource(R.string.timer_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = timerState.formattedTime,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 24.sp else 30.sp,
                    color = accentColor,
                    modifier = Modifier.testTag("ack_timer_readout"),
                )
            }

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accentColor,
                trackColor = colors.insetBg,
            )

            if (timerState.status == AckTimerStatus.EXPIRED) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.timer_expired),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentRed,
                )
            } else if (timerState.status == AckTimerStatus.ACKNOWLEDGED) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.timer_ack_done),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentGreen,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (timerState.status) {
                    AckTimerStatus.IDLE, AckTimerStatus.EXPIRED, AckTimerStatus.ACKNOWLEDGED -> {
                        Button(
                            onClick = onStartOrResume,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("timer_start_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentRed,
                                contentColor = colors.headerText,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.timer_start))
                        }
                    }

                    AckTimerStatus.RUNNING -> {
                        Button(
                            onClick = onAcknowledge,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("timer_ack_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentGreen,
                                contentColor = colors.headerText,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.timer_ack_done))
                        }
                        OutlinedButton(
                            onClick = onPause,
                            modifier = Modifier.testTag("timer_pause_button"),
                            border = BorderStroke(1.dp, colors.border),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = stringResource(R.string.timer_pause),
                                tint = colors.textMain,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    AckTimerStatus.PAUSED -> {
                        Button(
                            onClick = onStartOrResume,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("timer_resume_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentRed,
                                contentColor = colors.headerText,
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.timer_resume))
                        }
                    }
                }

                if (timerState.status != AckTimerStatus.IDLE) {
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("timer_reset_button"),
                        border = BorderStroke(1.dp, colors.border),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.timer_reset),
                            tint = colors.textMain,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
