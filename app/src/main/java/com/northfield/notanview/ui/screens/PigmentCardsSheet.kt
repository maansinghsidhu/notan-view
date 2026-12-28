package com.northfield.notanview.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.notanview.R
import com.northfield.notanview.ui.NotanViewModel
import com.northfield.notanview.ui.theme.MonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PigmentCardsSheet(viewModel: NotanViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var spotTitle by rememberSaveable { mutableStateOf("") }
    var mixFormula by rememberSaveable { mutableStateOf("") }
    var paperNotes by rememberSaveable { mutableStateOf("") }
    var selectedMedium by rememberSaveable { mutableStateOf("Watercolor") }

    val mediumOptions = listOf(
        "Watercolor" to stringResource(R.string.pigments_medium_watercolor),
        "Oil" to stringResource(R.string.pigments_medium_oil),
        "Gouache" to stringResource(R.string.pigments_medium_gouache),
    )

    ModalBottomSheet(
        onDismissRequest = viewModel::closeSheet,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_pigments")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pigments_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                IconButton(
                    onClick = viewModel::closeSheet,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_pigments"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_close),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                mediumOptions.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedMedium == key,
                        onClick = { selectedMedium = key },
                        label = { Text(text = label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_medium_$key"),
                    )
                }
            }

            OutlinedTextField(
                value = spotTitle,
                onValueChange = { spotTitle = it },
                label = { Text(text = stringResource(R.string.pigments_field_spot)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_pigment_spot"),
            )

            OutlinedTextField(
                value = mixFormula,
                onValueChange = { mixFormula = it },
                label = { Text(text = stringResource(R.string.pigments_field_mix)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_pigment_mix"),
            )

            OutlinedTextField(
                value = paperNotes,
                onValueChange = { paperNotes = it },
                label = { Text(text = stringResource(R.string.pigments_field_paper)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_pigment_paper"),
            )

            Button(
                onClick = {
                    viewModel.addPigmentCard(
                        spotTitle = spotTitle,
                        medium = selectedMedium,
                        mixFormula = mixFormula,
                        paperNotes = paperNotes,
                    )
                    spotTitle = ""
                    mixFormula = ""
                    paperNotes = ""
                },
                enabled = spotTitle.isNotBlank() && mixFormula.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_pigment_card"),
            ) {
                Text(text = stringResource(R.string.pigments_save_btn))
            }

            if (state.pigmentCards.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.pigments_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.pigments_empty_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(state.pigmentCards, key = { _, card -> card.id }) { idx, card ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("card_pigment_$idx"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "${card.spotTitle} · ${card.medium}",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = card.mixFormula,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = card.valueRangeTag,
                                            style = MonoMetricStyle,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        if (card.paperNotes.isNotBlank()) {
                                            Text(
                                                text = card.paperNotes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deletePigmentCard(card.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("btn_delete_pigment_$idx"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = stringResource(R.string.pigments_delete_btn),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
