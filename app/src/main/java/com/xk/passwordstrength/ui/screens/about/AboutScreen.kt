package com.xk.passwordstrength.ui.screens.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xk.passwordstrength.BuildConfig
import com.xk.passwordstrength.R
import com.xk.passwordstrength.ui.components.SectionCard
import com.xk.passwordstrength.ui.components.XKLogo

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        XKLogo(size = 96.dp)

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.about_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.about_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(20.dp))

        SectionCard(title = stringResource(R.string.about_crypto_specs)) {
            Text("• " + stringResource(R.string.about_crypto_keystore), style = MaterialTheme.typography.bodyMedium)
            Text("• " + stringResource(R.string.about_crypto_sqlcipher), style = MaterialTheme.typography.bodyMedium)
            Text("• " + stringResource(R.string.about_crypto_secure_random), style = MaterialTheme.typography.bodyMedium)
            Text("• " + stringResource(R.string.about_crypto_entropy), style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(16.dp))

        SectionCard(title = stringResource(R.string.about_licenses)) {
            Text(stringResource(R.string.about_licenses_desc), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(R.string.about_privacy),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = stringResource(R.string.about_zero_trust),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.about_developer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(80.dp))
    }
}
