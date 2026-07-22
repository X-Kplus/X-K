package com.xk.passwordstrength.ui.screens.home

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xk.passwordstrength.R
import com.xk.passwordstrength.ui.components.ChecklistItem
import com.xk.passwordstrength.ui.components.CrackTimeRow
import com.xk.passwordstrength.ui.components.SectionCard
import com.xk.passwordstrength.ui.components.StrengthGauge
import com.xk.passwordstrength.ui.components.XKLogo
import com.xk.passwordstrength.ui.theme.XKSurface

@Composable
fun HomeScreen(
    onNavigateToGenerator: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val analysis = state.analysis

    LaunchedEffect(state.copied, state.saved) {
        if (state.copied || state.saved) {
            kotlinx.coroutines.delay(2000)
            viewModel.resetFlags()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header with logo + title
        Row(verticalAlignment = Alignment.CenterVertically) {
            XKLogo(size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Password input field
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = { Text(stringResource(R.string.home_password_placeholder)) },
            singleLine = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            visualTransformation = if (state.showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                Row {
                    IconButton(onClick = { viewModel.toggleShowPassword() }) {
                        Icon(
                            imageVector = if (state.showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = stringResource(R.string.home_show_password)
                        )
                    }
                    if (state.password.isNotEmpty()) {
                        IconButton(onClick = { viewModel.copyPassword() }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.home_copy))
                        }
                    }
                }
            }
        )

        // Action buttons row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.saveToHistory("Home") },
                enabled = state.password.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.home_save_to_history))
            }
            Button(
                onClick = { viewModel.clearInput() },
                enabled = state.password.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.home_clear))
            }
        }

        if (state.copied) {
            Text(
                text = stringResource(R.string.home_copied),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (state.saved) {
            Text(
                text = stringResource(R.string.home_saved),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        if (state.password.isEmpty()) {
            Text(
                text = stringResource(R.string.rec_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // Strength gauge
            Card(
                colors = CardDefaults.cardColors(containerColor = XKSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StrengthGauge(
                        score = analysis.score,
                        tier = analysis.tier,
                        size = 160.dp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(analysis.tier.displayRes),
                        style = MaterialTheme.typography.titleLarge,
                        color = analysis.tier.color
                    )
                    Text(
                        text = stringResource(R.string.home_bits_of_entropy, analysis.entropyBits),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Checklist
            SectionCard(title = null) {
                ChecklistItem(
                    text = stringResource(R.string.check_length, analysis.length),
                    passed = analysis.length >= 12
                )
                ChecklistItem(
                    text = stringResource(R.string.check_uppercase),
                    passed = analysis.hasUppercase
                )
                ChecklistItem(
                    text = stringResource(R.string.check_lowercase),
                    passed = analysis.hasLowercase
                )
                ChecklistItem(
                    text = stringResource(R.string.check_numbers),
                    passed = analysis.hasDigits
                )
                ChecklistItem(
                    text = stringResource(R.string.check_symbols),
                    passed = analysis.hasSymbols
                )
                ChecklistItem(
                    text = stringResource(R.string.check_no_repeats),
                    passed = !analysis.hasRepeats
                )
                ChecklistItem(
                    text = stringResource(R.string.check_no_sequences),
                    passed = !analysis.hasSequences
                )
                ChecklistItem(
                    text = stringResource(R.string.check_no_keyboard),
                    passed = !analysis.hasKeyboardPatterns
                )
                ChecklistItem(
                    text = stringResource(R.string.check_no_dictionary),
                    passed = !analysis.isDictionaryWord
                )
            }

            Spacer(Modifier.height(16.dp))

            // Crack time estimates
            SectionCard(title = stringResource(R.string.crack_time_title)) {
                CrackTimeRow(
                    label = stringResource(R.string.crack_time_online),
                    estimate = analysis.crackTimeOnline
                )
                CrackTimeRow(
                    label = stringResource(R.string.crack_time_offline),
                    estimate = analysis.crackTimeOffline
                )
                CrackTimeRow(
                    label = stringResource(R.string.crack_time_gpu),
                    estimate = analysis.crackTimeGpu
                )
            }

            Spacer(Modifier.height(16.dp))

            // Recommendations
            SectionCard(title = stringResource(R.string.recommendations_title)) {
                state.recommendations.forEach { resId ->
                    Text(
                        text = "• " + stringResource(resId),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
