package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CalloutTone
import com.example.model.ChannelInfo
import com.example.model.DetailCardData
import com.example.model.MessageTemplate
import com.example.model.RichParagraph
import com.example.model.StatAccent
import com.example.model.StatCardData
import com.example.model.WorkflowStep
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalHandbookColors
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.AckTimerState

fun RichParagraph.toAnnotatedString(): AnnotatedString = buildAnnotatedString {
    spans.forEach { span ->
        withStyle(
            SpanStyle(
                fontWeight = if (span.bold) FontWeight.Bold else null,
                fontStyle = if (span.italic) FontStyle.Italic else null,
            ),
        ) {
            append(span.text)
        }
    }
}

@Composable
fun StatCardGridBlock(
    cards: List<StatCardData>,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isWide && cards.size > 1) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            cards.forEach { card ->
                StatCardItem(
                    card = card,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            cards.forEach { card ->
                StatCardItem(card = card, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun StatCardItem(
    card: StatCardData,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.subtleBg,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column {
            if (card.accent == StatAccent.TOP_CRIMSON || card.accent == StatAccent.TOP_BLUE) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(
                            if (card.accent == StatAccent.TOP_CRIMSON) colors.accentRed else colors.accentBlue,
                        ),
                )
            }
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                if (card.accent == StatAccent.LEFT_CRIMSON) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(colors.accentRed),
                    )
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = card.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = card.value,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        color = if (card.highlightValueCrimson) colors.accentRed else colors.textMain,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = card.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
            }
        }
    }
}

@Composable
fun CalloutBlock(
    tone: CalloutTone,
    title: String,
    paragraphs: List<RichParagraph>,
    bullets: List<RichParagraph>,
    showAckTimer: Boolean,
    ackTimerState: AckTimerState,
    onStartOrResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onAcknowledgeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    val (bg, border, textColor, icon) = when (tone) {
        CalloutTone.ALERT -> Quad(colors.alertBg, colors.alertBorder, colors.alertText, Icons.Rounded.NotificationsActive)
        CalloutTone.WARNING -> Quad(colors.warningBg, colors.warningBorder, colors.warningText, Icons.Rounded.Warning)
        CalloutTone.INFO -> Quad(colors.infoBg, colors.infoBorder, colors.infoText, Icons.Rounded.Info)
        CalloutTone.SUCCESS -> Quad(colors.successBg, colors.successBorder, colors.successText, Icons.Rounded.CheckCircle)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(border),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = border,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor,
                    )
                }

                paragraphs.forEach { paragraph ->
                    Text(
                        text = paragraph.toAnnotatedString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                    )
                }

                if (bullets.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        bullets.forEach { bullet ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = border,
                                )
                                Text(
                                    text = bullet.toAnnotatedString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                if (showAckTimer) {
                    Spacer(Modifier.height(4.dp))
                    PageAckTimerWidget(
                        timerState = ackTimerState,
                        onStartOrResume = onStartOrResumeTimer,
                        onPause = onPauseTimer,
                        onAcknowledge = onAcknowledgeTimer,
                        onReset = onResetTimer,
                        compact = true,
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
fun WorkflowChecklistBlock(
    checklistId: String,
    intro: String?,
    steps: List<WorkflowStep>,
    completedStepIds: Set<String>,
    onToggleStep: (String) -> Unit,
    onResetChecklist: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    val completedCount = steps.count { it.id in completedStepIds }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (intro != null) {
            Text(
                text = intro,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMain,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.checklist_progress_fmt, completedCount, steps.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (completedCount == steps.size) colors.accentGreen else colors.textMuted,
                )
                Text(
                    text = stringResource(R.string.checklist_tap_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
            if (completedCount > 0) {
                TextButton(
                    onClick = { onResetChecklist(steps.map { it.id }) },
                    modifier = Modifier.testTag("reset_checklist_$checklistId"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colors.accentRed,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_reset_checklist),
                        color = colors.accentRed,
                    )
                }
            }
        }

        steps.forEach { step ->
            val isChecked = step.id in completedStepIds
            val badgeBg by animateColorAsState(
                targetValue = when {
                    isChecked -> colors.accentGreen
                    step.isCritical -> colors.accentRed
                    else -> colors.textMain
                },
                label = "step_badge_bg",
            )
            val cardBorder by animateColorAsState(
                targetValue = when {
                    isChecked -> colors.accentGreen.copy(alpha = 0.6f)
                    step.isCritical -> colors.accentRed.copy(alpha = 0.5f)
                    else -> colors.border
                },
                label = "step_card_border",
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleStep(step.id) }
                    .testTag("workflow_step_${step.id}"),
                shape = RoundedCornerShape(12.dp),
                color = if (isChecked) colors.successBg.copy(alpha = 0.45f) else colors.subtleBg,
                border = BorderStroke(1.dp, cardBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isChecked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Completed",
                                tint = colors.headerText,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = step.number.toString(),
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (step.isCritical) colors.headerText else colors.cardBg,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = when {
                                isChecked -> colors.textMuted
                                step.isCritical -> colors.accentRed
                                else -> colors.textMain
                            },
                            textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = step.description.toAnnotatedString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailCardGridBlock(
    cards: List<DetailCardData>,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isWide && cards.size > 1) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            cards.forEach { card ->
                DetailCardItem(card = card, modifier = Modifier.weight(1f))
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            cards.forEach { card ->
                DetailCardItem(card = card, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DetailCardItem(
    card: DetailCardData,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.subtleBg,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = card.eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textMain,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = card.body.toAnnotatedString(),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMuted,
            )
            if (card.criticalNote != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.alertBg,
                ) {
                    Text(
                        text = card.criticalNote,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.alertText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ChannelDirectoryBlock(
    title: String,
    channels: List<ChannelInfo>,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textMain,
        )
        channels.forEach { channel ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = colors.subtleBg,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = null,
                        tint = colors.accentRed,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column {
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textMain,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = channel.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageTemplateCard(
    template: MessageTemplate,
    onCopyRaw: (MessageTemplate) -> Unit,
    onOpenFill: (MessageTemplate) -> Unit,
    onShareRaw: (MessageTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.templateBg,
        border = BorderStroke(1.dp, colors.templateBorder),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.templateBarBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = template.headerTitle,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = AmberBadge,
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = template.rawText,
                fontFamily = MonoFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = colors.templateText,
                modifier = Modifier.padding(14.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onCopyRaw(template) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_template_${template.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.templateButtonBg,
                        contentColor = colors.templateText,
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_copy_template))
                }

                Button(
                    onClick = { onOpenFill(template) },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("fill_template_${template.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentRed,
                        contentColor = colors.headerText,
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_fill_template))
                }

                OutlinedButton(
                    onClick = { onShareRaw(template) },
                    modifier = Modifier.testTag("share_template_${template.id}"),
                    border = BorderStroke(1.dp, colors.templateBorder),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.btn_share_template),
                        tint = colors.templateText,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
