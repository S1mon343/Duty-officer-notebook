package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HandbookContent
import com.example.model.ChapterId
import com.example.model.MessageTemplate
import com.example.ui.components.MessageTemplateCard
import com.example.ui.theme.LocalHandbookColors

@Composable
fun TemplatesScreen(
    isWideScreen: Boolean,
    onCopyTemplate: (MessageTemplate) -> Unit,
    onOpenTemplateFill: (MessageTemplate) -> Unit,
    onShareTemplate: (MessageTemplate) -> Unit,
    onJumpToChapter: (ChapterId) -> Unit,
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
            item(key = "templates_header") {
                Column {
                    Text(
                        text = stringResource(R.string.templates_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textMain,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.templates_screen_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                    )
                }
            }

            items(HandbookContent.templates, key = { it.id }) { template ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = template.channelName.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accentRed,
                                )
                                Text(
                                    text = template.shortTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textMain,
                                )
                            }
                            TextButton(
                                onClick = { onJumpToChapter(template.chapterId) },
                                modifier = Modifier.testTag("template_sop_link_${template.id}"),
                            ) {
                                Text(
                                    text = "SOP ${template.chapterId.badge} →",
                                    color = colors.accentRed,
                                )
                            }
                        }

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
    }
}
