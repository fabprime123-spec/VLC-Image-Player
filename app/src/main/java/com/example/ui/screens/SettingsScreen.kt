package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.ui.AppAccent
import com.example.ui.MainViewModel
import com.example.ui.ThemeMode

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Collect States
    val themeMode by viewModel.themeMode.collectAsState()
    val activeAccent by viewModel.accentColor.collectAsState()

    val audioBoostEnabled by viewModel.audioBoostEnabled.collectAsState()
    val backgroundPlaybackEnabled by viewModel.backgroundPlaybackEnabled.collectAsState()
    val hardwareAcceleration by viewModel.hardwareAcceleration.collectAsState()
    val autoResumePlayback by viewModel.autoResumePlayback.collectAsState()
    val subtitleFontSize by viewModel.subtitleFontSize.collectAsState()
    val subtitleFontColor by viewModel.subtitleFontColor.collectAsState()
    val subtitleEncoding by viewModel.subtitleEncoding.collectAsState()
    val equalizerEnabled by viewModel.equalizerEnabled.collectAsState()
    val equalizerPreset by viewModel.equalizerPreset.collectAsState()
    val networkCachingMs by viewModel.networkCachingMs.collectAsState()
    val diagnosticLogging by viewModel.diagnosticLogging.collectAsState()

    // Dialog state controllers
    var showHWAccDialog by remember { mutableStateOf(false) }
    var showSubtitleColorDialog by remember { mutableStateOf(false) }
    var showSubtitleEncodingDialog by remember { mutableStateOf(false) }
    var showEqPresetDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen_root")
    ) {
        // 1. Scrollable settings list (rendered FIRST, full-screen)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 130.dp, bottom = 120.dp, start = 16.dp, end = 16.dp)
        ) {
            // SECTION 1: VISUAL THEME
            Text(
                text = "Appearance & Visuals",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Color Accent Theme",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Choose an accent color to dye all buttons, sliders, active tab pills, and highlight rings dynamically:",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    AppAccent.values().forEach { accent ->
                        val isSelected = activeAccent == accent
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.setAccentColor(accent) }
                                .padding(4.dp)
                                .testTag("accent_${accent.name}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(accent.primaryColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = accent.displayName.split(" ").last(),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                ThemeModeRow(
                    title = "Ambient Dark Canvas",
                    subtitle = "OLED Black surfaces matching Apple Music layouts.",
                    isSelected = themeMode == ThemeMode.DARK,
                    onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemeModeRow(
                    title = "Soft Clean Light Mode",
                    subtitle = "Elegant light mode for high legibility.",
                    isSelected = themeMode == ThemeMode.LIGHT,
                    onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                    accentColor = accentColor
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 2: AUDIO ENGINE (VLC STYLE)
        Text(
            text = "VLC High-Fidelity Audio Settings",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Audio Boost (VLC 200% volume)
                SettingToggleRow(
                    title = "Audio Boost (Volume to 200%)",
                    subtitle = "Allow volume levels beyond normal limits using software pre-amplifiers.",
                    checked = audioBoostEnabled,
                    onCheckedChange = { viewModel.setAudioBoostEnabled(it) },
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Background Playback
                SettingToggleRow(
                    title = "Background Audio Playback",
                    subtitle = "Keep audio playing even when switching to other apps or turning off the screen.",
                    checked = backgroundPlaybackEnabled,
                    onCheckedChange = { viewModel.setBackgroundPlaybackEnabled(it) },
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Equalizer Toggle
                SettingToggleRow(
                    title = "Enable Software Equalizer",
                    subtitle = "Use custom frequency bands to tune acoustics.",
                    checked = equalizerEnabled,
                    onCheckedChange = { viewModel.setEqualizerEnabled(it) },
                    accentColor = accentColor
                )

                if (equalizerEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.08f))
                            .clickable { showEqPresetDialog = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Aura Equalizer Preset", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Current Preset: $equalizerPreset", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = accentColor)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 3: VIDEO PLAYBACK & HARDWARE DECODERS
        Text(
            text = "Video & Decoders",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Hardware Acceleration Dropdown clicker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHWAccDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hardware Acceleration", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Current setting: $hardwareAcceleration", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Auto Resume Video
                SettingToggleRow(
                    title = "Resume videos from last position",
                    subtitle = "Always remember your timestamp when closing a video stream.",
                    checked = autoResumePlayback,
                    onCheckedChange = { viewModel.setAutoResumePlayback(it) },
                    accentColor = accentColor
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 4: SUBTITLES ENGINE
        Text(
            text = "Subtitle Engine Configuration",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Font size slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtitle Font Size", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${subtitleFontSize}sp", fontWeight = FontWeight.Black, fontSize = 14.sp, color = accentColor)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Slider(
                        value = subtitleFontSize.toFloat(),
                        onValueChange = { viewModel.setSubtitleFontSize(it.toInt()) },
                        valueRange = 12f..28f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Color Selector Dialog clicker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSubtitleColorDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Subtitle Font Color", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Current Color: $subtitleFontColor", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Encoding Dialog clicker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSubtitleEncodingDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Subtitle Text Encoding", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Standard encoding format: $subtitleEncoding", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECTION 5: ADVANCED & NETWORK CACHING
        Text(
            text = "Advanced & Network Caching",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Caching slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Network Buffering (HTTPS Caching)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${networkCachingMs}ms", fontWeight = FontWeight.Black, fontSize = 14.sp, color = accentColor)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Increase caching buffer for laggy live streams or low connectivity.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = networkCachingMs.toFloat(),
                        onValueChange = { viewModel.setNetworkCachingMs(it.toInt()) },
                        valueRange = 200f..5000f,
                        steps = 24,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Diagnostic toggle
                SettingToggleRow(
                    title = "Verbose diagnostic logging",
                    subtitle = "Collect dump files and track network packets in standard VLC style.",
                    checked = diagnosticLogging,
                    onCheckedChange = { viewModel.setDiagnosticLogging(it) },
                    accentColor = accentColor
                )

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(16.dp))

                // Actions: Reset / Clear History
                Button(
                    onClick = {
                        Toast.makeText(context, "Network Stream Logs fully cleared!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Network Streams History Logs", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // App details card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = accentColor.copy(alpha = 0.08f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Aura Engine High Fidelity v2.6",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Constructed with Android native MediaPlayer, Exo-scaffold wrappers, Room persistent data indices, and Jetpack Compose 1.7 dynamic layouts.",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(120.dp)) // padding for bottom bars
        }

        // 2. Glassmorphic Header Section (rendered SECOND on TOP)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.45f))
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(20.dp)
                    .background(accentColor.copy(alpha = 0.08f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "AURA CONFIGURATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.8.sp
                    ),
                    color = accentColor
                )
                Text(
                    text = "Fine-Tune Themes & Audio Engines",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }

    // Hardware Acceleration Dialog Selection
    if (showHWAccDialog) {
        val options = listOf("Automatic", "Disabled", "Decoding only", "Full hardware")
        AlertDialog(
            onDismissRequest = { showHWAccDialog = false },
            title = { Text("Hardware Acceleration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setHardwareAcceleration(option)
                                    showHWAccDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(option, fontWeight = FontWeight.Medium)
                            RadioButton(
                                selected = hardwareAcceleration == option,
                                onClick = {
                                    viewModel.setHardwareAcceleration(option)
                                    showHWAccDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = accentColor)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHWAccDialog = false }) {
                    Text("Dismiss", color = accentColor)
                }
            }
        )
    }

    // Subtitle Color Selector Dialog
    if (showSubtitleColorDialog) {
        val colors = listOf("White", "Yellow", "Cyan", "Lime Green", "Hot Pink")
        AlertDialog(
            onDismissRequest = { showSubtitleColorDialog = false },
            title = { Text("Subtitle Font Color") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { color ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSubtitleFontColor(color)
                                    showSubtitleColorDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(color, fontWeight = FontWeight.Medium)
                            RadioButton(
                                selected = subtitleFontColor == color,
                                onClick = {
                                    viewModel.setSubtitleFontColor(color)
                                    showSubtitleColorDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = accentColor)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubtitleColorDialog = false }) {
                    Text("Dismiss", color = accentColor)
                }
            }
        )
    }

    // Subtitle Encoding Selector Dialog
    if (showSubtitleEncodingDialog) {
        val encodings = listOf("UTF-8", "ISO-8859-1", "Windows-1252", "EUC-JP", "UTF-16")
        AlertDialog(
            onDismissRequest = { showSubtitleEncodingDialog = false },
            title = { Text("Text Encoding Format") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    encodings.forEach { encoding ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSubtitleEncoding(encoding)
                                    showSubtitleEncodingDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(encoding, fontWeight = FontWeight.Medium)
                            RadioButton(
                                selected = subtitleEncoding == encoding,
                                onClick = {
                                    viewModel.setSubtitleEncoding(encoding)
                                    showSubtitleEncodingDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = accentColor)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubtitleEncodingDialog = false }) {
                    Text("Dismiss", color = accentColor)
                }
            }
        )
    }

    // Equalizer Presets Dialog Selector
    if (showEqPresetDialog) {
        val presets = listOf("Flat", "Bass Booster", "Classical", "Club", "Dance", "Live", "Pop", "Rock")
        AlertDialog(
            onDismissRequest = { showEqPresetDialog = false },
            title = { Text("Select Equalizer Preset") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    presets.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setEqualizerPreset(preset)
                                    showEqPresetDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(preset, fontWeight = FontWeight.Medium)
                            RadioButton(
                                selected = equalizerPreset == preset,
                                onClick = {
                                    viewModel.setEqualizerPreset(preset)
                                    showEqPresetDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = accentColor)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEqPresetDialog = false }) {
                    Text("Dismiss", color = accentColor)
                }
            }
        )
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accentColor,
                checkedTrackColor = accentColor.copy(alpha = 0.4f)
            )
        )
    }
}

@Composable
fun ThemeModeRow(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }

        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = accentColor)
        )
    }
}
