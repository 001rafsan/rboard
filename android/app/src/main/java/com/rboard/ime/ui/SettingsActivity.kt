package com.rboard.ime.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rboard.ime.data.RBoardPrefs
import com.rboard.ime.data.RBoardSettings
import com.rboard.ime.data.TapAnimationMode
import com.rboard.ime.ui.theme.RBoardColors
import com.rboard.ime.ui.theme.RBoardTheme
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RBoardTheme {
                RBoardSettingsScreen()
            }
        }
    }
}

@Composable
private fun RBoardSettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by RBoardPrefs.observe(context).collectAsState(initial = RBoardSettings())
    var testText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RBoardColors.ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RBOARD",
                    color = RBoardColors.PureWhite,
                    fontSize = 26.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Offline-First Bangla & English Keyboard",
                    color = RBoardColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, RBoardColors.RoyalPlum, RoundedCornerShape(20.dp))
                    .background(RBoardColors.DeepPurple.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "v1.0.0",
                    color = RBoardColors.SoftLilac,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = RBoardColors.RoyalPlum)
            ) {
                Text("1. Enable rboard", color = RBoardColors.PureWhite)
            }
            Button(
                onClick = {
                    val imm = context.getSystemService(InputMethodManager::class.java)
                    imm?.showInputMethodPicker()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = RBoardColors.SoftLilac)
            ) {
                Text("2. Select rboard", color = RBoardColors.DeepPurple, fontWeight = FontWeight.Bold)
            }
        }

        SectionLabel("BENGALI LAYOUTS")
        NeuSettingsCard {
            SettingToggleRow("Avro (অভ্র)", "Phonetic typing (ami → আমি)", settings.avroEnabled) {
                scope.launch { RBoardPrefs.updateBoolean(context, "avro_enabled", it) }
            }
            HorizontalDivider(color = RBoardColors.CardBorder)
            SettingToggleRow("Jatiyo (জাতীয়)", "National standard layout (ক খ গ)", settings.jatiyoEnabled) {
                scope.launch { RBoardPrefs.updateBoolean(context, "jatiyo_enabled", it) }
            }
            HorizontalDivider(color = RBoardColors.CardBorder)
            SettingToggleRow("Probhat (প্রভাত)", "Probhat fixed layout", settings.probhatEnabled) {
                scope.launch { RBoardPrefs.updateBoolean(context, "probhat_enabled", it) }
            }
        }

        SectionLabel("TYPING & SOUND")
        NeuSettingsCard {
            SettingToggleRow("Sound on keypress", "Mechanical tactile clicks", settings.soundEnabled) {
                scope.launch { RBoardPrefs.updateBoolean(context, "sound_enabled", it) }
            }
            HorizontalDivider(color = RBoardColors.CardBorder)
            SettingToggleRow("Vibrate on keypress", "Crisp haptic feedback", settings.hapticEnabled) {
                scope.launch { RBoardPrefs.updateBoolean(context, "haptic_enabled", it) }
            }
            HorizontalDivider(color = RBoardColors.CardBorder)
            SettingToggleRow("Show Number Row", "Always show 1-0 / ১-০ row", settings.showNumberRow) {
                scope.launch { RBoardPrefs.updateBoolean(context, "number_row", it) }
            }
        }

        SectionLabel("TAP ANIMATION EFFECT")
        NeuSettingsCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TapAnimationMode.entries.forEach { anim ->
                    val selected = settings.tapAnimation == anim
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) RBoardColors.RoyalPlum else RBoardColors.DarkKey)
                            .border(
                                1.dp,
                                if (selected) RBoardColors.SoftLilac else RBoardColors.CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { scope.launch { RBoardPrefs.setTapAnimation(context, anim) } }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = anim.title.split(" ").first(),
                            color = if (selected) RBoardColors.PureWhite else RBoardColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        SectionLabel("SECURITY & PRIVACY")
        NeuSettingsCard {
            SettingToggleRow(
                "Always-On Incognito",
                "Zero suggestion caching • No Internet permission • Auto-shields passwords",
                settings.incognitoMode
            ) {
                scope.launch { RBoardPrefs.updateBoolean(context, "incognito_mode", it) }
            }
        }

        OutlinedTextField(
            value = testText,
            onValueChange = { testText = it },
            placeholder = { Text("Try typing here (e.g. ami bangladesh)...", color = RBoardColors.TextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RBoardColors.SoftLilac,
                unfocusedBorderColor = RBoardColors.CardBorder,
                focusedTextColor = RBoardColors.PureWhite,
                unfocusedTextColor = RBoardColors.PureWhite
            )
        )
    }
}

@Composable
private fun SectionLabel(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = RBoardColors.TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Text(text = "•", color = RBoardColors.SoftLilac, fontSize = 14.sp)
    }
}

@Composable
private fun NeuSettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(RBoardColors.CardSurface)
            .border(1.dp, RBoardColors.CardBorder, RoundedCornerShape(18.dp)),
        content = content
    )
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = RBoardColors.PureWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = RBoardColors.TextSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = RBoardColors.PureWhite,
                checkedTrackColor = RBoardColors.RoyalPlum,
                uncheckedThumbColor = RBoardColors.TextSecondary,
                uncheckedTrackColor = RBoardColors.DarkKey
            )
        )
    }
}
