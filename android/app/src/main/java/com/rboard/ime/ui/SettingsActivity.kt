package com.rboard.ime.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rboard.ime.R
import com.rboard.ime.data.RBoardPrefs
import com.rboard.ime.data.RBoardSettings
import com.rboard.ime.data.RBoardThemePreset
import com.rboard.ime.data.TapAnimationMode
import com.rboard.ime.ui.theme.RBoardColors
import com.rboard.ime.ui.theme.RBoardFontFamily
import com.rboard.ime.ui.theme.RBoardTheme
import com.rboard.ime.updates.ReleaseInfo
import com.rboard.ime.updates.UpdateChecker
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RBoardTheme { RBoardStudioApp() } }
    }
}

private enum class StudioTab(val icon: String, val label: String) {
    HOME("⌂", "Home"), CUSTOMIZE("⌨", "Studio"), MORE("•••", "More")
}

@Composable
private fun RBoardStudioApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by RBoardPrefs.observe(context).collectAsState(initial = RBoardSettings())
    var selectedTab by remember { mutableStateOf(StudioTab.HOME) }
    var testText by remember { mutableStateOf("") }

    val currentVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.2.0" }.getOrDefault("1.2.0")
    }
    var releaseInfo by remember { mutableStateOf<ReleaseInfo?>(null) }
    var updateStatus by remember { mutableStateOf("v$currentVersion • Checking...") }

    LaunchedEffect(Unit) {
        val latest = UpdateChecker.checkLatest(currentVersion)
        releaseInfo = latest
        updateStatus = when {
            latest == null -> "v$currentVersion • Up to date"
            latest.isNewer -> "New v${latest.versionName} available!"
            else -> "v$currentVersion • Up to date"
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(RBoardColors.ObsidianBg)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 18.dp).padding(bottom = 86.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(painter = painterResource(id = R.drawable.rboard_logo), contentDescription = "rboard logo", modifier = Modifier.size(40.dp))
                    Column {
                        Text("rboard", color = RBoardColors.PureWhite, fontSize = 24.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
                        Text("Capsule Glass • Bangla & English", color = RBoardColors.TextSecondary, fontSize = 12.sp, fontFamily = RBoardFontFamily)
                    }
                }
                Box(modifier = Modifier.clip(CircleShape).border(1.dp, RBoardColors.RoyalPlum, CircleShape).background(RBoardColors.DeepPurple.copy(alpha = 0.5f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("v$currentVersion", color = RBoardColors.SoftLilac, fontSize = 12.sp, fontFamily = RBoardFontFamily)
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "studio_tab_fade"
            ) { tab ->
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    when (tab) {
                        StudioTab.HOME -> {
                            if (releaseInfo?.isNewer == true) {
                                val info = releaseInfo!!
                                Column(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(RBoardColors.DeepPurple).border(1.5.dp, RBoardColors.SoftLilac, RoundedCornerShape(22.dp)).padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Update Available — rboard v${info.versionName}", color = RBoardColors.PureWhite, fontSize = 15.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
                                    Text("Tap below to download & install the latest rboard APK.", color = RBoardColors.SoftLilac, fontSize = 12.sp, fontFamily = RBoardFontFamily)
                                    Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))) }, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = RBoardColors.SoftLilac)) {
                                        Text("Download & Update", color = RBoardColors.DeepPurple, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }, modifier = Modifier.weight(1f), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = RBoardColors.RoyalPlum)) {
                                    Text("1. Enable rboard", color = RBoardColors.PureWhite, fontFamily = RBoardFontFamily)
                                }
                                Button(onClick = { context.getSystemService(InputMethodManager::class.java)?.showInputMethodPicker() }, modifier = Modifier.weight(1f), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = RBoardColors.SoftLilac)) {
                                    Text("2. Select rboard", color = RBoardColors.DeepPurple, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
                                }
                            }
                            SectionLabel("BENGALI LAYOUTS")
                            CapsuleCard {
                                SettingToggleRow("Avro (অভ্র)", "Phonetic typing (ami → আমি)", settings.avroEnabled) { scope.launch { RBoardPrefs.updateBoolean(context, "avro_enabled", it) } }
                                HorizontalDivider(color = RBoardColors.CardBorder)
                                SettingToggleRow("Jatiyo (জাতীয়)", "National standard layout", settings.jatiyoEnabled) { scope.launch { RBoardPrefs.updateBoolean(context, "jatiyo_enabled", it) } }
                                HorizontalDivider(color = RBoardColors.CardBorder)
                                SettingToggleRow("Probhat (প্রভাত)", "Probhat fixed layout", settings.probhatEnabled) { scope.launch { RBoardPrefs.updateBoolean(context, "probhat_enabled", it) } }
                            }
                            OutlinedTextField(
                                value = testText, onValueChange = { testText = it },
                                placeholder = { Text("Try typing here (e.g. ami bangladesh)...", color = RBoardColors.TextSecondary, fontFamily = RBoardFontFamily) },
                                modifier = Modifier.fillMaxWidth(), shape = CircleShape,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RBoardColors.SoftLilac, unfocusedBorderColor = RBoardColors.CardBorder, focusedTextColor = RBoardColors.PureWhite, unfocusedTextColor = RBoardColors.PureWhite)
                            )
                        }
                        StudioTab.CUSTOMIZE -> {
                            SectionLabel("CUSTOMIZE STUDIO • THEMES")
                            CapsuleCard {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    RBoardThemePreset.entries.chunked(2).forEach { pair ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            pair.forEach { preset ->
                                                val sel = settings.themePreset == preset
                                                Box(
                                                    modifier = Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(18.dp)).background(if (sel) RBoardColors.RoyalPlum else RBoardColors.DarkKey)
                                                        .border(1.5.dp, if (sel) RBoardColors.SoftLilac else RBoardColors.CardBorder, RoundedCornerShape(18.dp)).clickable { scope.launch { RBoardPrefs.setTheme(context, preset) } }.padding(12.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Column {
                                                        Text(preset.title, color = RBoardColors.PureWhite, fontSize = 13.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
                                                        Text(preset.category, color = RBoardColors.SoftLilac, fontSize = 10.sp, fontFamily = RBoardFontFamily)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            SectionLabel("CAPSULE GLASS TRANSPARENCY")
                            CapsuleCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Key Opacity", color = RBoardColors.PureWhite, fontSize = 14.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold)
                                        Text("${(settings.keyAlpha * 100).toInt()}%", color = RBoardColors.SoftLilac, fontSize = 13.sp, fontFamily = RBoardFontFamily)
                                    }
                                    Slider(value = settings.keyAlpha, onValueChange = { v -> scope.launch { RBoardPrefs.setKeyAlpha(context, v) } }, valueRange = 0.40f..1.0f, colors = SliderDefaults.colors(thumbColor = RBoardColors.SoftLilac, activeTrackColor = RBoardColors.RoyalPlum))
                                }
                            }
                            SectionLabel("TAP ANIMATION EFFECT")
                            CapsuleCard {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TapAnimationMode.entries.forEach { anim ->
                                        val selected = settings.tapAnimation == anim
                                        Box(
                                            modifier = Modifier.weight(1f).clip(CircleShape).background(if (selected) RBoardColors.RoyalPlum else RBoardColors.DarkKey)
                                                .border(1.dp, if (selected) RBoardColors.SoftLilac else RBoardColors.CardBorder, CircleShape).clickable { scope.launch { RBoardPrefs.setTapAnimation(context, anim) } }.padding(vertical = 10.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) { Text(anim.title, color = if (selected) RBoardColors.PureWhite else RBoardColors.TextSecondary, fontSize = 11.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold) }
                                    }
                                }
                            }
                        }
                        StudioTab.MORE -> {
                            SectionLabel("HAPTICS & SOUND")
                            CapsuleCard {
                                SettingToggleRow("Sound on keypress", "Crisp tactile click sound", settings.soundEnabled) { scope.launch { RBoardPrefs.updateBoolean(context, "sound_enabled", it) } }
                                HorizontalDivider(color = RBoardColors.CardBorder)
                                SettingToggleRow("Vibrate on keypress", "Native IME tactile haptic feedback", settings.hapticEnabled) { scope.launch { RBoardPrefs.updateBoolean(context, "haptic_enabled", it) } }
                            }
                            SectionLabel("TYPING BEHAVIOR")
                            CapsuleCard {
                                SettingToggleRow("Double-Tap Space for Period", "Double-tap space inserts . or ।", settings.doubleSpacePeriod) { scope.launch { RBoardPrefs.updateBoolean(context, "double_space_period", it) } }
                                HorizontalDivider(color = RBoardColors.CardBorder)
                                SettingToggleRow("Always Show Number Row", "Keep 1-0 / ১-০ visible above QWERTY", settings.showNumberRow) { scope.launch { RBoardPrefs.updateBoolean(context, "number_row", it) } }
                            }
                            SectionLabel("UPDATES & SECURITY")
                            CapsuleCard {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Check for Updates", color = RBoardColors.PureWhite, fontSize = 15.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold)
                                        Text(updateStatus, color = RBoardColors.TextSecondary, fontSize = 12.sp, fontFamily = RBoardFontFamily)
                                    }
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                updateStatus = "Checking..."
                                                val latest = UpdateChecker.checkLatest(currentVersion)
                                                releaseInfo = latest
                                                updateStatus = when { latest == null -> "Could not reach GitHub"; latest.isNewer -> "New v${latest.versionName} available!"; else -> "v$currentVersion • Up to date" }
                                            }
                                        },
                                        shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = RBoardColors.DarkKey)
                                    ) { Text("Check", color = RBoardColors.SoftLilac, fontFamily = RBoardFontFamily) }
                                }
                                HorizontalDivider(color = RBoardColors.CardBorder)
                                SettingToggleRow("Always-On Incognito", "Zero typing telemetry • Auto-shields passwords", settings.incognitoMode) { scope.launch { RBoardPrefs.updateBoolean(context, "incognito_mode", it) } }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp).clip(CircleShape).background(RBoardColors.CardSurface.copy(alpha = 0.94f)).border(1.dp, RBoardColors.CardBorder, CircleShape).padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            StudioTab.entries.forEach { tab ->
                val active = tab == selectedTab
                Box(
                    modifier = Modifier.clip(CircleShape).background(if (active) RBoardColors.RoyalPlum else RBoardColors.ObsidianBg.copy(alpha = 0.01f)).clickable { selectedTab = tab }.padding(horizontal = 22.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) { Text("${tab.icon}  ${tab.label}", color = if (active) RBoardColors.PureWhite else RBoardColors.TextSecondary, fontSize = 13.sp, fontFamily = RBoardFontFamily, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) }
            }
        }
    }
}

@Composable
private fun SectionLabel(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = RBoardColors.TextSecondary, fontSize = 11.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
        Text("•", color = RBoardColors.SoftLilac, fontSize = 14.sp)
    }
}

@Composable
private fun CapsuleCard(content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(RBoardColors.CardSurface.copy(alpha = 0.86f)).border(1.dp, RBoardColors.CardBorder, RoundedCornerShape(22.dp)), content = content)
}

@Composable
private fun SettingToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = RBoardColors.PureWhite, fontSize = 15.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = RBoardColors.TextSecondary, fontSize = 12.sp, fontFamily = RBoardFontFamily)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = RBoardColors.PureWhite, checkedTrackColor = RBoardColors.RoyalPlum, uncheckedThumbColor = RBoardColors.TextSecondary, uncheckedTrackColor = RBoardColors.DarkKey))
    }
}
