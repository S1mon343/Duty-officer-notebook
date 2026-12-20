package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MessageTemplate
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.LocalHandbookColors
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateFillBottomSheet(
    template: MessageTemplate,
    fieldValues: Map<String, String>,
    onFieldChange: (String, String) -> Unit,
    onClearFields: () -> Unit,
    onCopyFilled: (String) -> Unit,
    onShareFilled: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalHandbookColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val renderedMessage = template.render(fieldValues)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBg,
        contentColor = colors.textMain,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textMain,
                    )
                }
                if (fieldValues.values.any { it.isNotBlank() }) {
                    TextButton(
                        onClick = onClearFields,
                        modifier = Modifier.testTag("clear_template_fields_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.btn_clear_fields),
                            color = colors.accentRed,
                        )
                    }
                }
            }

            template.fields.forEach { field ->
                OutlinedTextField(
                    value = fieldValues[field.key].orEmpty(),
                    onValueChange = { onFieldChange(field.key, it) },
                    label = { Text(field.label) },
                    placeholder = { Text(field.placeholder) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("template_field_${field.key}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentRed,
                        unfocusedBorderColor = colors.border,
                        focusedLabelColor = colors.accentRed,
                        unfocusedLabelColor = colors.textMuted,
                        focusedTextColor = colors.textMain,
                        unfocusedTextColor = colors.textMain,
                    ),
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.fill_sheet_preview).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = colors.templateBg,
                border = BorderStroke(1.dp, colors.templateBorder),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = template.headerTitle,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = AmberBadge,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = renderedMessage,
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = colors.templateText,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onCopyFilled(renderedMessage) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_filled_template_button"),
                    border = BorderStroke(1.dp, colors.border),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = colors.textMain,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_copy_filled),
                        color = colors.textMain,
                    )
                }

                Button(
                    onClick = { onShareFilled(renderedMessage) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_filled_template_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentRed,
                        contentColor = colors.headerText,
                    ),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_share_filled))
                }
            }
        }
    }
}
