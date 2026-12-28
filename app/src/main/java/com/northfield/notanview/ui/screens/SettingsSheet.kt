package com.northfield.notanview.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.notanview.R
import com.northfield.notanview.ui.ActiveSheet
import com.northfield.notanview.ui.NotanViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSheet(
    viewModel: NotanViewModel,
    activity: Activity?,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = viewModel::closeSheet,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_settings")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                IconButton(
                    onClick = viewModel::closeSheet,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_close),
                    )
                }
            }

            SettingSwitchRow(
                title = stringResource(R.string.settings_sunlight_title),
                subtitle = stringResource(R.string.settings_sunlight_desc),
                checked = state.preferences.sunlightBoost,
                onCheckedChange = viewModel::setSunlightBoost,
                tag = "switch_sunlight_boost",
            )

            SettingSwitchRow(
                title = stringResource(R.string.settings_dynamic_color_title),
                subtitle = stringResource(R.string.settings_dynamic_color_desc),
                checked = state.preferences.dynamicColor,
                onCheckedChange = viewModel::setDynamicColor,
                tag = "switch_dynamic_color",
            )

            SettingSwitchRow(
                title = stringResource(R.string.settings_volume_shutter_title),
                subtitle = stringResource(R.string.settings_volume_shutter_desc),
                checked = state.preferences.volumeShutterEnabled,
                onCheckedChange = viewModel::setVolumeShutterEnabled,
                tag = "switch_volume_shutter",
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_custom_steps_title, state.preferences.customSteps),
                    style = MaterialTheme.typography.titleSmall,
                )
                Slider(
                    value = state.preferences.customSteps.toFloat(),
                    onValueChange = { viewModel.setCustomSteps(it.roundToInt()) },
                    valueRange = 2f..12f,
                    steps = 9,
                    modifier = Modifier.testTag("slider_custom_steps"),
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_sync_section),
                style = MaterialTheme.typography.titleMedium,
            )

            if (state.cloudAuth.userUid != null) {
                Text(
                    text = stringResource(
                        R.string.settings_signed_in_as,
                        state.cloudAuth.userEmail ?: state.cloudAuth.userUid.orEmpty(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = viewModel::syncSketchbookNow,
                        enabled = !state.cloudAuth.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_now"),
                    ) {
                        Text(text = stringResource(R.string.settings_sync_now))
                    }
                    OutlinedButton(
                        onClick = viewModel::signOutGoogle,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_sign_out"),
                    ) {
                        Text(text = stringResource(R.string.settings_sign_out))
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.settings_offline_local),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { if (activity != null) viewModel.signInGoogle(activity) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_sign_in"),
                ) {
                    Text(text = stringResource(R.string.settings_sign_in_google))
                }
            }

            Button(
                onClick = { viewModel.openSheet(ActiveSheet.PRO_UPGRADE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_settings_pro"),
            ) {
                Text(text = stringResource(R.string.action_upgrade_pro))
            }

            OutlinedButton(
                onClick = {
                    val url = "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#notan-view"
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_privacy_policy"),
            ) {
                Text(text = stringResource(R.string.settings_privacy_policy))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
