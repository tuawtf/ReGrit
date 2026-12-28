package com.shub39.grit.shared.ui.setting.ui.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.shub39.grit.shared.ui.components.ExpressiveSwitch
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.detachedItemShape
import com.shub39.grit.shared.ui.components.listItemColors
import com.shub39.grit.shared.ui.components.pageContentPadding
import com.shub39.grit.shared.ui.setting.AiTestState
import com.shub39.grit.shared.ui.setting.SettingsAction
import com.shub39.grit.shared.ui.setting.SettingsState
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.ai
import grit.shared.ui.generated.resources.ai_api_key
import grit.shared.ui.generated.resources.ai_base_url
import grit.shared.ui.generated.resources.ai_enable
import grit.shared.ui.generated.resources.ai_enable_desc
import grit.shared.ui.generated.resources.ai_hide_key
import grit.shared.ui.generated.resources.ai_model
import grit.shared.ui.generated.resources.ai_show_key
import grit.shared.ui.generated.resources.ai_test_connection
import grit.shared.ui.generated.resources.ai_test_error
import grit.shared.ui.generated.resources.ai_test_success
import grit.shared.ui.generated.resources.ai_testing
import grit.shared.ui.generated.resources.nav_arrow_back
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun AiSettingsPage(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showApiKey by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            ExpressiveTopBar(
                title = {
                    Text(text = stringResource(Res.string.ai), fontFamily = flexFontEmphasis())
                },
                navigationIcon = {
                    FilledTonalIconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.nav_arrow_back),
                            contentDescription = "Navigate Back",
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = pageContentPadding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ListItem(
                    colors = listItemColors(),
                    modifier = Modifier.clip(detachedItemShape()),
                    leadingContent = {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ai),
                            contentDescription = null,
                        )
                    },
                    content = { Text(text = stringResource(Res.string.ai_enable)) },
                    supportingContent = { Text(text = stringResource(Res.string.ai_enable_desc)) },
                    trailingContent = {
                        ExpressiveSwitch(
                            checked = state.aiEnabled,
                            onCheckedChange = { onAction(SettingsAction.ChangeAiEnabled(it)) },
                        )
                    },
                )
            }

            item {
                Card(
                    shape = detachedItemShape(),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            value = state.aiBaseUrl,
                            onValueChange = { onAction(SettingsAction.ChangeAiBaseUrl(it)) },
                            label = { Text(text = stringResource(Res.string.ai_base_url)) },
                            placeholder = { Text(text = "https://api.openai.com/v1") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Next,
                                ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = state.aiApiKey,
                            onValueChange = { onAction(SettingsAction.ChangeAiApiKey(it)) },
                            label = { Text(text = stringResource(Res.string.ai_api_key)) },
                            placeholder = { Text(text = "sk-...") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            visualTransformation =
                                if (showApiKey) VisualTransformation.None
                                else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { showApiKey = !showApiKey }) {
                                    Text(
                                        text =
                                            stringResource(
                                                if (showApiKey) Res.string.ai_hide_key
                                                else Res.string.ai_show_key
                                            )
                                    )
                                }
                            },
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next,
                                ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = state.aiModel,
                            onValueChange = { onAction(SettingsAction.ChangeAiModel(it)) },
                            label = { Text(text = stringResource(Res.string.ai_model)) },
                            placeholder = { Text(text = "gpt-4o-mini") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onAction(SettingsAction.TestAiConnection) },
                        enabled =
                            state.aiTestState != AiTestState.Testing &&
                                state.aiBaseUrl.isNotBlank(),
                        modifier =
                            Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight),
                    ) {
                        Text(
                            text =
                                stringResource(
                                    if (state.aiTestState == AiTestState.Testing) Res.string.ai_testing
                                    else Res.string.ai_test_connection
                                ),
                            style =
                                ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight)
                                    .copy(fontFamily = flexFontRounded()),
                        )
                    }

                    when (val testState = state.aiTestState) {
                        is AiTestState.Success -> {
                            Card(
                                shape = detachedItemShape(),
                                colors =
                                    CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                            ) {
                                Text(
                                    text =
                                        "${stringResource(Res.string.ai_test_success)}: ${testState.message}",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                )
                            }
                        }

                        is AiTestState.Error -> {
                            Card(
                                shape = detachedItemShape(),
                                colors =
                                    CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    ),
                            ) {
                                Text(
                                    text =
                                        "${stringResource(Res.string.ai_test_error)}: ${testState.message}",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                )
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }
}
