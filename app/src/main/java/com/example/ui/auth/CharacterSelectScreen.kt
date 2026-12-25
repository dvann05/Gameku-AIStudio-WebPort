package com.example.ui.auth

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CharacterAppearance
import com.example.data.CharacterSlotInfo
import com.example.data.GameRepository
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlinx.coroutines.launch

@Composable
fun CharacterSelectScreen(
    repository: GameRepository,
    userId: String,
    accountLabel: String,
    defaultSuggestedName: String,
    onSelectSlot: (slotId: String, displayName: String) -> Unit,
    onSignOut: () -> Unit,
    showSignOut: Boolean = true
) {
    val scope = rememberCoroutineScope()
    var slots by remember(userId) { mutableStateOf<List<CharacterSlotInfo>>(emptyList()) }
    var isLoading by remember(userId) { mutableStateOf(true) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Create character dialog state
    var creatingSlot by remember { mutableStateOf<CharacterSlotInfo?>(null) }
    var newCharName by remember { mutableStateOf("") }
    var newCharGender by remember { mutableStateOf(CharacterAppearance.GENDER_MALE) }

    // Delete character confirmation dialog state
    var deletingSlot by remember { mutableStateOf<CharacterSlotInfo?>(null) }

    fun reloadSlots() {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                slots = repository.loadCharacterSlots(userId)
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Gagal memuat slot karakter."
                slots = GameRepository.CHARACTER_SLOT_IDS.mapIndexed { idx, id ->
                    CharacterSlotInfo(slotIndex = idx, slotId = id, save = null)
                }
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(userId) {
        reloadSlots()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed golden-hour valley key art
        Image(
            painter = painterResource(id = R.drawable.img_valley_hero_1797529714282),
            contentDescription = "Panorama Lembah Agung",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Rich atmospheric vignette scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to DeepForestBg.copy(alpha = 0.88f),
                            0.55f to DeepForestBg.copy(alpha = 0.72f),
                            1.0f to DeepForestBg.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Bar: Title + Account Info + Switch Google Account / Logout button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_lembah_agung_emblem_1797529721408),
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Text(
                            text = "PILIH KARAKTER",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SovereignGold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "$accountLabel  •  4 Slot Karakter",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSageText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (showSignOut) {
                    OutlinedButton(
                        onClick = onSignOut,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DeepForestBg.copy(alpha = 0.72f),
                            contentColor = ParchmentText
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = CrimsonAlert,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ganti Akun Google",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = CrimsonAlert.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Content: 4 Vertical 9:16 Rectangular Slot Cards lined up Left -> Right
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = SovereignGold)
                        Text(
                            text = "Memuat 4 Slot Karakter...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentText
                        )
                    }
                } else {
                    val gap = 14.dp
                    val maxCardW = ((maxWidth - gap * 3) / 4f).coerceAtLeast(80.dp)
                    val heightFromW = maxCardW * (16f / 9f)
                    val cardHeight = minOf(maxHeight, heightFromW).coerceAtLeast(150.dp)
                    val cardWidth = cardHeight * (9f / 16f)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        slots.forEach { slot ->
                            CharacterSlotCard9x16(
                                slot = slot,
                                cardWidth = cardWidth,
                                cardHeight = cardHeight,
                                enabled = !isBusy,
                                onCreateClick = {
                                    newCharName = if (slot.slotIndex == 0) defaultSuggestedName.take(24) else ""
                                    newCharGender = CharacterAppearance.GENDER_MALE
                                    creatingSlot = slot
                                },
                                onPlayClick = {
                                    val save = slot.save ?: return@CharacterSlotCard9x16
                                    onSelectSlot(slot.slotId, save.displayName)
                                },
                                onDeleteClick = {
                                    deletingSlot = slot
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog: Create New Character in Selected Slot
    val targetCreateSlot = creatingSlot
    if (targetCreateSlot != null) {
        val cleaned = newCharName.trim()
        AlertDialog(
            onDismissRequest = { if (!isBusy) creatingSlot = null },
            containerColor = ForestPanelSurface,
            titleContentColor = SovereignGold,
            textContentColor = ParchmentText,
            title = {
                Text(
                    text = "Buat Karakter — Slot ${targetCreateSlot.slotIndex + 1}",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih karakter & masukkan nama untuk Slot ${targetCreateSlot.slotIndex + 1}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSageText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GenderOptionCard(
                            label = "Pria",
                            sublabel = "Pedang",
                            gender = CharacterAppearance.GENDER_MALE,
                            selected = newCharGender == CharacterAppearance.GENDER_MALE,
                            onClick = { newCharGender = CharacterAppearance.GENDER_MALE },
                            modifier = Modifier.weight(1f)
                        )
                        GenderOptionCard(
                            label = "Wanita",
                            sublabel = "Pedang",
                            gender = CharacterAppearance.GENDER_FEMALE_SWORD,
                            selected = newCharGender == CharacterAppearance.GENDER_FEMALE_SWORD,
                            onClick = { newCharGender = CharacterAppearance.GENDER_FEMALE_SWORD },
                            modifier = Modifier.weight(1f)
                        )
                        GenderOptionCard(
                            label = "Mage",
                            sublabel = "Sihir",
                            gender = CharacterAppearance.GENDER_MAGE,
                            selected = newCharGender == CharacterAppearance.GENDER_MAGE,
                            onClick = { newCharGender = CharacterAppearance.GENDER_MAGE },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = newCharName,
                        onValueChange = { if (it.length <= 30) newCharName = it },
                        label = { Text("Nama Karakter") },
                        placeholder = { Text("Contoh: Ksatria Lembah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cleaned.isBlank() || isBusy) return@Button
                        isBusy = true
                        scope.launch {
                            val res = repository.createCharacterInSlot(
                                userId = userId,
                                slotId = targetCreateSlot.slotId,
                                displayName = cleaned,
                                gender = newCharGender
                            )
                            isBusy = false
                            res.fold(
                                onSuccess = { created ->
                                    creatingSlot = null
                                    onSelectSlot(targetCreateSlot.slotId, created.displayName)
                                },
                                onFailure = { err ->
                                    errorMessage = err.localizedMessage ?: "Gagal membuat karakter."
                                    creatingSlot = null
                                }
                            )
                        }
                    },
                    enabled = cleaned.isNotBlank() && !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SovereignGold,
                        contentColor = DeepForestBg
                    )
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = DeepForestBg,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text("Buat & Mainkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { creatingSlot = null },
                    enabled = !isBusy
                ) {
                    Text("Batal", color = MutedSageText)
                }
            }
        )
    }

    // Dialog: Confirm Delete Character
    val targetDeleteSlot = deletingSlot
    if (targetDeleteSlot != null && targetDeleteSlot.save != null) {
        AlertDialog(
            onDismissRequest = { if (!isBusy) deletingSlot = null },
            containerColor = ForestPanelSurface,
            titleContentColor = CrimsonAlert,
            textContentColor = ParchmentText,
            title = {
                Text("Hapus Karakter Slot ${targetDeleteSlot.slotIndex + 1}?", fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Text(
                    text = "Karakter \"${targetDeleteSlot.save.displayName}\" (Lv.${targetDeleteSlot.save.level}) beserta seluruh progres di slot ini akan dihapus permanen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isBusy) return@Button
                        isBusy = true
                        scope.launch {
                            repository.deleteCharacterSlot(userId, targetDeleteSlot.slotId)
                            isBusy = false
                            deletingSlot = null
                            reloadSlots()
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert,
                        contentColor = ParchmentText
                    )
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingSlot = null },
                    enabled = !isBusy
                ) {
                    Text("Batal", color = MutedSageText)
                }
            }
        )
    }
}

@Composable
private fun CharacterSlotCard9x16(
    slot: CharacterSlotInfo,
    cardWidth: Dp,
    cardHeight: Dp,
    enabled: Boolean,
    onCreateClick: () -> Unit,
    onPlayClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val save = slot.save
    val isEmpty = save == null
    val compact = cardHeight < 220.dp

    Surface(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .testTag("character_slot_${slot.slotIndex + 1}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled) {
                if (isEmpty) onCreateClick() else onPlayClick()
            },
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (isEmpty) 1.5.dp else 2.dp,
            color = if (isEmpty) SovereignGold.copy(alpha = 0.45f) else SovereignGold
        ),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isEmpty) {
                            listOf(
                                ForestPanelSurface.copy(alpha = 0.84f),
                                DeepForestBg.copy(alpha = 0.92f)
                            )
                        } else {
                            listOf(
                                ForestCardSurface.copy(alpha = 0.94f),
                                ForestPanelSurface.copy(alpha = 0.96f),
                                DeepForestBg.copy(alpha = 0.98f)
                            )
                        }
                    )
                )
        ) {
            if (isEmpty) {
                // EMPTY SLOT: Vertical 9:16 card with "+" Create Character CTA
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = DeepForestBg.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, ForestBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "SLOT ${slot.slotIndex + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MutedSageText,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(if (compact) 46.dp else 56.dp),
                            shape = CircleShape,
                            color = SovereignGold.copy(alpha = 0.16f),
                            border = BorderStroke(2.dp, SovereignGold.copy(alpha = 0.85f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Buat Karakter",
                                    tint = SovereignGold,
                                    modifier = Modifier.size(if (compact) 28.dp else 34.dp)
                                )
                            }
                        }

                        Text(
                            text = "Buat Karakter",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = ParchmentText,
                            textAlign = TextAlign.Center,
                            fontSize = if (compact) 11.sp else 13.sp,
                            maxLines = 2
                        )
                    }

                    Text(
                        text = "Slot Kosong",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSageText.copy(alpha = 0.75f),
                        fontSize = 10.sp
                    )
                }
            } else {
                // FILLED SLOT: Vertical 9:16 character showcase card
                val previewBitmap = rememberCharacterPreviewBitmap(
                    tier = save.appearance.equippedTier,
                    gender = save.appearance.gender
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header row: Slot badge + Delete icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SovereignGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Text(
                                text = "SLOT ${slot.slotIndex + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SovereignGold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        IconButton(
                            onClick = onDeleteClick,
                            enabled = enabled,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Hapus Karakter",
                                tint = CrimsonAlert.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Character portrait medallion
                    Box(
                        modifier = Modifier
                            .size(if (compact) 58.dp else 76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        SovereignGold.copy(alpha = 0.28f),
                                        DeepForestBg.copy(alpha = 0.88f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap,
                                contentDescription = save.displayName,
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.Medium,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            )
                        }
                    }

                    // Character details
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = save.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ParchmentText,
                            fontSize = if (compact) 11.sp else 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Lv.${save.level}  •  Rumah ${save.houseLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MeadowEmerald,
                            fontSize = if (compact) 9.sp else 10.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "${save.gold} Emas",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold,
                            fontSize = if (compact) 9.sp else 10.sp,
                            maxLines = 1
                        )
                    }

                    // Play CTA button
                    Button(
                        onClick = onPlayClick,
                        enabled = enabled,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = DeepForestBg
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 28.dp else 34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Mainkan",
                            fontSize = if (compact) 10.sp else 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GenderOptionCard(
    label: String,
    sublabel: String,
    gender: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bmp = rememberCharacterPreviewBitmap(tier = 1, gender = gender)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) SovereignGold.copy(alpha = 0.22f) else ForestCardSurface.copy(alpha = 0.8f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) SovereignGold else ForestBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.size(48.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selected) SovereignGold else ParchmentText,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = sublabel,
                fontSize = 9.sp,
                color = MutedSageText,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun rememberCharacterPreviewBitmap(tier: Int, gender: String): ImageBitmap? {
    val context = LocalContext.current
    val safeTier = tier.coerceIn(1, 5)
    return remember(context, safeTier, gender) {
        val (resId, cols) = when (gender) {
            CharacterAppearance.GENDER_FEMALE_SWORD -> {
                val femaleRes = when (safeTier) {
                    2 -> R.drawable.spr_char_f_t2_run
                    3 -> R.drawable.spr_char_f_t3_run
                    4 -> R.drawable.spr_char_f_t4_run
                    5 -> R.drawable.spr_char_f_t5_run
                    else -> R.drawable.spr_char_f_sword_run
                }
                femaleRes to 6
            }
            CharacterAppearance.GENDER_MAGE -> {
                val mageRes = when (safeTier) {
                    2 -> R.drawable.spr_char_m_t2_run
                    3 -> R.drawable.spr_char_m_t3_run
                    4 -> R.drawable.spr_char_m_t4_run
                    5 -> R.drawable.spr_char_m_t5_run
                    else -> R.drawable.spr_char_m_t1_run
                }
                mageRes to 6
            }
            else -> {
                val maleRes = when (safeTier) {
                    2 -> R.drawable.spr_char_t2_run
                    3 -> R.drawable.spr_char_t3_run
                    4 -> R.drawable.spr_char_t4_run
                    5 -> R.drawable.spr_char_t5_run
                    else -> R.drawable.spr_char_t1_run
                }
                maleRes to 4
            }
        }
        runCatching {
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val sheet = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return@runCatching null
            val cw = (sheet.width / cols).coerceAtLeast(1)
            val ch = (sheet.height / 4).coerceAtLeast(1)
            val frame = Bitmap.createBitmap(sheet, 0, 0, cw, ch)
            sheet.recycle()
            frame.asImageBitmap()
        }.getOrNull()
    }
}
