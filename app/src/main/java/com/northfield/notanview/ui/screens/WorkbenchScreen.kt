package com.northfield.notanview.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.notanview.R
import com.northfield.notanview.domain.AspectCrop
import com.northfield.notanview.domain.FieldScenePreset
import com.northfield.notanview.domain.ReticleType
import com.northfield.notanview.domain.ValueMode
import com.northfield.notanview.ui.ActiveSheet
import com.northfield.notanview.ui.NotanViewModel
import com.northfield.notanview.ui.components.CameraPreviewStage
import com.northfield.notanview.ui.components.CompositionReticleOverlay
import com.northfield.notanview.ui.components.NotanThresholdArcCanvas
import com.northfield.notanview.ui.theme.MonoMetricStyle
import kotlinx.coroutines.delay

@Composable
fun WorkbenchScreen(
    viewModel: NotanViewModel,
    activity: Activity?,
    onImportPhotoUri: (Uri) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var liveCameraRequested by remember { mutableStateOf(hasCameraPermission) }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        liveCameraRequested = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            liveCameraRequested = false
            onImportPhotoUri(uri)
        }
    }

    LaunchedEffect(state.transientBanner) {
        if (state.transientBanner != null) {
            delay(2800)
            viewModel.clearTransientBanner()
        }
    }

    val hudBg = MaterialTheme.colorScheme.surface.copy(alpha = if (state.preferences.sunlightBoost) 0.96f else 0.88f)
    val hudBorder = if (state.preferences.sunlightBoost) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreviewStage(
            processedBitmap = state.processedBitmap,
            liveCameraRequested = liveCameraRequested,
            hasCameraPermission = hasCameraPermission,
            onCameraAvailableChanged = { available -> viewModel.setLiveCameraActive(available) },
            onCameraFramePixels = { pixels, w, h -> viewModel.updateFromCameraFrame(pixels, w, h) },
        )

        CompositionReticleOverlay(
            reticle = state.reticle,
            rotationSteps90 = state.spiralRotationSteps,
            mirrored = state.spiralMirrored,
            crop = state.crop,
            sunlightBoost = state.preferences.sunlightBoost,
        )

        // Top HUD Rail
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                color = hudBg,
                shape = RoundedCornerShape(16.dp),
                border = hudBorder,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = modeLabel(state.mode, state.preferences.customSteps),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("txt_active_mode"),
                        )
                        Text(
                            text = stringResource(
                                R.string.hud_light_shadow_split,
                                state.metrics.lightMassPercent,
                                state.metrics.shadowMassPercent,
                            ),
                            style = MonoMetricStyle,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("txt_light_shadow_split"),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setSunlightBoost(!state.preferences.sunlightBoost) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_sunlight_boost"),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (state.preferences.sunlightBoost) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    Color.Transparent
                                },
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WbSunny,
                                contentDescription = stringResource(R.string.hud_sunlight_boost),
                                tint = if (state.preferences.sunlightBoost) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                        IconButton(
                            onClick = { viewModel.openSheet(ActiveSheet.STUDIES) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_open_studies"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Collections,
                                contentDescription = stringResource(R.string.hud_open_studies),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = { viewModel.openSheet(ActiveSheet.PIGMENTS) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_open_pigments"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = stringResource(R.string.hud_open_pigments),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = { viewModel.openSheet(ActiveSheet.SETTINGS) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_open_settings"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.hud_open_settings),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Secondary Studio Source & Metrics Pill Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = hudBg,
                    shape = RoundedCornerShape(12.dp),
                    border = hudBorder,
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            liveCameraRequested = false
                            viewModel.cycleScenePreset()
                        }
                        .testTag("btn_switch_scene"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Landscape,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = sceneLabel(state.scenePreset, state.hasImportedPhoto, state.isLiveCameraActive),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Surface(
                    color = hudBg,
                    shape = RoundedCornerShape(12.dp),
                    border = hudBorder,
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        }
                        .testTag("btn_import_photo"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = stringResource(R.string.camera_import_photo),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                if (!state.isLiveCameraActive) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (hasCameraPermission) {
                                    liveCameraRequested = true
                                } else {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                            .testTag("btn_enable_camera"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = stringResource(R.string.camera_enable_btn),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        // Signature Interactive Canvas: Right-edge Threshold Arc Dial
        NotanThresholdArcCanvas(
            thresholdPercent = state.thresholdPercent,
            onThresholdChange = viewModel::setThresholdPercent,
            sunlightBoost = state.preferences.sunlightBoost,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp),
        )

        // Transient Confirmation Banner
        state.transientBanner?.let { bannerMsg ->
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .testTag("txt_transient_banner"),
            ) {
                Text(
                    text = bannerMsg,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }

        // Bottom Field Easel Workbench Strip
        Surface(
            color = hudBg,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            border = hudBorder,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Value Mode Selector Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ValueMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectValueMode(mode) },
                            label = {
                                Text(
                                    text = modeLabel(mode, state.preferences.customSteps),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_mode_${mode.name}"),
                        )
                    }
                }

                // Reticle Controls + Shutter + Pro Critique
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.cycleReticle() }
                                .testTag("btn_cycle_reticle"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GridOn,
                                    contentDescription = stringResource(R.string.hud_reticle_cycle),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = reticleShortLabel(state.reticle),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.testTag("txt_active_reticle"),
                                )
                            }
                        }

                        if (state.reticle == ReticleType.GOLDEN_SPIRAL) {
                            IconButton(
                                onClick = { viewModel.rotateSpiral90() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_rotate_spiral"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RotateRight,
                                    contentDescription = stringResource(R.string.hud_rotate_spiral),
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleSpiralMirror() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_mirror_spiral"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flip,
                                    contentDescription = stringResource(R.string.hud_mirror_spiral),
                                )
                            }
                        } else {
                            IconButton(
                                onClick = { viewModel.cycleCrop() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_cycle_crop"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Crop,
                                    contentDescription = stringResource(R.string.hud_crop_cycle),
                                )
                            }
                        }
                    }

                    // Tactile Brass & Verdigris Shutter Button
                    val shutterDesc = stringResource(R.string.hud_shutter_capture)
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.captureCurrentStudy()
                            }
                            .semantics { contentDescription = shutterDesc }
                            .testTag("btn_shutter_capture"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    // Pro / AI Studio Trigger
                    Surface(
                        color = if (state.billing.hasProAccess) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (state.billing.hasProAccess) {
                                    viewModel.openSheet(ActiveSheet.STUDIES)
                                } else {
                                    viewModel.openSheet(ActiveSheet.PRO_UPGRADE)
                                }
                            }
                            .testTag("btn_pro_upgrade"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = stringResource(R.string.hud_ai_critique),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = if (state.billing.hasProAccess) {
                                    stringResource(R.string.hud_ai_critique)
                                } else {
                                    stringResource(R.string.hud_pro_badge)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }

                // Subtle Crop & Contrast Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = cropLabel(state.crop),
                        style = MonoMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clickable { viewModel.cycleCrop() }
                            .padding(vertical = 2.dp)
                            .testTag("txt_active_crop"),
                    )
                    Text(
                        text = stringResource(R.string.hud_contrast_score, state.metrics.focalContrastScore),
                        style = MonoMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("txt_contrast_score"),
                    )
                }
            }
        }
    }

    when (state.activeSheet) {
        ActiveSheet.NONE -> Unit
        ActiveSheet.STUDIES -> StudiesSheet(viewModel = viewModel)
        ActiveSheet.PIGMENTS -> PigmentCardsSheet(viewModel = viewModel)
        ActiveSheet.PRO_UPGRADE -> ProUpgradeSheet(viewModel = viewModel, activity = activity)
        ActiveSheet.SETTINGS -> SettingsSheet(viewModel = viewModel, activity = activity)
    }
}

@Composable
private fun modeLabel(mode: ValueMode, customSteps: Int): String = when (mode) {
    ValueMode.NOTAN_2 -> stringResource(R.string.mode_notan_2)
    ValueMode.MUNSELL_3 -> stringResource(R.string.mode_munsell_3)
    ValueMode.MUNSELL_5 -> stringResource(R.string.mode_munsell_5)
    ValueMode.MUNSELL_9 -> stringResource(R.string.mode_munsell_9)
    ValueMode.RED_ISOLATOR -> stringResource(R.string.mode_red_isolator)
    ValueMode.GREEN_ISOLATOR -> stringResource(R.string.mode_green_isolator)
    ValueMode.CUSTOM_STEPS -> stringResource(R.string.value_steps_count, customSteps)
}

@Composable
private fun reticleShortLabel(reticle: ReticleType): String = when (reticle) {
    ReticleType.NONE -> stringResource(R.string.reticle_none)
    ReticleType.RULE_OF_THIRDS -> stringResource(R.string.reticle_thirds)
    ReticleType.GOLDEN_SPIRAL -> stringResource(R.string.reticle_golden_spiral)
    ReticleType.BAROQUE_DIAGONAL -> stringResource(R.string.reticle_baroque)
    ReticleType.SINISTER_DIAGONAL -> stringResource(R.string.reticle_sinister)
}

@Composable
private fun cropLabel(crop: AspectCrop): String = when (crop) {
    AspectCrop.FULL -> stringResource(R.string.crop_full)
    AspectCrop.A_SERIES_1_1414 -> stringResource(R.string.crop_a_series)
    AspectCrop.PORTRAIT_4_5 -> stringResource(R.string.crop_portrait_4_5)
    AspectCrop.CINEMA_16_9 -> stringResource(R.string.crop_cinema_16_9)
    AspectCrop.SQUARE_1_1 -> stringResource(R.string.crop_square)
}

@Composable
private fun sceneLabel(
    preset: FieldScenePreset,
    hasImportedPhoto: Boolean,
    isLiveCamera: Boolean,
): String = when {
    isLiveCamera -> stringResource(R.string.camera_live_badge)
    hasImportedPhoto -> stringResource(R.string.scene_gallery)
    preset == FieldScenePreset.COASTAL_HEADLAND -> stringResource(R.string.scene_coastal)
    preset == FieldScenePreset.ALPINE_BARN -> stringResource(R.string.scene_alpine)
    else -> stringResource(R.string.scene_olive)
}
