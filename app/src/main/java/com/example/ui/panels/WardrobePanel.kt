package com.example.ui.panels

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface as AndroidSurface
import android.view.TextureView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.CharacterTiers
import com.example.data.CosmeticCatalog
import com.example.data.CosmeticSlot
import com.example.data.PlayerSave
import com.example.ui.game.GameSpriteAtlas
import com.example.ui.game.drawSprite
import com.example.ui.game.rememberGameSpriteAtlas
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun VideoCharacterPreview(
    rawResId: Int,
    modifier: Modifier = Modifier
) {
    val playerHolder = remember(rawResId) { arrayOfNulls<MediaPlayer>(1) }
    val surfaceHolder = remember(rawResId) { arrayOfNulls<AndroidSurface>(1) }

    DisposableEffect(rawResId) {
        onDispose {
            runCatching { playerHolder[0]?.stop() }
            runCatching { playerHolder[0]?.release() }
            playerHolder[0] = null
            runCatching { surfaceHolder[0]?.release() }
            surfaceHolder[0] = null
        }
    }

    androidx.compose.runtime.key(rawResId) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
            TextureView(ctx).apply {
                val tv = this
                isOpaque = false
                fun updateCenterCropTransform(viewW: Int, viewH: Int, videoW: Int, videoH: Int) {
                    if (viewW <= 0 || viewH <= 0 || videoW <= 0 || videoH <= 0) return
                    val viewAspect = viewW.toFloat() / viewH.toFloat()
                    val videoAspect = videoW.toFloat() / videoH.toFloat()
                    val scaleX: Float
                    val scaleY: Float
                    if (videoAspect > viewAspect) {
                        scaleX = videoAspect / viewAspect
                        scaleY = 1f
                    } else {
                        scaleX = 1f
                        scaleY = viewAspect / videoAspect
                    }
                    val matrix = Matrix()
                    matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
                    tv.setTransform(matrix)
                }

                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                        runCatching { playerHolder[0]?.release() }
                        runCatching { surfaceHolder[0]?.release() }
                        val s = AndroidSurface(st)
                        surfaceHolder[0] = s
                        val mp = MediaPlayer().apply {
                            setSurface(s)
                            setDataSource(ctx, Uri.parse("android.resource://${ctx.packageName}/$rawResId"))
                            isLooping = true
                            setVolume(0f, 0f)
                            setOnVideoSizeChangedListener { _, vw, vh ->
                                updateCenterCropTransform(tv.width, tv.height, vw, vh)
                            }
                            setOnPreparedListener { player ->
                                updateCenterCropTransform(tv.width, tv.height, player.videoWidth, player.videoHeight)
                                player.start()
                            }
                            prepareAsync()
                        }
                        playerHolder[0] = mp
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                        val mp = playerHolder[0] ?: return
                        updateCenterCropTransform(width, height, mp.videoWidth, mp.videoHeight)
                    }

                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        runCatching { playerHolder[0]?.stop() }
                        runCatching { playerHolder[0]?.release() }
                        playerHolder[0] = null
                        runCatching { surfaceHolder[0]?.release() }
                        surfaceHolder[0] = null
                        return true
                    }

                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                }
            }
        }
        )
    }
}

@Composable
fun AnimatedTierCharacterPreview(
    tier: Int,
    fightMode: Boolean,
    atlas: GameSpriteAtlas,
    isFemaleSword: Boolean = false,
    isMage: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tierDef = CharacterTiers.byTier(tier)
    val isSixFrame = isFemaleSword || isMage
    val frames = remember(tier, isSixFrame) {
        if (!isSixFrame) atlas.getTierCharacterFrames(tier) else null
    }
    val sixFrames = remember(tier, isFemaleSword, isMage) {
        when {
            isMage -> atlas.getMageSprites(tier)
            isFemaleSword -> atlas.getFemaleSwordSprites(tier)
            else -> null
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "tier_char_preview")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 62.83f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tier_anim_t"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val footY = size.height * 0.82f

        // Radiant royal pedestal glow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    tierDef.accentColor.copy(alpha = 0.42f),
                    tierDef.accentColor.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(cx, footY),
                radius = size.minDimension * 0.44f
            ),
            topLeft = Offset(cx - size.width * 0.40f, footY - 22f),
            size = Size(size.width * 0.80f, 44f)
        )
        drawOval(
            color = SovereignGold.copy(alpha = 0.55f),
            topLeft = Offset(cx - size.width * 0.30f, footY - 12f),
            size = Size(size.width * 0.60f, 24f),
            style = Stroke(width = 2.5f)
        )

        val bmp = if (sixFrames != null) {
            val idx6 = ((animTime * if (fightMode) 8.5f else 7.2f).toInt()) % 6
            val sheet = if (fightMode) sixFrames.fight else sixFrames.run
            // Melangkah / menyerang menghadap ke depan saat video preview belum tersedia
            sheet.down[idx6]
        } else {
            val tf = frames!!
            val frameIdx = ((animTime * if (fightMode) 7.2f else 6.0f).toInt()) and 3
            if (fightMode) {
                val comboPhase = ((animTime * 0.9f).toInt()) % 5
                when (comboPhase) {
                    0, 1 -> tf.attackRight[frameIdx]
                    2 -> tf.attackDown[frameIdx]
                    3 -> tf.spin
                    else -> tf.attackLeft[frameIdx]
                }
            } else {
                val cycle = ((animTime * 0.55f).toInt()) % 4
                when (cycle) {
                    0 -> tf.down[frameIdx]
                    1 -> tf.right[frameIdx]
                    2 -> tf.up[frameIdx]
                    else -> tf.left[frameIdx]
                }
            }
        }

        val walkBob = if (!fightMode) kotlin.math.abs(kotlin.math.sin(animTime * 6.0f)) * 2.5f else 0f
        val targetH = (size.height * 0.84f).coerceIn(112f, 230f)
        drawSprite(
            bitmap = bmp,
            cx = cx,
            bottomY = footY + 6f - walkBob,
            targetHeight = targetH
        )
    }
}

@Composable
fun CharacterCreationOverlay(
    suggestedName: String,
    onConfirm: (String) -> Unit
) {
    var nameDraft by remember(suggestedName) {
        mutableStateOf(
            if (suggestedName.isBlank() || suggestedName == "Perintis" || suggestedName == "Perintis Lembah") "" else suggestedName
        )
    }
    val tier1 = CharacterTiers.byTier(1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF142419), Color(0xFF1F3326), Color(0xFF101C14))
                )
            )
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 680.dp)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(24.dp),
            color = ForestPanelSurface,
            border = BorderStroke(2.5.dp, SovereignGold),
            shadowElevation = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Cinematic Looping Video Preview of Tier 1 Character (9:16 compact frame)
                Surface(
                    modifier = Modifier
                        .fillMaxHeight(0.92f)
                        .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true),
                    shape = RoundedCornerShape(16.dp),
                    color = DeepForestBg,
                    border = BorderStroke(1.8.dp, SovereignGold.copy(alpha = 0.85f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        VideoCharacterPreview(
                            rawResId = R.raw.preview_char_t1,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xCC1A120B),
                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp, start = 6.dp, end = 6.dp)
                        ) {
                            Text(
                                text = "${tier1.name} (${tier1.levelRangeLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFF4D2),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // RIGHT: Character Name Input & Mulai Button
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Selamat Datang di Lembah Agung",
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Buat Karaktermu",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ParchmentText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Masukkan nama petualangmu. Kamu akan memulai dengan kostum Tier 1 dan membuka Tier 2–5 seiring kenaikan level!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSageText
                    )
                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { if (it.length <= 24) nameDraft = it },
                        label = { Text("Nama Karakter") },
                        placeholder = { Text("Contoh: Arya, KsatriaLembah...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (nameDraft.trim().length >= 2) onConfirm(nameDraft.trim())
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = { onConfirm(nameDraft.trim()) },
                        enabled = nameDraft.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = DeepForestBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "MULAI PETUALANGAN",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WardrobePanel(
    save: PlayerSave,
    onSelectTier: (Int) -> Unit,
    onSelectSkin: (String) -> Unit,
    onSelectHairStyle: (String) -> Unit,
    onSelectHairColor: (String) -> Unit,
    onEquipOrBuyCosmetic: (String) -> Unit,
    onClose: () -> Unit
) {
    val atlas = rememberGameSpriteAtlas()
    var activeTab by remember { mutableIntStateOf(0) }
    var previewTier by remember(save.appearance.equippedTier) { mutableIntStateOf(save.appearance.equippedTier.coerceIn(1, 5)) }
    var fightMode by remember { mutableStateOf(false) }

    val selectedTierDef = CharacterTiers.byTier(previewTier)
    val isUnlocked = CharacterTiers.isUnlocked(previewTier, save.level)
    val isEquipped = save.appearance.equippedTier == previewTier

    val charLabel = when {
        save.appearance.isMage -> "Mage (Sihir)"
        save.appearance.isFemaleSword -> "Perempuan (Pedang)"
        else -> "Pria (Pedang)"
    }
    PanelModalFrame(
        title = "Kostum & Toko Teleportasi",
        subtitle = "$charLabel • Level ${save.level} • Tier 1–5 & Efek Teleportasi",
        icon = Icons.Filled.Checkroom,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf("Kostum & Tier", "Toko Teleportasi"),
                selectedIndex = activeTab,
                onSelect = { activeTab = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (activeTab == 1) {
                TeleportEffectShopContent(
                    save = save,
                    atlas = atlas,
                    onEquipOrBuyCosmetic = onEquipOrBuyCosmetic,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            } else {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LEFT PANE: Live Animated Character Preview + Stats + Equip Button
            Surface(
                modifier = Modifier
                    .weight(0.39f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(16.dp),
                color = DeepForestBg,
                border = BorderStroke(1.6.dp, selectedTierDef.accentColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedTierDef.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedTierDef.levelRangeLabel}  •  +${selectedTierDef.bonusAtk} ATK  +${selectedTierDef.bonusHp} HP",
                            style = MaterialTheme.typography.labelSmall,
                            color = selectedTierDef.accentColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val previewVideoRes = if (save.appearance.isFemaleSword || save.appearance.isMage) {
                        null
                    } else {
                        when (previewTier) {
                            1 -> R.raw.preview_char_t1
                            2 -> R.raw.preview_char_t2
                            3 -> R.raw.preview_char_t3
                            4 -> R.raw.preview_char_t4
                            5 -> R.raw.preview_char_t5
                            else -> null
                        }
                    }
                    if (previewVideoRes != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxHeight(0.96f)
                                    .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true),
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black,
                                border = BorderStroke(1.dp, selectedTierDef.accentColor.copy(alpha = 0.75f))
                            ) {
                                VideoCharacterPreview(
                                    rawResId = previewVideoRes,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    } else {
                        AnimatedTierCharacterPreview(
                            tier = previewTier,
                            fightMode = fightMode,
                            atlas = atlas,
                            isFemaleSword = save.appearance.isFemaleSword,
                            isMage = save.appearance.isMage,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = { fightMode = false },
                                border = BorderStroke(1.dp, if (!fightMode) SovereignGold else ForestBorder),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("Jalan", style = MaterialTheme.typography.labelSmall, color = if (!fightMode) SovereignGold else MutedSageText)
                            }
                            OutlinedButton(
                                onClick = { fightMode = true },
                                border = BorderStroke(1.dp, if (fightMode) SovereignGold else ForestBorder),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("Tarung", style = MaterialTheme.typography.labelSmall, color = if (fightMode) SovereignGold else MutedSageText)
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = { onSelectTier(previewTier) },
                        enabled = isUnlocked && !isEquipped,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEquipped) MeadowEmerald else SovereignGold,
                            contentColor = DeepForestBg,
                            disabledContainerColor = if (isEquipped) MeadowEmerald.copy(alpha = 0.7f) else ForestCardSurface,
                            disabledContentColor = if (isEquipped) DeepForestBg else MutedSageText
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        Text(
                            text = when {
                                isEquipped -> "SEDANG DIPAKAI"
                                isUnlocked -> "PAKAI TIER $previewTier"
                                else -> "TERKUNCI (LV. ${selectedTierDef.minLevel})"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // RIGHT PANE: Grid of Tier 1 - Tier 5
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 6.dp),
                modifier = Modifier
                    .weight(0.61f)
                    .fillMaxHeight()
            ) {
                items(CharacterTiers.all, key = { it.tier }) { tierDef ->
                    val unlocked = CharacterTiers.isUnlocked(tierDef.tier, save.level)
                    val equipped = save.appearance.equippedTier == tierDef.tier
                    val isSelected = previewTier == tierDef.tier
                    val thumb = remember(tierDef.tier, save.appearance.gender) {
                        when {
                            save.appearance.isMage -> atlas.getMageSprites(tierDef.tier).run.down[0]
                            save.appearance.isFemaleSword -> atlas.getFemaleSwordSprites(tierDef.tier).run.down[0]
                            else -> atlas.getTierCharacterFrames(tierDef.tier).down[0]
                        }
                    }

                    Surface(
                        onClick = { previewTier = tierDef.tier },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) DeepForestBg else ForestCardSurface,
                        border = BorderStroke(
                            width = if (isSelected || equipped) 2.dp else 1.2.dp,
                            color = when {
                                equipped -> MeadowEmerald
                                isSelected -> SovereignGold
                                unlocked -> tierDef.accentColor.copy(alpha = 0.7f)
                                else -> ForestBorder
                            }
                        ),
                        shadowElevation = if (isSelected) 4.dp else 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(tierDef.accentColor.copy(alpha = if (unlocked) 0.22f else 0.08f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = thumb,
                                    contentDescription = tierDef.name,
                                    contentScale = ContentScale.Fit,
                                    alpha = if (unlocked) 1f else 0.42f,
                                    modifier = Modifier.size(50.dp)
                                )
                                if (!unlocked) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xCC1A120B),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Lock, contentDescription = "Terkunci", tint = CrimsonAlert, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                } else if (equipped) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MeadowEmerald,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Check, contentDescription = "Dipakai", tint = DeepForestBg, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Tier ${tierDef.tier}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tierDef.levelRangeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) tierDef.accentColor else MutedSageText,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (tierDef.bonusAtk > 0) "+${tierDef.bonusAtk} ATK • +${tierDef.bonusHp} HP" else "Dasar (Adil)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSageText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
            }
        }
    }
}

@Composable
fun TeleportEffectShopContent(
    save: PlayerSave,
    atlas: GameSpriteAtlas,
    onEquipOrBuyCosmetic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val teleportItems = remember { CosmeticCatalog.cosmeticsForSlot(CosmeticSlot.TELEPORT) }
    var selectedId by remember(save.appearance.teleportEffectId) {
        mutableStateOf(
            if (save.appearance.teleportEffectId == "tp_none") "tp_dasar"
            else save.appearance.teleportEffectId
        )
    }
    val selectedDef = CosmeticCatalog.byId[selectedId] ?: teleportItems.first()
    val owned = save.ownsCosmetic(selectedDef.id)
    val equipped = save.appearance.teleportEffectId == selectedDef.id
    val canAfford = save.gold >= selectedDef.goldPrice

    fun tpTierFor(id: String): Int = when (id) {
        "tp_dasar" -> 1
        "tp_elit" -> 2
        "tp_master" -> 3
        else -> 0
    }

    val infiniteTransition = rememberInfiniteTransition(label = "tp_shop_preview")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tp_frame_prog"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // LEFT PANE: Live Animated Teleport Effect Preview over Player's Character
        Surface(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            shape = RoundedCornerShape(16.dp),
            color = DeepForestBg,
            border = BorderStroke(1.6.dp, selectedDef.accentColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedDef.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ParchmentText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedDef.goldPrice > 0) "${selectedDef.rarity} • ${selectedDef.goldPrice} Emas" else "Bawaan • Gratis",
                        style = MaterialTheme.typography.labelSmall,
                        color = selectedDef.accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val heroBmp = remember(save.appearance.equippedTier, save.appearance.gender) {
                    when {
                        save.appearance.isMage -> atlas.getMageSprites(save.appearance.equippedTier).run.down[0]
                        save.appearance.isFemaleSword -> atlas.getFemaleSwordSprites(save.appearance.equippedTier).run.down[0]
                        else -> atlas.getTierCharacterFrames(save.appearance.equippedTier).down[0]
                    }
                }
                val tpTier = tpTierFor(selectedDef.id)
                val tpFrames = remember(tpTier) {
                    if (tpTier > 0) atlas.getTeleportFxFrames(tpTier) else emptyList()
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val cx = size.width / 2f
                    val footY = size.height * 0.78f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(selectedDef.accentColor.copy(alpha = 0.34f), Color.Transparent),
                            center = Offset(cx, footY),
                            radius = size.minDimension * 0.42f
                        ),
                        topLeft = Offset(cx - size.width * 0.36f, footY - 18f),
                        size = Size(size.width * 0.72f, 36f)
                    )
                    val charH = (size.height * 0.50f).coerceIn(72f, 118f)
                    drawSprite(
                        bitmap = heroBmp,
                        cx = cx,
                        bottomY = footY + 4f,
                        targetHeight = charH
                    )
                    if (tpFrames.isNotEmpty()) {
                        val idx = (animProgress * tpFrames.size).toInt().coerceIn(0, tpFrames.lastIndex)
                        drawSprite(
                            bitmap = tpFrames[idx],
                            cx = cx,
                            bottomY = footY + charH * 0.22f,
                            targetHeight = charH * 1.66f
                        )
                    }
                }

                Text(
                    text = selectedDef.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSageText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = { onEquipOrBuyCosmetic(selectedDef.id) },
                    enabled = !equipped && (owned || canAfford),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (equipped) MeadowEmerald else if (owned) SovereignGold else selectedDef.accentColor,
                        contentColor = DeepForestBg,
                        disabledContainerColor = if (equipped) MeadowEmerald.copy(alpha = 0.72f) else ForestCardSurface,
                        disabledContentColor = if (equipped) DeepForestBg else MutedSageText
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                ) {
                    Text(
                        text = when {
                            equipped -> "SEDANG DIPAKAI"
                            owned -> "PAKAI EFEK"
                            canAfford -> "BELI (${selectedDef.goldPrice}G)"
                            else -> "EMAS KURANG (${selectedDef.goldPrice}G)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // RIGHT PANE: Grid of Teleport Effects (Tanpa Efek, Dasar 10rb, Elit 20rb, Master 40rb)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 6.dp),
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
        ) {
            items(teleportItems, key = { it.id }) { item ->
                val isOwned = save.ownsCosmetic(item.id)
                val isEq = save.appearance.teleportEffectId == item.id
                val isSel = selectedId == item.id
                val tierNum = tpTierFor(item.id)
                val thumb = remember(tierNum) {
                    if (tierNum > 0) atlas.getTeleportFxFrames(tierNum).getOrNull(12) else null
                }

                Surface(
                    onClick = { selectedId = item.id },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSel) DeepForestBg else ForestCardSurface,
                    border = BorderStroke(
                        width = if (isSel || isEq) 2.dp else 1.2.dp,
                        color = when {
                            isEq -> MeadowEmerald
                            isSel -> SovereignGold
                            isOwned -> item.accentColor.copy(alpha = 0.75f)
                            else -> ForestBorder
                        }
                    ),
                    shadowElevation = if (isSel) 4.dp else 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .background(
                                    item.primaryColor.copy(alpha = if (isOwned) 0.28f else 0.16f),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (thumb != null) {
                                Image(
                                    bitmap = thumb,
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(56.dp)
                                )
                            } else {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MutedSageText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (isEq) {
                                Surface(
                                    shape = CircleShape,
                                    color = MeadowEmerald,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Check, contentDescription = "Dipakai", tint = DeepForestBg, modifier = Modifier.size(13.dp))
                                    }
                                }
                            } else if (!isOwned) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xCC1A120B),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Lock, contentDescription = "Belum dibeli", tint = SovereignGold, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = ParchmentText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isEq -> "Dipakai"
                                isOwned -> "Dimiliki"
                                else -> "${item.goldPrice} Emas"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                isEq -> MeadowEmerald
                                isOwned -> item.accentColor
                                else -> SovereignGold
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.powerBonus > 0) {
                            Text(
                                text = "+${item.powerBonus} Kekuasaan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSageText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
