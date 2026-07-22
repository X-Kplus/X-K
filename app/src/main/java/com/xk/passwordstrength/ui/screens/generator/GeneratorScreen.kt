package com.xk.passwordstrength.ui.screens.generator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xk.passwordstrength.R
import com.xk.passwordstrength.viewmodel.GeneratorViewModel
import com.xk.passwordstrength.ui.theme.XKSurface

@Composable
fun GeneratorScreen(
    viewModel: GeneratorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.generator_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.generator_subtitle),
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(20.dp))

        // Length slider
        Column {
            Text(
                text = stringResource(R.string.generator_length, state.config.length),
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = state.config.length.toFloat(),
                onValueChange = { viewModel.setLength(it.toInt()) },
                valueRange = 4f..128f,
                steps = 0
            )
        }

        Spacer(Modifier.height(8.dp))

        // Character set toggles
        ToggleRow(
            label = stringResource(R.string.generator_include_uppercase),
            checked = state.config.includeUppercase,
            onToggle = viewModel::toggleUppercase
        )
        ToggleRow(
            label = stringResource(R.string.generator_include_lowercase),
            checked = state.config.includeLowercase,
            onToggle = viewModel::toggleLowercase
        )
        ToggleRow(
            label = stringResource(R.string.generator_include_numbers),
            checked = state.config.includeNumbers,
            onToggle = viewModel::toggleNumbers
        )
        ToggleRow(
            label = stringResource(R.string.generator_include_symbols),
            checked = state.config.includeSymbols,
            onToggle = viewModel::toggleSymbols
        )

        Spacer(Modifier.height(4.dp))

        ToggleRow(
            label = stringResource(R.string.generator_exclude_similar),
            checked = state.config.excludeSimilar,
            onToggle = viewModel::toggleExcludeSimilar
        )
        ToggleRow(
            label = stringResource(R.string.generator_exclude_ambiguous),
            checked = state.config.excludeAmbiguous,
            onToggle = viewModel::toggleExcludeAmbiguous
        )

        Spacer(Modifier.height(8.dp))

        // Batch mode toggle and count
        ToggleRow(
            label = stringResource(R.string.generator_batch),
            checked = state.batchMode,
            onToggle = viewModel::setBatchMode
        )
        if (state.batchMode) {
            Column {
                Text(
                    text = stringResource(R.string.generator_batch_count, state.batchCount),
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = state.batchCount.toFloat(),
                    onValueChange = { viewModel.setBatchCount(it.toInt()) },
                    valueRange = 1f..50f,
                    steps = 0
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = viewModel::generate,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.generator_generate))
        }

        if (state.error == "NO_CHARSET") {
            Text(
                text = stringResource(R.string.generator_no_charset),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        if (state.batchMode) {
            state.batchResults.forEachIndexed { index, pw ->
                GeneratedPasswordCard(
                    password = pw,
                    onCopy = { viewModel.copy(index) },
                    onSave = { viewModel.save(index) }
                )
                Spacer(Modifier.height(8.dp))
            }
        } else if (state.generatedPassword.isNotEmpty()) {
            GeneratedPasswordCard(
                password = state.generatedPassword,
                onCopy = { viewModel.copy(-1) },
                onSave = { viewModel.save(-1) }
            )
        } else {
            Text(
                text = stringResource(R.string.generator_empty_output),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun GeneratedPasswordCard(
    password: String,
    onCopy: () -> Unit,
    onSave: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = XKSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = password,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onCopy) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.generator_copy))
            }
        }
    }
}

@Composable
private fun stringResource(resId: Int): String = androidx.compose.ui.res.stringResource(resId)
@Composable
private fun stringResource(resId: Int, vararg args: Any): String = androidx.compose.ui.res.stringResource(resId, *args)
