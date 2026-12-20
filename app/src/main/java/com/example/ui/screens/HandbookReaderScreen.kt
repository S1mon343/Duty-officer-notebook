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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HandbookContent
import com.example.model.Chapter
import com.example.model.ChapterId
import com.example.model.ContentBlock
import com.example.model.MessageTemplate
import com.example.ui.components.CalloutBlock
import com.example.ui.components.ChannelDirectoryBlock
import com.example.ui.components.DetailCardGridBlock
import com.example.ui.components.MessageTemplateCard
import com.example.ui.components.StatCardGridBlock
import com.example.ui.components.WorkflowChecklistBlock
import com.example.ui.components.toAnnotatedString
import com.example.ui.theme.LocalHandbookColors
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.AckTimerState

@Composable
fun HandbookReaderScreen(
    chapter: Chapter,
    chapterIndex: Int,
    totalChapters: Int,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    isWideScreen: Boolean,
    completedStepIds: Set<String>,
    ackTimerState: AckTimerState,
    onSelectChapter: (ChapterId) -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onToggleStep: (String) -> Unit,
    onResetChecklist: (List<String>) -> Unit,
    onCopyTemplate: (MessageTemplate) -> Unit,
    onOpenTemplateFill: (MessageTemplate) -> Unit,
    onShareTemplate: (MessageTemplate) -> Unit,
    onStartOrResumeTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onAcknowledgeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    val listState = rememberLazyListState()

    LaunchedEffect(chapter.id) {
        listState.scrollToItem(0)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bodyBg),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(
                horizontal = if (isWideScreen) 24.dp else 14.dp,
                vertical = 14.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Quick horizontal section switcher strip on compact screens
            if (!isWideScreen) {
                item(key = "chapter_pills") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(ChapterId.entries) { id ->
                            val selected = id == chapter.id
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectChapter(id) }
                                    .testTag("chapter_chip_${id.key}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) colors.alertBg else colors.cardBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) colors.accentRed else colors.border,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = id.badge,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (selected) colors.accentRed else colors.textMuted,
                                    )
                                    Text(
                                        text = id.shortTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) colors.alertText else colors.textMain,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Editorial Book Sheet Surface
            item(key = "chapter_sheet_${chapter.id.key}") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = if (isWideScreen) 32.dp else 18.dp,
                            vertical = if (isWideScreen) 28.dp else 20.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column {
                            Text(
                                text = chapter.eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.accentRed,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = chapter.title,
                                style = if (isWideScreen) {
                                    MaterialTheme.typography.displaySmall
                                } else {
                                    MaterialTheme.typography.headlineMedium
                                },
                                color = colors.textMain,
                            )
                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider(thickness = 2.dp, color = colors.borderSubtle)
                        }

                        if (chapter.leadText != null) {
                            Text(
                                text = chapter.leadText,
                                fontFamily = FontFamily.Serif,
                                fontSize = 16.sp,
                                lineHeight = 25.sp,
                                color = colors.textMain,
                            )
                        }

                        chapter.blocks.forEach { block ->
                            when (block) {
                                is ContentBlock.StatGrid -> {
                                    StatCardGridBlock(
                                        cards = block.cards,
                                        isWide = isWideScreen,
                                    )
                                }

                                is ContentBlock.Callout -> {
                                    CalloutBlock(
                                        tone = block.tone,
                                        title = block.title,
                                        paragraphs = block.paragraphs,
                                        bullets = block.bullets,
                                        showAckTimer = block.showAckTimer,
                                        ackTimerState = ackTimerState,
                                        onStartOrResumeTimer = onStartOrResumeTimer,
                                        onPauseTimer = onPauseTimer,
                                        onAcknowledgeTimer = onAcknowledgeTimer,
                                        onResetTimer = onResetTimer,
                                    )
                                }

                                is ContentBlock.SectionHeading -> {
                                    Text(
                                        text = block.text,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textMain,
                                        modifier = Modifier.padding(top = 6.dp),
                                    )
                                }

                                is ContentBlock.BodyText -> {
                                    Text(
                                        text = block.paragraph.toAnnotatedString(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textMain,
                                    )
                                }

                                is ContentBlock.WorkflowChecklist -> {
                                    WorkflowChecklistBlock(
                                        checklistId = block.checklistId,
                                        intro = block.intro,
                                        steps = block.steps,
                                        completedStepIds = completedStepIds,
                                        onToggleStep = onToggleStep,
                                        onResetChecklist = onResetChecklist,
                                    )
                                }

                                is ContentBlock.DetailCardGrid -> {
                                    DetailCardGridBlock(
                                        cards = block.cards,
                                        isWide = isWideScreen,
                                    )
                                }

                                is ContentBlock.ChannelDirectory -> {
                                    ChannelDirectoryBlock(
                                        title = block.title,
                                        channels = block.channels,
                                    )
                                }

                                is ContentBlock.EmbeddedTemplate -> {
                                    val template = HandbookContent.templateById(block.templateId)
                                    if (template != null) {
                                        MessageTemplateCard(
                                            template = template,
                                            onCopyRaw = onCopyTemplate,
                                            onOpenFill = onOpenTemplateFill,
                                            onShareRaw = onShareTemplate,
                                        )
                                    }
                                }
                            }
                        }

                        // On Cover chapter, offer fast-tap SOP directory cards
                        if (chapter.id == ChapterId.COVER) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.jump_to_section_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textMain,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HandbookContent.chapters
                                    .filter { it.id != ChapterId.COVER }
                                    .forEach { target ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSelectChapter(target.id) }
                                                .testTag("cover_jump_${target.id.key}"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = colors.subtleBg,
                                            border = BorderStroke(1.dp, colors.border),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(colors.alertBg),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = target.id.badge,
                                                        fontFamily = MonoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = colors.accentRed,
                                                    )
                                                }
                                                Text(
                                                    text = target.id.shortTitle,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = colors.textMain,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                    contentDescription = null,
                                                    tint = colors.textMuted,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                            }
                        }

                        // Bottom Pagination Controls
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = colors.border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onPreviousChapter,
                                enabled = canGoPrevious,
                                modifier = Modifier.testTag("prev_section_button"),
                                border = BorderStroke(
                                    1.dp,
                                    if (canGoPrevious) colors.border else colors.borderSubtle,
                                ),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.btn_prev_section))
                            }

                            Text(
                                text = stringResource(
                                    R.string.section_counter_fmt,
                                    chapterIndex + 1,
                                    totalChapters,
                                ),
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = colors.textMuted,
                            )

                            Button(
                                onClick = onNextChapter,
                                enabled = canGoNext,
                                modifier = Modifier.testTag("next_section_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accentRed,
                                    contentColor = colors.headerText,
                                ),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(stringResource(R.string.btn_next_section))
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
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
