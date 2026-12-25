package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.game.FishingMinigameState
import com.example.game.NearbyTarget
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlin.math.hypot

@Composable
fun VirtualAnalogJoystick(
    onDirectionChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(144.dp)
            .testTag("virtual_analog_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.width * 0.36f

                    fun updateFrom(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadius && dist > 0f) {
                            Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                        } else {
                            delta
                        }
                        knobOffset = clamped
                        onDirectionChanged(
                            (clamped.x / maxRadius).coerceIn(-1f, 1f),
                            (clamped.y / maxRadius).coerceIn(-1f, 1f)
                        )
                    }

                    updateFrom(down.position)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        updateFrom(change.position)
                        change.consume()
                    }
                    active = false
                    knobOffset = Offset.Zero
                    onDirectionChanged(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Subtle luminous emerald/gold directional ring glow while actively steering
        if (active) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val knobCenter = Offset(size.width / 2f + knobOffset.x, size.height / 2f + knobOffset.y)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4CE896).copy(alpha = 0.28f),
                            Color(0xFFF2C14E).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = knobCenter,
                        radius = size.minDimension * 0.34f
                    ),
                    radius = size.minDimension * 0.34f,
                    center = knobCenter
                )
            }
        }
        // Ornate Medieval Compass Ring Dial (translucent so world stays clear)
        Image(
            painter = painterResource(id = R.drawable.ui_joy_base),
            contentDescription = "Analog Gerak",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (active) 0.90f else 0.74f)
        )
        // Emerald Crystal Thumb Knob (glides smoothly inside the compass ring)
        Image(
            painter = painterResource(id = R.drawable.ui_joy_knob),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(if (active) 56.dp else 52.dp)
                .alpha(if (active) 0.96f else 0.80f)
        )
    }
}

@Composable
fun ActionButtonsCluster(
    nearbyTarget: NearbyTarget?,
    fishing: FishingMinigameState,
    selectedSeedId: String,
    seedCount: Int,
    heldItemId: String?,
    hpPotionCount: Int,
    hpPotionIconRes: Int = R.drawable.ico_health_potion,
    mpPotionCount: Int = 0,
    mpPotionIconRes: Int = R.drawable.ico_mana_potion,
    sprinting: Boolean,
    inCombatZone: Boolean,
    inPeacefulEstate: Boolean = false,
    equippedTier: Int = 1,
    skillCooldown: Float,
    skill2Cooldown: Float = 0f,
    onPrimaryAction: () -> Unit,
    onFishingReelChanged: (Boolean) -> Unit = {},
    onSpecialSkill: () -> Unit,
    onSkill2: () -> Unit = {},
    onSprintChanged: (Boolean) -> Unit,
    onCycleSeed: () -> Unit,
    onQuickEat: () -> Unit,
    onQuickHpPotion: () -> Unit,
    onQuickMpPotion: () -> Unit = {},
    onClearHeldItem: () -> Unit,
    onRemoveFarmPlot: () -> Unit,
    onRotateFurniture: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isCombatTarget = nearbyTarget is NearbyTarget.Monster || nearbyTarget is NearbyTarget.RaidBoss
    val actionIcon: ImageVector = when {
        fishing.active -> Icons.Filled.Phishing
        nearbyTarget is NearbyTarget.Monster -> Icons.Filled.Whatshot
        nearbyTarget is NearbyTarget.RaidBoss -> Icons.Filled.LocalFireDepartment
        nearbyTarget is NearbyTarget.RaidAltar -> Icons.Filled.LocalFireDepartment
        nearbyTarget is NearbyTarget.TreeNode -> Icons.Filled.Forest
        nearbyTarget is NearbyTarget.MineNode ||
            nearbyTarget is NearbyTarget.MiningCaveEntrance ||
            nearbyTarget is NearbyTarget.MiningCaveExit -> Icons.Filled.Hardware
        nearbyTarget is NearbyTarget.FarmPlot -> Icons.Filled.Agriculture
        nearbyTarget is NearbyTarget.Animal -> Icons.Filled.Pets
        nearbyTarget is NearbyTarget.FishingPier -> Icons.Filled.Phishing
        nearbyTarget is NearbyTarget.HousePortal ||
            nearbyTarget is NearbyTarget.EstateGate ||
            nearbyTarget is NearbyTarget.EstateExitGate ||
            nearbyTarget is NearbyTarget.EstateHouse ||
            nearbyTarget is NearbyTarget.HouseExitDoor -> Icons.Filled.Castle
        nearbyTarget is NearbyTarget.EstateSteward -> Icons.Filled.Storefront
        nearbyTarget is NearbyTarget.PlaceEstateItem ||
            nearbyTarget is NearbyTarget.PlaceHouseFurniture -> Icons.Filled.Agriculture
        nearbyTarget is NearbyTarget.PlacedHouseFurniture -> Icons.Filled.TouchApp
        nearbyTarget is NearbyTarget.Villager -> Icons.Filled.Forum
        nearbyTarget is NearbyTarget.SantaClaus -> Icons.Filled.Storefront
        nearbyTarget is NearbyTarget.TradeBoard ||
            nearbyTarget is NearbyTarget.WeaponStall ||
            nearbyTarget is NearbyTarget.SeedStall ||
            nearbyTarget is NearbyTarget.MagicStall -> Icons.Filled.Storefront
        nearbyTarget is NearbyTarget.QuestBoard -> Icons.Filled.Forum
        nearbyTarget is NearbyTarget.RankMonument -> Icons.Filled.EmojiEvents
        else -> Icons.Filled.TouchApp
    }

    val actionLabel = when {
        fishing.isWaitingForBite -> "Pancing"
        fishing.active -> if (fishing.isReeling) "TARIK!" else "TAHAN!"
        nearbyTarget != null -> nearbyTarget.actionVerb
        else -> "Aksi"
    }

    val seedName = remember(selectedSeedId) {
        GameCatalog.itemById[selectedSeedId]?.name?.replace("Benih ", "") ?: "Benih"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Context prompt chip above buttons when near an interactable
        AnimatedVisibility(
            visible = nearbyTarget != null && !fishing.active,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                color = DeepForestBg.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = nearbyTarget?.label ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = SovereignGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Rotate Furniture button when holding furniture inside the House!
            AnimatedVisibility(
                visible = nearbyTarget is NearbyTarget.PlaceHouseFurniture && !fishing.active,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    onClick = onRotateFurniture,
                    shape = CircleShape,
                    color = SovereignGold.copy(alpha = 0.96f),
                    border = BorderStroke(2.2.dp, Color(0xFFFFF8E1)),
                    modifier = Modifier.size(62.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "↻",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = DeepForestBg
                        )
                        Text(
                            text = "Putar",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepForestBg
                        )
                    }
                }
            }

            // Delete/Pickup button when standing near a Farm Plot in Wilayahku OR Placed Furniture in House
            AnimatedVisibility(
                visible = (nearbyTarget is NearbyTarget.FarmPlot || nearbyTarget is NearbyTarget.PlacedHouseFurniture) && !fishing.active,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    onClick = onRemoveFarmPlot,
                    shape = CircleShape,
                    color = Color(0xFFC62828).copy(alpha = 0.94f),
                    border = BorderStroke(2.2.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("btn_remove_farm_plot")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Angkat",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (nearbyTarget is NearbyTarget.PlacedHouseFurniture) "Angkat" else "Hapus",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            // Big Red "X" Cancel-Hold button right next to Action controls when carrying a seed/item!
            AnimatedVisibility(
                visible = heldItemId != null && !fishing.active,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    onClick = onClearHeldItem,
                    shape = CircleShape,
                    color = Color(0xFFD93838).copy(alpha = 0.94f),
                    border = BorderStroke(2.2.dp, Color(0xFFFFD5D5)),
                    modifier = Modifier
                        .size(66.dp)
                        .testTag("btn_cancel_held_item")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Simpan Barang",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "Simpan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Left sub-column: Skill 2 (Sky Lightning), X (Skill 1 / Seed) & B (Sprint hold)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Skill 2: Tier-colored Sky Lightning Medallion (available outdoors in Lembah Agung!)
                if (!inPeacefulEstate) {
                    val s2Ready = skill2Cooldown <= 0f
                    val s2IconRes = when (equippedTier.coerceIn(1, 5)) {
                        2 -> if (s2Ready) R.drawable.ico_skill2_t2_on else R.drawable.ico_skill2_t2_off
                        3 -> if (s2Ready) R.drawable.ico_skill2_t3_on else R.drawable.ico_skill2_t3_off
                        4 -> if (s2Ready) R.drawable.ico_skill2_t4_on else R.drawable.ico_skill2_t4_off
                        5 -> if (s2Ready) R.drawable.ico_skill2_t5_on else R.drawable.ico_skill2_t5_off
                        else -> if (s2Ready) R.drawable.ico_skill2_t1_on else R.drawable.ico_skill2_t1_off
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clickable(onClick = onSkill2)
                            .testTag("action_skill2_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = s2IconRes),
                            contentDescription = "Jurus Petir Langit",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!s2Ready) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.62f),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${skill2Cooldown.toInt() + 1}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // X: Jurus Aether Skill (in Combat Zones) or Switch Seed (in Safe Valley)
                val showSkill = inCombatZone || isCombatTarget
                val skillReady = skillCooldown <= 0f
                if (showSkill) {
                    Surface(
                        onClick = onSpecialSkill,
                        shape = CircleShape,
                        color = if (skillReady) Color(0xFF4B2B85).copy(alpha = 0.94f) else ForestPanelSurface.copy(alpha = 0.78f),
                        border = BorderStroke(
                            2.dp,
                            if (skillReady) Color(0xFFF2C14E) else MutedSageText
                        ),
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("action_skill_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Jurus Tebasan Aether",
                                tint = if (skillReady) Color(0xFFF2C14E) else MutedSageText,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (skillReady) "Jurus" else "${skillCooldown.toInt() + 1}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    val seedIconRes = com.example.ui.panels.itemIconRes(selectedSeedId)
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .alpha(0.82f)
                            .clickable(onClick = onCycleSeed)
                            .testTag("action_seed_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = if (seedIconRes != null) R.drawable.ui_act_benih_frame else R.drawable.ui_act_benih),
                            contentDescription = "Ganti Benih",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (seedIconRes != null) {
                            Image(
                                painter = painterResource(id = seedIconRes),
                                contentDescription = seedName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(26.dp)
                                    .offset(y = (-5).dp)
                            )
                        }
                        Text(
                            text = "${seedName.take(4)} $seedCount",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF3A2312),
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                        )
                    }
                }

                // B: Hold to Sprint (Ornate Sapphire-Gold Button)
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .alpha(if (sprinting) 0.94f else 0.78f)
                        .testTag("action_sprint_button")
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                onSprintChanged(true)
                                waitForUpOrCancellation()
                                onSprintChanged(false)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_act_lari),
                        contentDescription = "Tahan untuk Lari",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = if (sprinting) "LARI!" else "Lari",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (sprinting) Color(0xFF0D47A1) else Color(0xFF3A2312),
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 11.dp)
                    )
                }
            }

            // Right main column: Y (Eat/Energy) above Giant A (Primary Context Action)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Row of Quick MP Potion + Quick HP Potion + Quick Eat (STA only)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // MP Potion Button (Blue)
                    Surface(
                        onClick = onQuickMpPotion,
                        shape = CircleShape,
                        color = if (mpPotionCount > 0) ForestPanelSurface.copy(alpha = 0.92f) else ForestPanelSurface.copy(alpha = 0.52f),
                        border = BorderStroke(
                            width = 1.8.dp,
                            color = if (mpPotionCount > 0) Color(0xFF4FC3F7).copy(alpha = 0.95f) else Color(0xFF4FC3F7).copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("action_mp_potion_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = mpPotionIconRes),
                                contentDescription = "Minum Potion MP",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(32.dp)
                                    .alpha(if (mpPotionCount > 0) 1f else 0.38f)
                            )
                            Text(
                                text = if (mpPotionCount > 0) "×$mpPotionCount" else "MP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(Color(0xFF1976D2).copy(alpha = if (mpPotionCount > 0) 0.92f else 0.72f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    }

                    // HP Potion Button (Red)
                    Surface(
                        onClick = onQuickHpPotion,
                        shape = CircleShape,
                        color = if (hpPotionCount > 0) ForestPanelSurface.copy(alpha = 0.92f) else ForestPanelSurface.copy(alpha = 0.52f),
                        border = BorderStroke(
                            width = 1.8.dp,
                            color = if (hpPotionCount > 0) CrimsonAlert.copy(alpha = 0.92f) else CrimsonAlert.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("action_hp_potion_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = hpPotionIconRes),
                                contentDescription = "Minum Potion HP",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(32.dp)
                                    .alpha(if (hpPotionCount > 0) 1f else 0.38f)
                            )
                            Text(
                                text = if (hpPotionCount > 0) "×$hpPotionCount" else "HP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(CrimsonAlert.copy(alpha = if (hpPotionCount > 0) 0.90f else 0.72f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    }

                    // Y: Quick Eat for STA (Ornate Bronze-Gold Burger Button)
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .alpha(0.80f)
                            .clickable(onClick = onQuickEat)
                            .testTag("action_eat_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ui_act_makan),
                            contentDescription = "Makan Pulihkan Tenaga",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "Makan",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF3A2312),
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 11.dp)
                        )
                    }
                }

                // A: Primary Tactile Action Button (Ornate Gold Gauntlet Button)
                val highlighted = nearbyTarget != null || fishing.active
                val isBitingFish = fishing.active && !fishing.isWaitingForBite
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .alpha(if (highlighted) 0.90f else 0.76f)
                        .then(
                            if (isBitingFish) {
                                Modifier.pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            onFishingReelChanged(true)
                                            try {
                                                tryAwaitRelease()
                                            } finally {
                                                onFishingReelChanged(false)
                                            }
                                        }
                                    )
                                }
                            } else {
                                Modifier.clickable(onClick = onPrimaryAction)
                            }
                        )
                        .testTag("action_primary_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ui_act_aksi),
                        contentDescription = actionLabel,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = actionLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isCombatTarget -> Color(0xFFB71C1C)
                            fishing.active -> Color(0xFF006064)
                            else -> Color(0xFF3A2312)
                        },
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FishingMinigameOverlay(
    fishing: FishingMinigameState,
    onReelChanged: (Boolean) -> Unit = {},
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fishDef = GameCatalog.itemById[fishing.targetFishId]
    val fishName = fishDef?.name ?: "Ikan"
    val (rarityLabel, rarityColor) = when (fishing.targetFishId) {
        "aether_carp" -> "Legendaris" to Color(0xFFD0A8FF)
        "spark_eel" -> "Epik" to Color(0xFF69D4F5)
        "golden_koi" -> "Langka" to SovereignGold
        else -> "Biasa" to Color(0xFF81E6B5)
    }
    val inGreen = fishing.isInGreenZone
    val progressPct = (fishing.catchProgressFraction * 100f).toInt().coerceIn(0, 100)
    val holdSecText = String.format(java.util.Locale.US, "%.1f", fishing.holdProgressSec)
    val reqSecText = String.format(java.util.Locale.US, "%.1f", fishing.requiredHoldSec)

    Surface(
        modifier = modifier
            .width(332.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onReelChanged(true)
                        try {
                            tryAwaitRelease()
                        } finally {
                            onReelChanged(false)
                        }
                    }
                )
            },
        shape = RoundedCornerShape(18.dp),
        color = DeepForestBg.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.8.dp,
            color = when {
                inGreen -> MeadowEmerald
                fishing.escapeFraction > 0.55f -> CrimsonAlert
                else -> LakeTurquoise
            }
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Phishing, contentDescription = null, tint = LakeTurquoise, modifier = Modifier.size(18.dp))
                    Text(
                        text = "$fishName",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentText
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = rarityColor.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, rarityColor.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "$rarityLabel • ${reqSecText}d",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = rarityColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                IconButton(onClick = onCancel, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Batal Memancing", tint = CrimsonAlert, modifier = Modifier.size(17.dp))
                }
            }

            Text(
                text = when {
                    fishing.escapeFraction > 0.60f && !inGreen -> "AWAS IKAN LEPAS! Segera jaga garis di zona HIJAU!"
                    inGreen -> "BAGUS! Pertahankan garis tetap di dalam zona HIJAU!"
                    else -> "TAHAN tombol TARIK (atau tahan bar ini) agar garis masuk HIJAU!"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    fishing.escapeFraction > 0.60f && !inGreen -> CrimsonAlert
                    inGreen -> MeadowEmerald
                    else -> SovereignGold
                },
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            // Main Tension Bar (Green Safe Zone + Player Line)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            ) {
                // Track
                drawRoundRect(
                    color = ForestPanelSurface,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(14f, 14f)
                )
                // Green Safe Zone
                val zStart = size.width * fishing.zoneStart
                val zWidth = size.width * fishing.zoneWidth
                drawRoundRect(
                    color = if (inGreen) Color(0xFF2FE088) else MeadowEmerald.copy(alpha = 0.72f),
                    topLeft = Offset(zStart, 3f),
                    size = Size(zWidth, size.height - 6f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = if (inGreen) 0.65f else 0.28f),
                    topLeft = Offset(zStart, 3f),
                    size = Size(zWidth, size.height - 6f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6f)
                )

                // Player Tension Line (High-contrast vertical bar)
                val cx = (size.width * fishing.cursorPos).coerceIn(7f, size.width - 7f)
                drawRoundRect(
                    color = Color(0xFF0A1410),
                    topLeft = Offset(cx - 5.5f, 0f),
                    size = Size(11f, size.height),
                    cornerRadius = CornerRadius(5.5f, 5.5f)
                )
                drawRoundRect(
                    color = if (inGreen) SovereignGold else Color.White,
                    topLeft = Offset(cx - 3.6f, 2f),
                    size = Size(7.2f, size.height - 4f),
                    cornerRadius = CornerRadius(3.6f, 3.6f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Catch Hold Progress Bar (fills while line stays inside green zone!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Progres Tarik: $holdSecText / $reqSecText dtk",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentText
                )
                Text(
                    text = "$progressPct%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (inGreen) MeadowEmerald else SovereignGold
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            ) {
                drawRoundRect(
                    color = ForestPanelSurface,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(4f, 4f)
                )
                val fillW = (size.width * fishing.catchProgressFraction).coerceIn(0f, size.width)
                if (fillW > 0f) {
                    drawRoundRect(
                        color = if (inGreen) Color(0xFF39E68C) else SovereignGold,
                        topLeft = Offset.Zero,
                        size = Size(fillW, size.height),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    }
}
