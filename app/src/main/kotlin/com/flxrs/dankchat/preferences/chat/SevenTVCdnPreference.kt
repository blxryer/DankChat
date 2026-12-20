package com.flxrs.dankchat.preferences.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flxrs.dankchat.R
import com.flxrs.dankchat.data.api.seventv.SevenTVCdn
import com.flxrs.dankchat.preferences.components.PreferenceItem
import com.jakewharton.processphoenix.ProcessPhoenix
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** Custom fork: lets the user pick the CDN host 7TV emotes are loaded from. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SevenTVCdnPreferenceItem(isEnabled: Boolean) {
    val dataStore = koinInject<ChatSettingsDataStore>()
    val current = dataStore.currentSettings.collectAsStateWithLifecycle().value.sevenTVCdnHost
    var showSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    PreferenceItem(
        title = stringResource(R.string.custom_preference_7tv_cdn_title),
        summary = current,
        isEnabled = isEnabled,
        onClick = { showSheet = true },
    )

    if (!showSheet) {
        return
    }

    var host by remember(current) { mutableStateOf(current) }
    ModalBottomSheet(
        onDismissRequest = { showSheet = false },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(R.string.custom_preference_7tv_cdn_title),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                TextButton(onClick = { host = SevenTVCdn.OFFICIAL_HOST }) { Text(SevenTVCdn.OFFICIAL_HOST) }
                TextButton(onClick = { host = SevenTVCdn.DEFAULT_HOST }) { Text(SevenTVCdn.DEFAULT_HOST) }
            }
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                value = host,
                onValueChange = { host = it },
                label = { Text(stringResource(R.string.host)) },
                supportingText = { Text(stringResource(R.string.custom_preference_7tv_cdn_hint)) },
                maxLines = 1,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Uri,
                ),
            )
            Button(
                onClick = {
                    val normalized = SevenTVCdn.normalizeHost(host)
                    showSheet = false
                    if (normalized != current) {
                        scope.launch {
                            dataStore.update { it.copy(sevenTVCdnHost = normalized) }
                            ProcessPhoenix.triggerRebirth(context)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text(stringResource(R.string.custom_preference_7tv_cdn_save))
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
