package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SovereignGoldDark
import kotlin.math.roundToInt

@Composable
fun SettingsPanel(
    gold: Long,
    musicVolume: Float,
    sfxVolume: Float,
    onMusicVolumeChanged: (Float) -> Unit,
    onSfxVolumeChanged: (Float) -> Unit,
    onTestSfx: () -> Unit,
    onClose: () -> Unit
) {
    PanelModalFrame(
        title = "Pengaturan Audio",
        subtitle = "Atur keras-kecil suara musik latar & sound efek secara manual",
        icon = Icons.Filled.Settings,
        gold = gold,
        onClose = onClose
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Music (BGM) Volume Control Card
            AudioVolumeCard(
                title = "Suara Musik (BGM)",
                subtitle = "Musik latar petualangan Lembah Agung",
                volume = musicVolume,
                activeIcon = Icons.Filled.MusicNote,
                mutedIcon = Icons.Filled.MusicOff,
                accentColor = MeadowEmerald,
                onVolumeChanged = onMusicVolumeChanged,
                onToggleMute = {
                    onMusicVolumeChanged(if (musicVolume > 0.01f) 0f else 0.65f)
                }
            )

            // 2. Sound Effects (SFX) Volume Control Card
            AudioVolumeCard(
                title = "Sound Efek (SFX)",
                subtitle = "Suara pedang, sihir, menambang, memancing, & tombol UI",
                volume = sfxVolume,
                activeIcon = Icons.Filled.VolumeUp,
                mutedIcon = Icons.Filled.VolumeOff,
                accentColor = LakeTurquoise,
                onVolumeChanged = onSfxVolumeChanged,
                onToggleMute = {
                    onSfxVolumeChanged(if (sfxVolume > 0.01f) 0f else 0.85f)
                    if (sfxVolume <= 0.01f) onTestSfx()
                },
                trailingAction = {
                    Button(
                        onClick = onTestSfx,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = Color(0xFF231507)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Tes Efek", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                }
            )

            // 3. Quick Audio Presets
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepForestBg,
                border = BorderStroke(1.dp, ForestBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Preset Cepat",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = ParchmentText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetButton("Senyap", Modifier.weight(1f)) {
                            onMusicVolumeChanged(0f)
                            onSfxVolumeChanged(0f)
                        }
                        PresetButton("Musik Pelan", Modifier.weight(1f)) {
                            onMusicVolumeChanged(0.30f)
                            onSfxVolumeChanged(0.85f)
                            onTestSfx()
                        }
                        PresetButton("Seimbang", Modifier.weight(1f)) {
                            onMusicVolumeChanged(0.65f)
                            onSfxVolumeChanged(0.85f)
                            onTestSfx()
                        }
                        PresetButton("Penuh 100%", Modifier.weight(1f)) {
                            onMusicVolumeChanged(1.0f)
                            onSfxVolumeChanged(1.0f)
                            onTestSfx()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
private fun AudioVolumeCard(
    title: String,
    subtitle: String,
    volume: Float,
    activeIcon: ImageVector,
    mutedIcon: ImageVector,
    accentColor: Color,
    onVolumeChanged: (Float) -> Unit,
    onToggleMute: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val pct = (volume * 100f).roundToInt().coerceIn(0, 100)
    val isMuted = pct == 0

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DeepForestBg,
        border = BorderStroke(1.2.dp, if (isMuted) ForestBorder else accentColor.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = onToggleMute,
                        shape = CircleShape,
                        color = if (isMuted) CrimsonAlert.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, if (isMuted) CrimsonAlert.copy(alpha = 0.5f) else accentColor),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) mutedIcon else activeIcon,
                            contentDescription = title,
                            tint = if (isMuted) CrimsonAlert else accentColor,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ParchmentText
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isMuted) CrimsonAlert.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (isMuted) "Mati" else "$pct%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMuted) CrimsonAlert else accentColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSageText
                        )
                    }
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }

            // Manual Fine Control Row: [-] [======= Slider =======] [+]
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEDE2C8),
                    border = BorderStroke(1.dp, ForestBorder),
                    modifier = Modifier.size(32.dp)
                ) {
                    IconButton(onClick = { onVolumeChanged((volume - 0.10f).coerceIn(0f, 1f)) }) {
                        Icon(Icons.Filled.Remove, contentDescription = "Kecilkan", tint = ParchmentText, modifier = Modifier.size(16.dp))
                    }
                }

                Slider(
                    value = volume,
                    onValueChange = onVolumeChanged,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = SovereignGoldDark,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = Color(0xFFDCD0B4)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEDE2C8),
                    border = BorderStroke(1.dp, ForestBorder),
                    modifier = Modifier.size(32.dp)
                ) {
                    IconButton(onClick = { onVolumeChanged((volume + 0.10f).coerceIn(0f, 1f)) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Keraskan", tint = ParchmentText, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SovereignGoldDark.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = ParchmentText,
            maxLines = 1
        )
    }
}
