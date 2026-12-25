package com.example.ui.panels

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BossRaidSession
import com.example.data.CombatCatalog
import com.example.data.MapLandmarkDef
import com.example.data.PartyMemberInfo
import com.example.game.GameWorldUiState
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WorldMapPanel(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    onSetWaypoint: (MapLandmarkDef) -> Unit,
    onClearWaypoint: () -> Unit,
    onFastTravel: (MapLandmarkDef) -> Unit,
    onClose: () -> Unit
) {
    var selectedLandmark by remember {
        mutableStateOf(CombatCatalog.landmarks.firstOrNull { it.id == "goblin_wilds" } ?: CombatCatalog.landmarks.first())
    }
    var filterTab by remember { mutableIntStateOf(0) } // 0=Semua, 1=Desa & Sumber, 2=Hunt & Raid
    var mapZoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val filteredLandmarks = remember(filterTab) {
        when (filterTab) {
            1 -> CombatCatalog.landmarks.filter { it.category == "SAFE" || it.category == "RESOURCE" }
            2 -> CombatCatalog.landmarks.filter { it.category == "HUNT" || it.category == "RAID" }
            else -> CombatCatalog.landmarks
        }
    }

    val mapLabelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFF7F2E4")
            textAlign = Paint.Align.CENTER
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 1.5f, android.graphics.Color.argb(235, 8, 14, 10))
        }
    }

    PanelModalFrame(
        title = "Peta Benua Lembah Agung (14.000 × 9.600)",
        subtitle = "18 Wilayah • Ketuk lokasi untuk penanda/teleport, geser & zoom untuk jelajahi benua",
        icon = Icons.Filled.Map,
        gold = state.save.gold,
        onClose = onClose
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Interactive Zoomable Full Continent Atlas Canvas + Legend
            Column(
                modifier = Modifier
                    .weight(1.28f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepForestBg,
                    border = BorderStroke(1.3.dp, SovereignGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .clipToBounds()
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(mapZoom, panOffset) {
                                    detectTapGestures { tapOffset ->
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        val cx = w / 2f
                                        val cy = h / 2f
                                        val unscaledX = ((tapOffset.x - panOffset.x - cx) / mapZoom) + cx
                                        val unscaledY = ((tapOffset.y - panOffset.y - cy) / mapZoom) + cy
                                        val worldX = (unscaledX / w) * WorldBounds.WIDTH
                                        val worldY = (unscaledY / h) * WorldBounds.HEIGHT
                                        val nearest = CombatCatalog.landmarks.minByOrNull { lm ->
                                            hypot(lm.worldX - worldX, lm.worldY - worldY)
                                        }
                                        if (nearest != null) {
                                            selectedLandmark = nearest
                                        }
                                    }
                                }
                                .pointerInput(mapZoom) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        if (mapZoom > 1f) {
                                            val maxPanX = size.width * (mapZoom - 1f) / 2f
                                            val maxPanY = size.height * (mapZoom - 1f) / 2f
                                            panOffset = Offset(
                                                x = (panOffset.x + dragAmount.x).coerceIn(-maxPanX, maxPanX),
                                                y = (panOffset.y + dragAmount.y).coerceIn(-maxPanY, maxPanY)
                                            )
                                        }
                                    }
                                }
                        ) {
                            val sx = size.width / WorldBounds.WIDTH
                            val sy = size.height / WorldBounds.HEIGHT
                            val center = Offset(size.width / 2f, size.height / 2f)

                            withTransform({
                                translate(left = panOffset.x, top = panOffset.y)
                                scale(scaleX = mapZoom, scaleY = mapZoom, pivot = center)
                            }) {
                                // 1. All 18 Continent Biomes (14,000 x 9,600)
                                drawRoundRect(
                                    color = Color(0xFF47854E),
                                    size = size,
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                                // Row 0: Far North Expansion (y: 0..2400)
                                drawRect(Color(0xFF1E5238), Offset.Zero, Size(3200f * sx, 2400f * sy)) // Hutan Pinus Utara
                                drawRect(Color(0xFF5FA658), Offset(3200f * sx, 1050f * sy), Size(2400f * sx, 1350f * sy)) // Bukit Kincir Utara
                                drawRect(Color(0xFF8F7B58), Offset(3200f * sx, 0f), Size(2400f * sx, 1050f * sy)) // Tambang Emas Purba
                                drawRect(Color(0xFF285858), Offset(5600f * sx, 0f), Size(2600f * sx, 2400f * sy)) // Hutan Salju Utara
                                drawRect(Color(0xFFCDE7F5), Offset(8200f * sx, 0f), Size(5800f * sx, 2400f * sy)) // Gletser Utara Agung

                                // West Expansion (x: 0..3200, y: 2400..5500)
                                drawRect(Color(0xFF1A4B33), Offset(0f, 2400f * sy), Size(1760f * sx, 3100f * sy)) // Hutan Purba Barat
                                drawRect(Color(0xFF7CB66E), Offset(1760f * sx, 2400f * sy), Size(1440f * sx, 2050f * sy)) // Taman Sakura Barat
                                drawRect(Color(0xFFF48FB1).copy(alpha = 0.28f), Offset(1760f * sx, 2400f * sy), Size(1440f * sx, 2050f * sy))

                                // Central & East Heartlands (y: 2400..7050)
                                drawRect(Color(0xFF7B7E85), Offset(4660f * sx, 2400f * sy), Size(720f * sx, 540f * sy)) // Starter Quarry
                                drawRect(Color(0xFF1E5240), Offset(5380f * sx, 2400f * sy), Size(2740f * sx, 2150f * sy)) // Rimba Goblin
                                drawRect(Color(0xFF475775), Offset(8100f * sx, 2400f * sy), Size(3000f * sx, 2350f * sy)) // Dataran Kristal
                                drawRect(Color(0xFFC4DFEE), Offset(11100f * sx, 2400f * sy), Size(2900f * sx, 2500f * sy)) // Puncak Salju
                                drawRect(Color(0xFF1A4645), Offset(5450f * sx, 4550f * sy), Size(2680f * sx, 2450f * sy)) // Hutan Kabut
                                drawRect(Color(0xFFC6994C), Offset(8100f * sx, 4750f * sy), Size(3000f * sx, 2300f * sy)) // Sabana Emas
                                drawRect(Color(0xFF3A303B), Offset(11100f * sx, 4900f * sy), Size(2900f * sx, 2200f * sy)) // Ngarai Obsidian

                                // Southern Frontiers (y: 5500..9600)
                                drawRect(Color(0xFF6E6254), Offset(0f, 5500f * sy), Size(6650f * sx, 2200f * sy)) // Reruntuhan Golem
                                drawRect(Color(0xFFE0C07C), Offset(0f, 7700f * sy), Size(7100f * sx, 1900f * sy)) // Teluk Senja & Pantai Zamrud
                                drawRect(Color(0xFF2E2D52), Offset(7100f * sx, 7050f * sy), Size(3450f * sx, 2550f * sy)) // Rawa Aether
                                drawRect(Color(0xFF522326), Offset(10550f * sx, 7100f * sy), Size(3450f * sx, 2500f * sy)) // Kawah Naga

                                // Southern Emerald Ocean
                                val oceanPath = Path()
                                var ox = 0f
                                while (ox <= 7260f) {
                                    val oy = WorldLayout.oceanShoreY(ox) * sy
                                    if (ox == 0f) oceanPath.moveTo(0f, oy) else oceanPath.lineTo(ox * sx, oy)
                                    ox += 180f
                                }
                                oceanPath.lineTo(7260f * sx, size.height)
                                oceanPath.lineTo(0f, size.height)
                                oceanPath.close()
                                drawPath(oceanPath, Color(0xFF2294B8))

                                // Sungai Barat (Western River)
                                val westRiverPath = Path()
                                var wry = 0f
                                while (wry <= 6200f) {
                                    val wrx = WorldLayout.westRiverCenterX(wry) * sx
                                    if (wry == 0f) westRiverPath.moveTo(wrx, 0f) else westRiverPath.lineTo(wrx, wry * sy)
                                    wry += 240f
                                }
                                drawPath(westRiverPath, color = Color(0xFF28A4C4), style = Stroke(width = 3.6f / mapZoom + 1.2f, cap = StrokeCap.Round))

                                // Sungai Zamrud (Eastern Emerald River)
                                val riverPath = Path()
                                var ry = 0f
                                while (ry <= 7460f) {
                                    val rx = WorldLayout.riverCenterX(ry) * sx
                                    if (ry == 0f) riverPath.moveTo(rx, 0f) else riverPath.lineTo(rx, ry * sy)
                                    ry += 240f
                                }
                                drawPath(riverPath, color = Color(0xFF28A4C4), style = Stroke(width = 4.0f / mapZoom + 1.3f, cap = StrokeCap.Round))

                                // 7 Lakes & Oasis
                                drawOval(Color(0xFF28A4C4), Offset((WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X) * sx, (WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y) * sy), Size(WorldBounds.LAKE_RADIUS_X * 2f * sx, WorldBounds.LAKE_RADIUS_Y * 2f * sy))
                                drawOval(Color(0xFF39C5D8), Offset((WorldBounds.DEW_LAKE_X - WorldBounds.DEW_LAKE_RX) * sx, (WorldBounds.DEW_LAKE_Y - WorldBounds.DEW_LAKE_RY) * sy), Size(WorldBounds.DEW_LAKE_RX * 2f * sx, WorldBounds.DEW_LAKE_RY * 2f * sy))
                                drawOval(Color(0xFFA4E6FC), Offset((WorldBounds.GLACIER_LAKE_X - WorldBounds.GLACIER_LAKE_RX) * sx, (WorldBounds.GLACIER_LAKE_Y - WorldBounds.GLACIER_LAKE_RY) * sy), Size(WorldBounds.GLACIER_LAKE_RX * 2f * sx, WorldBounds.GLACIER_LAKE_RY * 2f * sy))
                                drawOval(Color(0xFF28A4C4), Offset((WorldBounds.LOTUS_POND_X - WorldBounds.LOTUS_POND_RX) * sx, (WorldBounds.LOTUS_POND_Y - WorldBounds.LOTUS_POND_RY) * sy), Size(WorldBounds.LOTUS_POND_RX * 2f * sx, WorldBounds.LOTUS_POND_RY * 2f * sy))
                                drawOval(Color(0xFF56B8E6), Offset((WorldBounds.AETHER_LAKE_X - WorldBounds.AETHER_LAKE_RX) * sx, (WorldBounds.AETHER_LAKE_Y - WorldBounds.AETHER_LAKE_RY) * sy), Size(WorldBounds.AETHER_LAKE_RX * 2f * sx, WorldBounds.AETHER_LAKE_RY * 2f * sy))
                                drawOval(Color(0xFF9DE3FA), Offset((WorldBounds.FROST_LAKE_X - WorldBounds.FROST_LAKE_RX) * sx, (WorldBounds.FROST_LAKE_Y - WorldBounds.FROST_LAKE_RY) * sy), Size(WorldBounds.FROST_LAKE_RX * 2f * sx, WorldBounds.FROST_LAKE_RY * 2f * sy))
                                drawOval(Color(0xFF28A4C4), Offset((WorldBounds.OASIS_X - WorldBounds.OASIS_RX) * sx, (WorldBounds.OASIS_Y - WorldBounds.OASIS_RY) * sy), Size(WorldBounds.OASIS_RX * 2f * sx, WorldBounds.OASIS_RY * 2f * sy))

                                // Interconnected Grand Highway Network (West, North, East & South)
                                val roadColor = Color(0xFFD6BC8D).copy(alpha = 0.65f)
                                val rw = (3.0f / mapZoom).coerceAtLeast(1.6f)
                                // Far North Alpine Highway & Bukit Kincir Loop
                                drawLine(roadColor, Offset(860f * sx, 1240f * sy), Offset(11420f * sx, 1240f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(4480f * sx, 580f * sy), Offset(4480f * sx, 1240f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(3640f * sx, 1240f * sy), Offset(3640f * sx, 1840f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(4820f * sx, 1240f * sy), Offset(4820f * sx, 1840f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(3640f * sx, 1840f * sy), Offset(4820f * sx, 1840f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(4220f * sx, 1840f * sy), Offset(4220f * sx, 2860f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(11420f * sx, 1240f * sy), Offset(11420f * sx, 3190f * sy), strokeWidth = rw)
                                // West Sakura Boulevard & Frontier Spine
                                drawLine(roadColor, Offset(860f * sx, 1240f * sy), Offset(860f * sx, 5600f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(860f * sx, 3200f * sy), Offset(12000f * sx, 3190f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(2380f * sx, 3200f * sy), Offset(2380f * sx, 5600f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(1420f * sx, 5600f * sy), Offset(1420f * sx, 9020f * sy), strokeWidth = rw)
                                // Southern Blossom & Ruins Avenue -> Pantai Zamrud Pier
                                drawLine(roadColor, Offset(4380f * sx, 2860f * sy), Offset(4380f * sx, 7700f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(4380f * sx, 7700f * sy), Offset(5040f * sx, 7700f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(5040f * sx, 7700f * sy), Offset(5040f * sx, 9020f * sy), strokeWidth = rw)
                                // Central Heartland Crossroad & Eastern Highways
                                drawLine(roadColor, Offset(860f * sx, 5600f * sy), Offset(12560f * sx, 5600f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(6650f * sx, 3195f * sy), Offset(6650f * sx, 7000f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(6650f * sx, 7000f * sy), Offset(8820f * sx, 7000f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(10600f * sx, 3190f * sy), Offset(10600f * sx, 8350f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(12000f * sx, 3190f * sy), Offset(12000f * sx, 8350f * sy), strokeWidth = rw)
                                drawLine(roadColor, Offset(5040f * sx, 8350f * sy), Offset(11820f * sx, 8350f * sy), strokeWidth = rw)

                                // All 3 Distinct Raid Arena circles
                                for (arena in WorldBounds.raidArenas) {
                                    val arenaCenter = Offset(arena.arenaX * sx, arena.arenaY * sy)
                                    drawCircle(
                                        color = Color(arena.primaryHex).copy(alpha = 0.78f),
                                        radius = arena.arenaRadius * sx,
                                        center = arenaCenter,
                                        style = Stroke(width = 2.4f / mapZoom)
                                    )
                                }

                                // Active Waypoint Route
                                state.waypoint?.let { wp ->
                                    drawLine(
                                        color = Color(wp.colorHex),
                                        start = Offset(state.playerX * sx, state.playerY * sy),
                                        end = Offset(wp.worldX * sx, wp.worldY * sy),
                                        strokeWidth = 2.8f / mapZoom,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f / mapZoom, 5f / mapZoom))
                                    )
                                }

                                // Monsters
                                for (m in state.monsters) {
                                    if (!m.isAlive) continue
                                    drawCircle(
                                        color = Color(0xFFFF5252),
                                        radius = 2.6f / mapZoom,
                                        center = Offset(m.x * sx, m.y * sy)
                                    )
                                }

                                // Landmarks (clean non-overlapping labels scaled by zoom)
                                mapLabelPaint.textSize = (16f / mapZoom).coerceIn(8f, 17f)
                                for (lm in CombatCatalog.landmarks) {
                                    val pt = Offset(lm.worldX * sx, lm.worldY * sy)
                                    val isSelected = lm.id == selectedLandmark.id
                                    val pinR = 5.4f / mapZoom
                                    if (isSelected) {
                                        drawCircle(
                                            color = SovereignGold.copy(alpha = 0.35f),
                                            radius = 14f / mapZoom,
                                            center = pt
                                        )
                                        drawCircle(
                                            color = SovereignGold,
                                            radius = 10.5f / mapZoom,
                                            center = pt,
                                            style = Stroke(width = 2.2f / mapZoom)
                                        )
                                    }
                                    drawCircle(color = DeepForestBg, radius = pinR + 1.6f / mapZoom, center = pt)
                                    drawCircle(color = Color(lm.colorHex), radius = pinR, center = pt)

                                    // Show major region labels at 1x, and every starter landmark when zoomed in or selected
                                    val isStarterMinor = lm.id in setOf("house", "forest", "quarry", "lake")
                                    if (!isStarterMinor || mapZoom >= 1.5f || isSelected) {
                                        val shortTitle = lm.name
                                            .replace("Kawasan ", "")
                                            .replace("Lahan ", "")
                                            .replace(" (Raid Bos)", "")
                                            .replace("Abadi", "")
                                            .trim()
                                        drawContext.canvas.nativeCanvas.drawText(
                                            shortTitle,
                                            pt.x,
                                            pt.y - 9f / mapZoom,
                                            mapLabelPaint
                                        )
                                    }
                                }

                                // Active Raid Boss Marker (live Boss position)
                                if (activeRaid != null && activeRaid.status == "ACTIVE" && activeRaid.currentHp > 0L) {
                                    val bossCenter = Offset(state.bossX * sx, state.bossY * sy)
                                    drawCircle(color = CrimsonAlert, radius = 8.5f / mapZoom, center = bossCenter)
                                    drawCircle(color = SovereignGold, radius = 4.4f / mapZoom, center = bossCenter)
                                }

                                // All Online Players & Party Teammates
                                for (mate in partyTeammates) {
                                    val mp = Offset(mate.posX * sx, mate.posY * sy)
                                    drawCircle(color = Color.White, radius = (if (mate.isPartyMember) 6.5f else 5.5f) / mapZoom, center = mp)
                                    drawCircle(
                                        color = if (mate.isPartyMember) LakeTurquoise else Color(0xFF4BE08A),
                                        radius = (if (mate.isPartyMember) 4.6f else 3.8f) / mapZoom,
                                        center = mp
                                    )
                                }

                                // Player Position Marker (Ultra-Clear Pulsing Beacon + Directional Arrow + "KAMU" Label)
                                val pPt = Offset(state.playerX * sx, state.playerY * sy)
                                val pPulse = 0.5f + 0.5f * sin(state.worldTime * 4.5f)
                                val pAngle = atan2(state.facingY, state.facingX)
                                val pScale = 1f / mapZoom
                                drawCircle(
                                    color = SovereignGold.copy(alpha = 0.25f + pPulse * 0.25f),
                                    radius = (15f + pPulse * 6f) * pScale,
                                    center = pPt
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.68f - pPulse * 0.30f),
                                    radius = (15f + pPulse * 6.5f) * pScale,
                                    center = pPt,
                                    style = Stroke(width = 2.0f * pScale)
                                )
                                val pTip = Offset(pPt.x + cos(pAngle) * 12.5f * pScale, pPt.y + sin(pAngle) * 12.5f * pScale)
                                val pLeft = Offset(pPt.x + cos(pAngle + 2.38f) * 9.5f * pScale, pPt.y + sin(pAngle + 2.38f) * 9.5f * pScale)
                                val pNotch = Offset(pPt.x - cos(pAngle) * 3.5f * pScale, pPt.y - sin(pAngle) * 3.5f * pScale)
                                val pRight = Offset(pPt.x + cos(pAngle - 2.38f) * 9.5f * pScale, pPt.y + sin(pAngle - 2.38f) * 9.5f * pScale)
                                val pArrow = Path().apply {
                                    moveTo(pTip.x, pTip.y)
                                    lineTo(pLeft.x, pLeft.y)
                                    lineTo(pNotch.x, pNotch.y)
                                    lineTo(pRight.x, pRight.y)
                                    close()
                                }
                                drawPath(pArrow, Color(0xFF09120D), style = Stroke(width = 4.2f * pScale, join = StrokeJoin.Round))
                                drawPath(pArrow, Color.White)
                                drawCircle(color = SovereignGold, radius = 3.6f * pScale, center = pPt)
                                mapLabelPaint.textSize = (15f / mapZoom).coerceIn(9f, 16f)
                                mapLabelPaint.color = android.graphics.Color.parseColor("#FFFFE082")
                                drawContext.canvas.nativeCanvas.drawText(
                                    "KAMU",
                                    pPt.x,
                                    pPt.y + 22f * pScale,
                                    mapLabelPaint
                                )
                                mapLabelPaint.color = android.graphics.Color.parseColor("#FFF7F2E4")
                            }
                        }

                        // Compact Zoom & Reset Controls (Bottom-Right overlay inside map)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DeepForestBg.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val next = (mapZoom - 0.6f).coerceAtLeast(1f)
                                        mapZoom = next
                                        if (next <= 1f) panOffset = Offset.Zero
                                    },
                                    modifier = Modifier.testTag("map_zoom_out_button")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Perkecil Peta", tint = ParchmentText, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        mapZoom = 1f
                                        panOffset = Offset.Zero
                                    },
                                    modifier = Modifier.testTag("map_zoom_reset_button")
                                ) {
                                    Icon(Icons.Filled.MyLocation, contentDescription = "Reset Tampilan Peta", tint = SovereignGold, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        mapZoom = (mapZoom + 0.6f).coerceAtMost(2.8f)
                                    },
                                    modifier = Modifier.testTag("map_zoom_in_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Perbesar Peta", tint = ParchmentText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapLegendDot(SovereignGold, "Kamu")
                    MapLegendDot(LakeTurquoise, "Party")
                    MapLegendDot(CrimsonAlert, "Monster/Bos")
                    Spacer(modifier = Modifier.weight(1f))
                    if (state.waypoint != null) {
                        OutlinedButton(
                            onClick = onClearWaypoint,
                            border = BorderStroke(1.dp, CrimsonAlert),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus Penanda", color = CrimsonAlert, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Right: Selected Landmark Action Card + Scrollable Directory
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Selected Landmark Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(1.3.dp, Color(selectedLandmark.colorHex).copy(alpha = 0.85f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val distMeters = (WorldLayout.distance(
                            state.playerX, state.playerY,
                            selectedLandmark.worldX, selectedLandmark.worldY
                        ) / 14f).roundToInt()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = selectedLandmark.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${distMeters}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = LakeTurquoise
                            )
                        }
                        Text(
                            text = selectedLandmark.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentText,
                            maxLines = 2
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSetWaypoint(selectedLandmark) },
                                border = BorderStroke(1.dp, SovereignGold),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_set_waypoint_button")
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Penanda", color = SovereignGold, maxLines = 1)
                            }
                            Button(
                                onClick = { onFastTravel(selectedLandmark) },
                                colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_fast_travel_button")
                            ) {
                                Icon(Icons.Filled.FlightTakeoff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Teleport", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }

                // Filter Tabs
                PanelTabRow(
                    tabs = listOf("Semua", "Desa", "Hunt & Raid"),
                    selectedIndex = filterTab,
                    onSelect = { filterTab = it }
                )

                // Landmark Directory
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredLandmarks, key = { it.id }) { lm ->
                        val isSelected = lm.id == selectedLandmark.id
                        val distM = (WorldLayout.distance(state.playerX, state.playerY, lm.worldX, lm.worldY) / 14f).roundToInt()
                        Surface(
                            onClick = { selectedLandmark = lm },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(lm.colorHex).copy(alpha = 0.20f) else ForestCardSurface,
                            border = BorderStroke(1.dp, if (isSelected) Color(lm.colorHex) else ForestBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(Color(lm.colorHex), CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = lm.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ParchmentText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = lm.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSageText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = "${distM}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (lm.category == "RAID") CrimsonAlert else MutedSageText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = ParchmentText)
    }
}
