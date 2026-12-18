// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.github.khemraj73coder.translitkeyboard.core.Mode
import io.github.khemraj73coder.translitkeyboard.core.Transliterator
import io.github.khemraj73coder.translitkeyboard.ime.KeyboardSettings

private const val SERVICE_ID =
    "io.github.khemraj73coder.translitkeyboard/io.github.khemraj73coder.translitkeyboard.ime.NepaliInputMethodService"
private const val PRIVACY_URL =
    "https://github.com/khemraj73-coder/nepali-translit-keyboard/blob/main/PRIVACY.md"

class MainActivity : ComponentActivity() {
    private val resumeTick = mutableIntStateOf(0)

    override fun onResume() {
        super.onResume()
        resumeTick.intValue++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SetupScreen(resumeTick.intValue) }
    }
}

@Composable
private fun SetupScreen(resumeTick: Int) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(KeyboardSettings.PREFS, Context.MODE_PRIVATE)
    }
    var modeName by remember {
        mutableStateOf(prefs.getString(KeyboardSettings.KEY_MODE, "lenient") ?: "lenient")
    }
    var haptics by remember {
        mutableStateOf(prefs.getBoolean(KeyboardSettings.KEY_HAPTICS, true))
    }
    var themeName by remember {
        mutableStateOf(prefs.getString(KeyboardSettings.KEY_THEME, "system") ?: "system")
    }
    val mode = if (modeName == "strict") Mode.STRICT else Mode.LENIENT

    val configuration = LocalConfiguration.current
    val systemDark = (configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val dark = when (themeName) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodyMedium)
                SetupCard(resumeTick)
                TestCard(mode)
                SettingsCard(
                    modeName = modeName,
                    onMode = {
                        modeName = it
                        prefs.edit().putString(KeyboardSettings.KEY_MODE, it).apply()
                    },
                    haptics = haptics,
                    onHaptics = {
                        haptics = it
                        prefs.edit().putBoolean(KeyboardSettings.KEY_HAPTICS, it).apply()
                    },
                    themeName = themeName,
                    onTheme = {
                        themeName = it
                        prefs.edit().putString(KeyboardSettings.KEY_THEME, it).apply()
                    }
                )
                PrivacyCard()
                AboutCard()
            }
        }
    }
}

@Composable
private fun SetupCard(resumeTick: Int) {
    val context = LocalContext.current
    val imm = remember { context.getSystemService(InputMethodManager::class.java) }
    // resumeTick is read so status refreshes when returning from Settings.
    val enabled = resumeTick >= 0 && imm.enabledInputMethodList.any { it.id == SERVICE_ID }
    val selected = resumeTick >= 0 &&
        Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.contains(SERVICE_ID) == true
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.setup_title), style = MaterialTheme.typography.titleMedium)
            StatusRow(stringResource(R.string.step1_enable), enabled)
            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.step1_enable)) }
            StatusRow(stringResource(R.string.step2_select), selected)
            Button(
                onClick = { imm.showInputMethodPicker() },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.step2_select)) }
        }
    }
}

@Composable
private fun StatusRow(label: String, done: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(if (done) "✓ " + stringResource(R.string.status_done) else "○ " + stringResource(R.string.status_todo))
    }
}

@Composable
private fun TestCard(mode: Mode) {
    var sample by remember { mutableStateOf("ma ghar jaanchu") }
    val clipboard = LocalClipboardManager.current
    val preview = runCatching { Transliterator.translit(sample, mode) }.getOrDefault(sample)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.test_title), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = sample,
                onValueChange = { sample = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.test_hint)) },
                singleLine = false
            )
            Text(preview, style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { clipboard.setText(AnnotatedString(preview)) }) {
                    Text(stringResource(R.string.copy))
                }
                OutlinedButton(onClick = { sample = "" }) {
                    Text(stringResource(R.string.clear))
                }
            }
            Text(stringResource(R.string.example_line), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingsCard(
    modeName: String,
    onMode: (String) -> Unit,
    haptics: Boolean,
    onHaptics: (Boolean) -> Unit,
    themeName: String,
    onTheme: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.mode_label), style = MaterialTheme.typography.labelLarge)
            RadioRow(stringResource(R.string.mode_lenient), modeName == "lenient") { onMode("lenient") }
            RadioRow(stringResource(R.string.mode_strict), modeName == "strict") { onMode("strict") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.haptics_label))
                Switch(checked = haptics, onCheckedChange = onHaptics)
            }
            Text(stringResource(R.string.theme_label), style = MaterialTheme.typography.labelLarge)
            RadioRow(stringResource(R.string.theme_system), themeName == "system") { onTheme("system") }
            RadioRow(stringResource(R.string.theme_light), themeName == "light") { onTheme("light") }
            RadioRow(stringResource(R.string.theme_dark), themeName == "dark") { onTheme("dark") }
        }
    }
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun PrivacyCard() {
    val context = LocalContext.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.privacy_text))
            Text(stringResource(R.string.password_note), style = MaterialTheme.typography.bodySmall)
            OutlinedButton(
                onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) }
            ) { Text(stringResource(R.string.privacy_button)) }
        }
    }
}

@Composable
private fun AboutCard() {
    val context = LocalContext.current
    val version = remember {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.about_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.version_label) + ": " + version)
            Text(stringResource(R.string.author_line))
        }
    }
}
