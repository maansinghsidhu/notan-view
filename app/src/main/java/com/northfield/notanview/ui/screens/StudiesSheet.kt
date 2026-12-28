package com.northfield.notanview.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.notanview.R
import com.northfield.notanview.data.local.ValueStudyEntity
import com.northfield.notanview.ui.NotanViewModel
import com.northfield.notanview.ui.theme.MonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun StudiesSheet(viewModel: NotanViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var studyPendingDelete by remember { mutableStateOf<ValueStudyEntity?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importJsonBackup(uri)
    }

    ModalBottomSheet(
        onDismissRequest = viewModel::closeSheet,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_studies")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.studies_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                IconButton(
                    onClick = viewModel::closeSheet,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_studies"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_close),
                    )
                }
            }

            // Export / Import Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.exportStudiesCsv { uri, _ ->
                            viewModel.shareUri(context, uri, "text/csv")
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.studies_export_csv))
                }
                OutlinedButton(
                    onClick = {
                        viewModel.exportJsonBackup { uri, _ ->
                            viewModel.shareUri(context, uri, "application/json")
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_json"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.studies_export_json))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_import_json"),
                ) {
                    Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.studies_import_json))
                }
            }

            state.lastExportedFileName?.let { fileName ->
                Text(
                    text = stringResource(R.string.studies_exported_msg, fileName),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_export_status"),
                )
            }

            if (state.studies.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.studies_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.studies_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { viewModel.captureCurrentStudy() },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_empty_capture_study"),
                        ) {
                            Text(text = stringResource(R.string.studies_capture_now))
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(state.studies, key = { _, item -> item.id }) { idx, study ->
                        StudyRowCard(
                            index = idx,
                            study = study,
                            isEvaluating = state.isAiEvaluating && state.selectedCritiqueStudyId == study.id,
                            critique = viewModel.decodeCritique(study.critiqueJson),
                            onExportPng = {
                                viewModel.exportComparisonPng(study) { uri, _ ->
                                    viewModel.shareUri(context, uri, "image/png")
                                }
                            },
                            onExportPdf = {
                                viewModel.exportFieldStudyPdf(study) { uri, _ ->
                                    viewModel.shareUri(context, uri, "application/pdf")
                                }
                            },
                            onRunAi = { viewModel.runAiCritiqueForStudy(study) },
                            onDelete = { studyPendingDelete = study },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    studyPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { studyPendingDelete = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteStudy(target)
                        studyPendingDelete = null
                    },
                    modifier = Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_delete_study"),
                ) {
                    Text(text = stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { studyPendingDelete = null }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.studies_delete_confirm_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                Text(text = stringResource(R.string.studies_delete_confirm_body, target.title))
            },
        )
    }
}

@Composable
private fun StudyRowCard(
    index: Int,
    study: ValueStudyEntity,
    isEvaluating: Boolean,
    critique: com.northfield.notanview.domain.NotanCritique?,
    onExportPng: () -> Unit,
    onExportPdf: () -> Unit,
    onRunAi: () -> Unit,
    onDelete: () -> Unit,
) {
    val origBmp = remember(study.originalPath) { BitmapFactory.decodeFile(study.originalPath) }
    val valBmp = remember(study.valueMapPath) { BitmapFactory.decodeFile(study.valueMapPath) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_study_$index"),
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
                        text = study.title,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.hud_light_shadow_split,
                            study.lightPercent,
                            study.shadowPercent,
                        ),
                        style = MonoMetricStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_delete_study_$index"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.studies_delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThumbnailPane(bitmap = origBmp, modifier = Modifier.weight(1f))
                ThumbnailPane(bitmap = valBmp, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportPng,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_png_$index"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.studies_export_png))
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_pdf_$index"),
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.studies_export_pdf))
                }
                Button(
                    onClick = onRunAi,
                    enabled = !isEvaluating,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_ai_critique_$index"),
                ) {
                    if (isEvaluating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(text = stringResource(R.string.studies_run_ai))
                }
            }

            if (isEvaluating) {
                Text(
                    text = stringResource(R.string.studies_ai_loading),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            critique?.let { cr ->
                HorizontalDivider()
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_ai_critique_$index"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.studies_ai_heading),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = cr.focalAssessment, style = MaterialTheme.typography.bodySmall)
                        Text(text = cr.lightShadowBalance, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = stringResource(R.string.studies_ai_pigment_recipe),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(text = cr.pigmentRecipe, style = MaterialTheme.typography.bodySmall)
                        Text(text = cr.suggestedAdjustment, style = MaterialTheme.typography.bodySmall)
                        if (!cr.isLiveGemini) {
                            Text(
                                text = stringResource(R.string.studies_ai_offline_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThumbnailPane(bitmap: android.graphics.Bitmap?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
