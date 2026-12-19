/*
 * Copyright (C) 2021 The Android Open Source Project
 * parts taken from Material3 AlertDialog.kt
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */
package helium314.keyboard.settings.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.latin.utils.previewDark

@Composable
fun ThreeButtonAlertDialog(
    onDismissRequest: () -> Unit,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    content: @Composable (() -> Unit)? = null,
    scrollContent: Boolean = false,
    onNeutral: () -> Unit = { },
    checkOk: () -> Boolean = { true },
    confirmButtonText: String? = stringResource(android.R.string.ok),
    cancelButtonText: String = stringResource(android.R.string.cancel),
    neutralButtonText: String? = null,
    reducePadding: Boolean = false,
    properties: DialogProperties = DialogProperties()
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Box(
            modifier = modifier.widthIn(min = 280.dp, max = 560.dp),
            propagateMinConstraints = true
        ) {
            // Noxgram: оформление как у алертов iPhone — заголовок по центру,
            // кнопки во всю ширину, разделённые тонкими линиями
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = contentColorFor(MaterialTheme.colorScheme.surface),
            ) {
                Column {
                    Column(modifier = Modifier.padding(
                        start = if (reducePadding) 8.dp else 16.dp,
                        end = if (reducePadding) 8.dp else 16.dp,
                        top = if (reducePadding) 12.dp else 20.dp,
                    ).weight(1f, fill = false)) {
                        title?.let {
                            CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)) {
                                Box(Modifier.fillMaxWidth().padding(PaddingValues(bottom = if (reducePadding) 6.dp else 12.dp)),
                                    contentAlignment = Alignment.Center) {
                                    title()
                                }
                            }
                        }
                        content?.let {
                            CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyMedium) {
                                if (scrollContent) {
                                    val scrollState = rememberScrollState()
                                    Box(Modifier
                                        .weight(weight = 1f, fill = false)
                                        .padding(bottom = if (reducePadding) 8.dp else 16.dp)
                                        .verticalScroll(scrollState)
                                    ) {
                                        content()
                                    }
                                } else {
                                    Box(Modifier.weight(weight = 1f, fill = false).padding(bottom = if (reducePadding) 8.dp else 16.dp)) {
                                        content()
                                    }
                                }
                            }
                        }
                    }
                    val line = MaterialTheme.colorScheme.outlineVariant
                    val blue = MaterialTheme.colorScheme.primary
                    @Composable
                    fun NoxButton(text: String, bold: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
                        Box(
                            modifier
                                .heightIn(min = 44.dp)
                                .clickable(enabled = enabled, onClick = onClick)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text,
                                color = if (enabled) blue else blue.copy(alpha = 0.35f),
                                fontSize = 17.sp,
                                fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = line)
                    if (neutralButtonText != null) {
                        // три кнопки — столбиком, как на iPhone
                        if (confirmButtonText != null) {
                            NoxButton(confirmButtonText, true, checkOk(), Modifier.fillMaxWidth()) { onConfirmed(); onDismissRequest() }
                            androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = line)
                        }
                        NoxButton(neutralButtonText, false, true, Modifier.fillMaxWidth(), onNeutral)
                        androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = line)
                        NoxButton(cancelButtonText, false, true, Modifier.fillMaxWidth(), onDismissRequest)
                    } else {
                        Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
                            NoxButton(cancelButtonText, false, true, Modifier.weight(1f), onDismissRequest)
                            if (confirmButtonText != null) {
                                androidx.compose.material3.VerticalDivider(thickness = 0.5.dp, color = line)
                                NoxButton(confirmButtonText, true, checkOk(), Modifier.weight(1f)) { onConfirmed(); onDismissRequest() }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    Theme(previewDark) {
        ThreeButtonAlertDialog(
            onDismissRequest = {},
            onConfirmed = { },
            content = { Text("hello") },
            title = { Text("title") },
            neutralButtonText = "Default"
        )
    }
}
