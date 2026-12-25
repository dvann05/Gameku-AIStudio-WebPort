package com.example.ui.panels

import android.graphics.BitmapFactory
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChristmasEvent
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SovereignGoldDark
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun EventAnnouncementPopup(
    playerName: String,
    giftCount: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!ChristmasEvent.isActive()) return

    // Smooth spring entrance animation every time the popup opens
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val cardScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.84f,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = 320f),
        label = "eventPopupScale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "eventPopupAlpha"
    )

    // Continuous festive animation clock (snowflakes, twinkling fairy lights, cute sprite bobbing)
    val infinite = rememberInfiniteTransition(label = "eventFestiveAnim")
    val animCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowCycle"
    )
    val bobFloat by infinite.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cuteBob"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val giftProgress = (giftCount.toFloat() / ChristmasEvent.EXCHANGE_COST.toFloat()).coerceIn(0f, 1f)

    // Dimmed full-screen scrim (consumes background touches)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07110D).copy(alpha = 0.78f * cardAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFFFBF2),
            border = BorderStroke(2.4.dp, SovereignGold),
            shadowElevation = 22.dp,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 660.dp)
                .fillMaxHeight(0.91f)
                .scale(cardScale)
                .alpha(cardAlpha)
                .testTag("event_announcement_popup")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // =====================================================================
                // 1. TOP FESTIVE HEADER: Fairy Lights + Snowflakes + Big Title + X Close
                // =====================================================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF7B1520), Color(0xFF3E181B), Color(0xFF123F2B))
                            )
                        )
                        .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)
                ) {
                    // Animated fairy lights garland + falling snow + golden sparkles
                    Canvas(modifier = Modifier.matchParentSize()) {
                        // Top curved garland wire with glowing colored Christmas bulbs
                        val wirePath = Path().apply {
                            moveTo(0f, 4f)
                            quadraticTo(size.width * 0.25f, 18f, size.width * 0.50f, 8f)
                            quadraticTo(size.width * 0.75f, 18f, size.width, 4f)
                        }
                        drawPath(wirePath, Color(0xFF1A3A24), style = Stroke(width = 2.4f, cap = StrokeCap.Round))

                        val bulbColors = listOf(
                            Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFF4BE08A), Color(0xFF64E3FF)
                        )
                        val bulbCount = 12
                        for (b in 0 until bulbCount) {
                            val frac = (b + 0.5f) / bulbCount
                            val bx = size.width * frac
                            val by = 7f + sin(frac * PI.toFloat() * 2f).let { kotlin.math.abs(it) } * 7f
                            val twinkle = 0.55f + 0.45f * sin(animCycle * 6.283f * 2f + b * 1.1f)
                            val col = bulbColors[b % bulbColors.size]
                            drawCircle(col.copy(alpha = 0.28f * twinkle), radius = 8.5f, center = Offset(bx, by))
                            drawCircle(col.copy(alpha = 0.95f), radius = 3.2f, center = Offset(bx, by))
                            drawCircle(Color.White.copy(alpha = 0.8f * twinkle), radius = 1.2f, center = Offset(bx - 0.8f, by - 0.8f))
                        }

                        // Soft falling snow & golden starlight
                        for (i in 0 until 20) {
                            val sx = (((i * 61f) + sin(animCycle * 6.283f + i) * 16f) % size.width + size.width) % size.width
                            val sy = ((animCycle * size.height * 1.35f + i * 17f) % (size.height + 10f)) - 5f
                            val isGold = i % 4 == 0
                            drawCircle(
                                color = if (isGold) Color(0xFFFFE58F).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.55f),
                                radius = if (isGold) 2.3f else 1.9f,
                                center = Offset(sx, sy)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, end = 38.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SovereignGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color(0xFFFFDC85))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE082),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "EVENT SEDANG BERLANGSUNG • s/d 2 JANUARI 2027",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFEBA8)
                                )
                            }
                        }
                        Text(
                            text = "EVENT NATAL LEMBAH AGUNG",
                            fontSize = 21.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFF6D6),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Selamat datang kembali, $playerName! Buru Kado Natal & raih senjata eksklusif permanen!",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFE7F5EC),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Prominent High-Contrast Top-Right Close Button (X)
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF4D0E15),
                        border = BorderStroke(1.8.dp, Color(0xFFFFDC85)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(36.dp)
                            .testTag("event_popup_close_button")
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Tutup Event",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Gold divider ribbon under header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFB37D1E), Color(0xFFFFE082), Color(0xFFB37D1E))
                            )
                        )
                )

                // =====================================================================
                // 2. SCROLLABLE BODY: Cute Snowy Diorama + Steps + Rewards + Footer
                // =====================================================================
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // A. CUTE ILLUSTRATED WINTER DIORAMA STAGE (4 Animated Characters on Snow!)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF14313D),
                        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.70f)),
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                        ) {
                            // Painted starry winter twilight + snow hills + falling snowflakes backdrop
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF132D42), Color(0xFF1E4C5E), Color(0xFF2B6B6B))
                                    )
                                )
                                // Warm golden moon glow
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFFFFF2B8).copy(alpha = 0.42f * glowPulse), Color.Transparent),
                                        center = Offset(size.width * 0.5f, size.height * 0.25f),
                                        radius = size.height * 0.85f
                                    ),
                                    radius = size.height * 0.85f,
                                    center = Offset(size.width * 0.5f, size.height * 0.25f)
                                )
                                // Soft snow hill foreground
                                val hill = Path().apply {
                                    moveTo(0f, size.height * 0.72f)
                                    quadraticTo(size.width * 0.28f, size.height * 0.58f, size.width * 0.55f, size.height * 0.70f)
                                    quadraticTo(size.width * 0.80f, size.height * 0.80f, size.width, size.height * 0.66f)
                                    lineTo(size.width, size.height)
                                    lineTo(0f, size.height)
                                    close()
                                }
                                drawPath(hill, Color(0xFFEAF7FC))
                                val frontHill = Path().apply {
                                    moveTo(0f, size.height * 0.80f)
                                    quadraticTo(size.width * 0.5f, size.height * 0.72f, size.width, size.height * 0.82f)
                                    lineTo(size.width, size.height)
                                    lineTo(0f, size.height)
                                    close()
                                }
                                drawPath(frontHill, Color(0xFFF8FDFF))

                                // Drifting snowflakes across diorama
                                for (i in 0 until 22) {
                                    val sx = (((i * 47f) + sin(animCycle * 6.283f + i * 0.8f) * 14f) % size.width + size.width) % size.width
                                    val sy = ((animCycle * size.height * 1.4f + i * 23f) % (size.height + 8f)) - 4f
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.75f),
                                        radius = if (i % 3 == 0) 2.5f else 1.7f,
                                        center = Offset(sx, sy)
                                    )
                                }
                            }

                            // 4 Cute Animated Sprites standing on the snowy hill!
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                DioramaCharacterSlot(label = "Pohon Natal", pillColor = Color(0xFF175234)) {
                                    AnimatedSpriteFrame(
                                        resId = R.drawable.spr_tree_christmas_sheet,
                                        cols = 4,
                                        rows = 2,
                                        frameIndex = ((animCycle * 16f).toInt() % 8),
                                        modifier = Modifier.size(72.dp)
                                    )
                                }
                                DioramaCharacterSlot(label = "Sinterklas", pillColor = Color(0xFFB7242A)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.spr_npc_santa),
                                        contentDescription = "Sinterklas",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(70.dp)
                                            .offset(y = bobFloat.dp)
                                    )
                                }
                                DioramaCharacterSlot(label = "Manusia Salju", pillColor = Color(0xFF1D6985)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.spr_prop_snowman),
                                        contentDescription = "Manusia Salju",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .offset(y = (-bobFloat * 0.65f).dp)
                                    )
                                }
                                DioramaCharacterSlot(label = "Goblin Kado", pillColor = Color(0xFF7A441B)) {
                                    AnimatedSpriteFrame(
                                        resId = R.drawable.spr_sheet_gift_goblin,
                                        cols = 6,
                                        rows = 4,
                                        frameIndex = ((animCycle * 24f).toInt() % 6),
                                        modifier = Modifier
                                            .size(66.dp)
                                            .offset(y = (sin(animCycle * 18.84f) * 3.2f).dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live Kado Natal Collection Progress Strip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF4DC),
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ico_christmas_gift),
                                contentDescription = "Kado Natal",
                                modifier = Modifier.size(26.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Kado Natal Kamu",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ParchmentText
                                    )
                                    Text(
                                        text = "$giftCount / ${ChristmasEvent.EXCHANGE_COST} Kado",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CrimsonAlert
                                    )
                                }
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                ) {
                                    drawRoundRect(
                                        color = Color(0xFFE6D5B0),
                                        size = size,
                                        cornerRadius = CornerRadius(4f, 4f)
                                    )
                                    val w = (size.width * giftProgress).coerceIn(0f, size.width)
                                    if (w > 0f) {
                                        drawRoundRect(
                                            brush = Brush.horizontalGradient(listOf(CrimsonAlert, SovereignGold)),
                                            size = Size(w, size.height),
                                            cornerRadius = CornerRadius(4f, 4f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // B. CARA MENDAPATKAN HADIAH (3 Illustrated Flow Cards with Arrows)
                    SectionRibbonTitle(title = "Cara Mendapatkan Hadiah Event", accent = CrimsonAlert)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        EventStepCard(
                            stepNum = "1",
                            title = "Buru Goblin Kado",
                            desc = "46 Goblin lincah tersebar di semua map. Kejar & kalahkan!",
                            accent = CrimsonAlert,
                            modifier = Modifier.weight(1f)
                        ) {
                            AnimatedSpriteFrame(
                                resId = R.drawable.spr_sheet_gift_goblin,
                                cols = 6,
                                rows = 4,
                                frameIndex = ((animCycle * 24f).toInt() % 6),
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = SovereignGoldDark,
                            modifier = Modifier.size(16.dp)
                        )
                        EventStepCard(
                            stepNum = "2",
                            title = "Kumpulkan Kado",
                            desc = "1 Goblin = 1 Kado Natal. Kumpulkan 500 Kado Natal!",
                            accent = SovereignGoldDark,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ico_christmas_gift),
                                contentDescription = "Kado Natal",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(42.dp)
                                    .offset(y = (bobFloat * 0.45f).dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = SovereignGoldDark,
                            modifier = Modifier.size(16.dp)
                        )
                        EventStepCard(
                            stepNum = "3",
                            title = "Tukar di Sinterklas",
                            desc = "Temui Sinterklas di Alun-Alun Desa untuk tukar hadiah!",
                            accent = MeadowEmerald,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.spr_npc_santa),
                                contentDescription = "NPC Sinterklas",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    // C. HADIAH EKSKLUSIF PERMANEN (Premium Illustrated Weapon Cards)
                    SectionRibbonTitle(title = "Hadiah Eksklusif Permanen (500 Kado)", accent = SovereignGoldDark)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EventRewardShowcaseCard(
                            iconRes = R.drawable.ico_sword_christmas,
                            title = "Pedang Kristal Natal",
                            classTag = "Ksatria & Pedang Wanita",
                            statMain = "+120 ATK",
                            statBonus = "Es Natal +20% • Crit +12% • Bos +15%",
                            accent = Color(0xFF1A7A9E),
                            bgStart = Color(0xFFEAF7FC),
                            bgEnd = Color(0xFFFFFAF0),
                            glowAlpha = glowPulse,
                            modifier = Modifier.weight(1f)
                        )
                        EventRewardShowcaseCard(
                            iconRes = R.drawable.ico_staff_christmas,
                            title = "Tongkat Bintang Natal",
                            classTag = "Khusus Mage",
                            statMain = "+120 MATK",
                            statBonus = "Es Natal +20% • Crit +12% • Bos +15%",
                            accent = Color(0xFF7B3FA0),
                            bgStart = Color(0xFFF5EEFC),
                            bgEnd = Color(0xFFFFFAF0),
                            glowAlpha = glowPulse,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // D. FOOTER INFO + START HUNTING CTA
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF3EAD5),
                        border = BorderStroke(1.dp, ForestBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Mulai 3 Jan 2027 dekorasi, Goblin & sisa Kado hilang otomatis — senjata hadiah yang sudah ditukar tetap PERMANEN selamanya!",
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                color = MutedSageText,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAlert,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Text("Mulai Berburu!", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DioramaCharacterSlot(
    label: String,
    pillColor: Color,
    content: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        content()
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = pillColor.copy(alpha = 0.92f),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.65f))
        ) {
            Text(
                text = label,
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
            )
        }
    }
}

@Composable
private fun SectionRibbonTitle(title: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(15.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ParchmentText
        )
    }
}

@Composable
private fun EventStepCard(
    stepNum: String,
    title: String,
    desc: String,
    accent: Color,
    modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFFFAF4E6),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.48f)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier
                        .size(19.dp)
                        .align(Alignment.TopStart)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(stepNum, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.11f)),
                    contentAlignment = Alignment.Center
                ) {
                    artwork()
                }
            }
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ParchmentText,
                textAlign = TextAlign.Center
            )
            Text(
                text = desc,
                fontSize = 9.5.sp,
                lineHeight = 12.5.sp,
                color = MutedSageText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EventRewardShowcaseCard(
    iconRes: Int,
    title: String,
    classTag: String,
    statMain: String,
    statBonus: String,
    accent: Color,
    bgStart: Color,
    bgEnd: Color,
    glowAlpha: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.62f)),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.32f * glowAlpha), Color.Transparent)
                        )
                    )
                }
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(5.dp)) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ParchmentText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent
                    ) {
                        Text(
                            text = statMain,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SovereignGold.copy(alpha = 0.28f),
                        border = BorderStroke(0.7.dp, SovereignGoldDark.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "PERMANEN",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SovereignGoldDark,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "$classTag • $statBonus",
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp,
                    color = MutedSageText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AnimatedSpriteFrame(
    resId: Int,
    cols: Int,
    rows: Int,
    frameIndex: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sheet = remember(resId) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
    }
    if (sheet == null) return
    val totalFrames = (cols * rows).coerceAtLeast(1)
    val safeIdx = ((frameIndex % totalFrames) + totalFrames) % totalFrames
    val col = safeIdx % cols
    val row = safeIdx / cols
    val frameW = sheet.width / cols
    val frameH = sheet.height / rows

    Canvas(modifier = modifier.clip(RoundedCornerShape(6.dp))) {
        drawImage(
            image = sheet,
            srcOffset = IntOffset(col * frameW, row * frameH),
            srcSize = IntSize(frameW, frameH),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
        )
    }
}
