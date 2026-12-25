package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BossRaidSession
import com.example.data.ChristmasEvent
import com.example.data.CombatCatalog
import com.example.data.GameCatalog
import com.example.data.PartyMemberInfo
import com.example.game.EstateBounds
import com.example.game.GameWorldUiState
import com.example.game.HouseInteriorBounds
import com.example.game.MiningCaveBounds
import com.example.game.ResourceNodeKind
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class MinimapRoadSegment(val x1: Float, val y1: Float, val x2: Float, val y2: Float)

private val overworldRoadSegments: List<MinimapRoadSegment> = listOf(
    // Far North Alpine Highway & Bukit Kincir Loop
    MinimapRoadSegment(860f, 1240f, 11420f, 1240f),
    MinimapRoadSegment(4480f, 580f, 4480f, 1240f),
    MinimapRoadSegment(3640f, 1240f, 3640f, 1840f),
    MinimapRoadSegment(4820f, 1240f, 4820f, 1840f),
    MinimapRoadSegment(3640f, 1840f, 4820f, 1840f),
    MinimapRoadSegment(4220f, 1840f, 4220f, 2860f),
    MinimapRoadSegment(11420f, 1240f, 11420f, 3190f),
    // West Sakura Boulevard & Frontier Spine
    MinimapRoadSegment(860f, 1240f, 860f, 5600f),
    MinimapRoadSegment(860f, 3200f, 12000f, 3190f),
    MinimapRoadSegment(2380f, 3200f, 2380f, 5600f),
    MinimapRoadSegment(1420f, 5600f, 1420f, 9020f),
    // Southern Blossom & Ruins Avenue -> Pantai Zamrud Pier
    MinimapRoadSegment(4380f, 2860f, 4380f, 7700f),
    MinimapRoadSegment(4380f, 7700f, 5040f, 7700f),
    MinimapRoadSegment(5040f, 7700f, 5040f, 9020f),
    // Central Heartland Crossroad & Eastern Highways
    MinimapRoadSegment(860f, 5600f, 12560f, 5600f),
    MinimapRoadSegment(6650f, 3195f, 6650f, 7000f),
    MinimapRoadSegment(6650f, 7000f, 8820f, 7000f),
    MinimapRoadSegment(10600f, 3190f, 10600f, 8350f),
    MinimapRoadSegment(12000f, 3190f, 12000f, 8350f),
    MinimapRoadSegment(5040f, 8350f, 11820f, 8350f)
)

@Composable
fun MinimapHud(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    onOpenWorldMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zoneLabel = when {
        state.inHouseInterior -> "Dalam Rumah"
        state.inMiningCave -> "Gua Tambang"
        state.inEstate -> "Wilayahku"
        else -> state.currentZone
    }
    val isSafeZone = state.inHouseInterior || state.inMiningCave || state.inEstate || !state.inCombatZone
    val waypointDistanceMeters = remember(state.playerX, state.playerY, state.waypoint, state.inEstate, state.inHouseInterior, state.inMiningCave) {
        val wp = state.waypoint
        if (wp != null && !state.inEstate && !state.inHouseInterior && !state.inMiningCave) {
            (hypot(wp.worldX - state.playerX, wp.worldY - state.playerY) / 14f).roundToInt().coerceAtLeast(1)
        } else null
    }
    val christmasActive = remember { ChristmasEvent.isActive() }

    Surface(
        onClick = onOpenWorldMap,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0C1813),
        border = BorderStroke(1.6.dp, SovereignGold.copy(alpha = 0.88f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .width(154.dp)
            .height(104.dp)
            .testTag("hud_minimap_button")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.5.dp)
            ) {
                val clipShape = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(Offset.Zero, size),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    )
                }

                clipPath(clipShape) {
                    when {
                        state.inHouseInterior -> drawHouseInteriorMinimap(state)
                        state.inMiningCave -> drawMiningCaveMinimap(state, partyTeammates)
                        state.inEstate -> drawEstateMinimap(state)
                        else -> drawOverworldRadarMinimap(
                            state = state,
                            activeRaid = activeRaid,
                            partyTeammates = partyTeammates,
                            christmasActive = christmasActive
                        )
                    }

                    // Soft edge vignette for polished RPG cartography look
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color(0xFF07110D).copy(alpha = 0.42f)
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = maxOf(size.width, size.height) * 0.78f
                        ),
                        size = size
                    )
                }

                // Crisp inner frame highlight
                drawRoundRect(
                    color = SovereignGold.copy(alpha = 0.32f),
                    size = size,
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 1.1f)
                )
            }

            // Top-Left: Zone Name Pill with Safe / Combat Indicator
            Surface(
                shape = RoundedCornerShape(bottomEnd = 9.dp, topStart = 12.dp),
                color = Color(0xFF0A1611).copy(alpha = 0.84f),
                border = BorderStroke(0.8.dp, SovereignGold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 3.dp, top = 3.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.5.dp)
                            .background(
                                color = if (isSafeZone) Color(0xFF4BE08A) else Color(0xFFFF5E4D),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = zoneLabel,
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 96.dp)
                    )
                }
            }

            // Top-Right: Crisp Compass North Badge ("U" = Utara)
            Surface(
                shape = CircleShape,
                color = Color(0xFF0A1611).copy(alpha = 0.88f),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.78f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 5.dp, top = 4.dp)
                    .size(17.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "U",
                        fontSize = 8.5.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SovereignGold
                    )
                }
            }

            // Bottom-Left: Active Waypoint Distance Badge (only when waypoint is set)
            if (waypointDistanceMeters != null && state.waypoint != null) {
                Surface(
                    shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 12.dp),
                    color = Color(0xFF0A1611).copy(alpha = 0.86f),
                    border = BorderStroke(0.8.dp, Color(state.waypoint.colorHex).copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 3.dp, bottom = 3.dp)
                ) {
                    Text(
                        text = "${waypointDistanceMeters}m",
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(state.waypoint.colorHex),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                    )
                }
            }

            // Bottom-Right: Tap-to-Expand World Map Badge
            Surface(
                shape = RoundedCornerShape(topStart = 9.dp, bottomEnd = 12.dp),
                color = Color(0xFF0A1611).copy(alpha = 0.88f),
                border = BorderStroke(0.8.dp, SovereignGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 3.dp, bottom = 3.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = "Buka Peta Dunia",
                        tint = SovereignGold,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "PETA",
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        color = SovereignGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawOverworldRadarMinimap(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    christmasActive: Boolean
) {
    // Player-centered local radar scale: shows ~2,900 world units horizontally (1:1 aspect ratio)
    // so roads, buildings, lakes, NPCs, and nearby monsters are immediately clear & readable!
    val viewWorldW = 2900f
    val scale = size.width / viewWorldW
    val cx = size.width / 2f
    val cy = size.height / 2f
    val pxW = state.playerX
    val pyW = state.playerY
    val halfWorldW = (size.width / 2f) / scale + 350f
    val halfWorldH = (size.height / 2f) / scale + 350f

    fun toScreen(wx: Float, wy: Float): Offset =
        Offset(cx + (wx - pxW) * scale, cy + (wy - pyW) * scale)

    fun drawWorldRect(color: Color, x: Float, y: Float, w: Float, h: Float) {
        if (x + w < pxW - halfWorldW || x > pxW + halfWorldW || y + h < pyW - halfWorldH || y > pyW + halfWorldH) return
        val tl = toScreen(x, y)
        drawRect(color = color, topLeft = tl, size = Size(w * scale, h * scale))
    }

    fun drawWorldWaterOval(cxW: Float, cyW: Float, rxW: Float, ryW: Float, waterColor: Color) {
        if (cxW + rxW < pxW - halfWorldW || cxW - rxW > pxW + halfWorldW || cyW + ryW < pyW - halfWorldH || cyW - ryW > pyW + halfWorldH) return
        val tlShore = toScreen(cxW - rxW - 38f, cyW - ryW - 38f)
        drawOval(
            color = Color(0xFFD7C28D).copy(alpha = 0.55f),
            topLeft = tlShore,
            size = Size((rxW + 38f) * 2f * scale, (ryW + 38f) * 2f * scale)
        )
        val tl = toScreen(cxW - rxW, cyW - ryW)
        drawOval(
            color = waterColor,
            topLeft = tl,
            size = Size(rxW * 2f * scale, ryW * 2f * scale)
        )
        val tlInner = toScreen(cxW - rxW * 0.62f, cyW - ryW * 0.58f)
        drawOval(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = tlInner,
            size = Size(rxW * 1.15f * scale, ryW * 0.95f * scale)
        )
    }

    // 0. Deep Abyssal Backdrop (outside continent borders)
    drawRect(color = Color(0xFF0A1B24), size = size)

    // 1. Base Continent Meadow
    drawWorldRect(Color(0xFF4F9357), 0f, 0f, WorldBounds.WIDTH, WorldBounds.HEIGHT)

    // 2. All 18 Biomes (harmonious cartographic palette)
    // North Belt (y: 0..2400)
    drawWorldRect(Color(0xFF215A3E), 0f, 0f, 3200f, 2400f)          // Hutan Pinus Utara
    drawWorldRect(Color(0xFF66B25E), 3200f, 1050f, 2400f, 1350f)    // Bukit Kincir Utara
    drawWorldRect(Color(0xFF9C865E), 3200f, 0f, 2400f, 1050f)       // Tambang Emas Purba
    drawWorldRect(Color(0xFF2E6363), 5600f, 0f, 2600f, 2400f)       // Hutan Salju Utara
    drawWorldRect(Color(0xFFCDE7F5), 8200f, 0f, 5800f, 2400f)       // Gletser Utara

    // West Belt (x: 0..3200, y: 2400..5500)
    drawWorldRect(Color(0xFF1D5238), 0f, 2400f, 1760f, 3100f)       // Hutan Purba Barat
    drawWorldRect(Color(0xFF81BE73), 1760f, 2400f, 1440f, 2050f)    // Taman Sakura Barat
    drawWorldRect(Color(0xFFF48FB1).copy(alpha = 0.30f), 1760f, 2400f, 1440f, 2050f)

    // Central-East Heartlands (y: 2400..7050)
    drawWorldRect(Color(0xFF868B94), 4660f, 2400f, 720f, 540f)      // Starter Quarry
    drawWorldRect(Color(0xFF225B44), 5380f, 2400f, 2740f, 2150f)    // Rimba Goblin
    drawWorldRect(Color(0xFF4F6284), 8100f, 2400f, 3000f, 2350f)    // Dataran Kristal
    drawWorldRect(Color(0xFFC8E2F0), 11100f, 2400f, 2900f, 2500f)   // Puncak Salju
    drawWorldRect(Color(0xFF1F4F4E), 5450f, 4550f, 2680f, 2450f)    // Hutan Kabut
    drawWorldRect(Color(0xFFCFA252), 8100f, 4750f, 3000f, 2300f)    // Sabana Emas
    drawWorldRect(Color(0xFF433645), 11100f, 4900f, 2900f, 2200f)   // Ngarai Obsidian

    // Southern Frontiers (y: 5500..9600)
    drawWorldRect(Color(0xFF786B5B), 0f, 5500f, 6650f, 2200f)       // Reruntuhan Golem
    drawWorldRect(Color(0xFFE3C482), 0f, 7700f, 7100f, 1900f)       // Teluk Senja & Pantai Zamrud
    drawWorldRect(Color(0xFF34335E), 7100f, 7050f, 3450f, 2550f)    // Rawa Aether
    drawWorldRect(Color(0xFF5E282B), 10550f, 7100f, 3450f, 2500f)   // Kawah Naga

    // Subtle Cartographic Grid (every 600 world units for clear movement feedback)
    val gridStep = 600f
    val startGx = ((pxW - halfWorldW) / gridStep).toInt() * gridStep
    val endGx = pxW + halfWorldW
    var gx = startGx.coerceAtLeast(0f)
    while (gx <= endGx.coerceAtMost(WorldBounds.WIDTH)) {
        val sx = cx + (gx - pxW) * scale
        drawLine(
            color = Color.White.copy(alpha = 0.06f),
            start = Offset(sx, 0f),
            end = Offset(sx, size.height),
            strokeWidth = 1f
        )
        gx += gridStep
    }
    val startGy = ((pyW - halfWorldH) / gridStep).toInt() * gridStep
    val endGy = pyW + halfWorldH
    var gy = startGy.coerceAtLeast(0f)
    while (gy <= endGy.coerceAtMost(WorldBounds.HEIGHT)) {
        val sy = cy + (gy - pyW) * scale
        drawLine(
            color = Color.White.copy(alpha = 0.06f),
            start = Offset(0f, sy),
            end = Offset(size.width, sy),
            strokeWidth = 1f
        )
        gy += gridStep
    }

    // 3. Southern Emerald Ocean with natural curvy shoreline
    if (pyW + halfWorldH > 8800f && pxW - halfWorldW < 7400f) {
        val oceanPath = Path()
        var ox = 0f
        while (ox <= 7260f) {
            val pt = toScreen(ox, WorldLayout.oceanShoreY(ox))
            if (ox == 0f) oceanPath.moveTo(pt.x, pt.y) else oceanPath.lineTo(pt.x, pt.y)
            ox += 180f
        }
        val br = toScreen(7260f, WorldBounds.HEIGHT)
        val bl = toScreen(0f, WorldBounds.HEIGHT)
        oceanPath.lineTo(br.x, br.y)
        oceanPath.lineTo(bl.x, bl.y)
        oceanPath.close()
        drawPath(oceanPath, Color(0xFF1E8CB2))
        drawPath(oceanPath, Color(0xFF8BE4F8).copy(alpha = 0.45f), style = Stroke(width = 2.2f))
    }

    // 4. Rivers with layered shoreline + turquoise core + sheen
    if (pxW - halfWorldW < 2200f && pxW + halfWorldW > 1300f) {
        val westRiverPath = Path()
        var wry = 0f
        while (wry <= 6200f) {
            val pt = toScreen(WorldLayout.westRiverCenterX(wry), wry)
            if (wry == 0f) westRiverPath.moveTo(pt.x, pt.y) else westRiverPath.lineTo(pt.x, pt.y)
            wry += 200f
        }
        drawPath(westRiverPath, Color(0xFF175566), style = Stroke(width = 11f, cap = StrokeCap.Round))
        drawPath(westRiverPath, Color(0xFF2EB2D2), style = Stroke(width = 7.5f, cap = StrokeCap.Round))
        drawPath(westRiverPath, Color(0xFF8BE8FA).copy(alpha = 0.45f), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
    }

    if (pxW - halfWorldW < 8600f && pxW + halfWorldW > 7600f) {
        val eastRiverPath = Path()
        var ry = 0f
        while (ry <= 7460f) {
            val pt = toScreen(WorldLayout.riverCenterX(ry), ry)
            if (ry == 0f) eastRiverPath.moveTo(pt.x, pt.y) else eastRiverPath.lineTo(pt.x, pt.y)
            ry += 200f
        }
        drawPath(eastRiverPath, Color(0xFF175566), style = Stroke(width = 12f, cap = StrokeCap.Round))
        drawPath(eastRiverPath, Color(0xFF2EB2D2), style = Stroke(width = 8.2f, cap = StrokeCap.Round))
        drawPath(eastRiverPath, Color(0xFF8BE8FA).copy(alpha = 0.45f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
    }

    // 5. All 7 Lakes & Oasis
    drawWorldWaterOval(WorldBounds.LAKE_CENTER_X, WorldBounds.LAKE_CENTER_Y, WorldBounds.LAKE_RADIUS_X, WorldBounds.LAKE_RADIUS_Y, Color(0xFF29A8C8))
    drawWorldWaterOval(WorldBounds.DEW_LAKE_X, WorldBounds.DEW_LAKE_Y, WorldBounds.DEW_LAKE_RX, WorldBounds.DEW_LAKE_RY, Color(0xFF39C5D8))
    drawWorldWaterOval(WorldBounds.GLACIER_LAKE_X, WorldBounds.GLACIER_LAKE_Y, WorldBounds.GLACIER_LAKE_RX, WorldBounds.GLACIER_LAKE_RY, Color(0xFFA4E6FC))
    drawWorldWaterOval(WorldBounds.LOTUS_POND_X, WorldBounds.LOTUS_POND_Y, WorldBounds.LOTUS_POND_RX, WorldBounds.LOTUS_POND_RY, Color(0xFF29A8C8))
    drawWorldWaterOval(WorldBounds.AETHER_LAKE_X, WorldBounds.AETHER_LAKE_Y, WorldBounds.AETHER_LAKE_RX, WorldBounds.AETHER_LAKE_RY, Color(0xFF56B8E6))
    drawWorldWaterOval(WorldBounds.FROST_LAKE_X, WorldBounds.FROST_LAKE_Y, WorldBounds.FROST_LAKE_RX, WorldBounds.FROST_LAKE_RY, Color(0xFF9DE3FA))
    drawWorldWaterOval(WorldBounds.OASIS_X, WorldBounds.OASIS_Y, WorldBounds.OASIS_RX, WorldBounds.OASIS_RY, Color(0xFF29A8C8))

    // 6. Grand Road Network (Dark earth outline + warm cobblestone inner road)
    for (seg in overworldRoadSegments) {
        val s1 = toScreen(seg.x1, seg.y1)
        val s2 = toScreen(seg.x2, seg.y2)
        drawLine(Color(0xFF3D3020).copy(alpha = 0.65f), s1, s2, strokeWidth = 7.4f, cap = StrokeCap.Round)
        drawLine(Color(0xFFE2CA96).copy(alpha = 0.90f), s1, s2, strokeWidth = 4.6f, cap = StrokeCap.Round)
    }

    // 7. Alun-Alun Desa Plaza Courtyard & Village Structures (instant landmark recognition!)
    if (abs(pxW - 4300f) < halfWorldW + 900f && abs(pyW - 3300f) < halfWorldH + 900f) {
        // Paved Village Plaza
        val plazaTl = toScreen(3860f, 2940f)
        val plazaSize = Size(880f * scale, 720f * scale)
        drawRoundRect(
            color = Color(0xFFD9C498).copy(alpha = 0.85f),
            topLeft = plazaTl,
            size = plazaSize,
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF7D6744).copy(alpha = 0.65f),
            topLeft = plazaTl,
            size = plazaSize,
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 1.6f)
        )

        // Pasture Fence Area
        val pastTl = toScreen(WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_TOP)
        drawRoundRect(
            color = Color(0xFF7AD262).copy(alpha = 0.55f),
            topLeft = pastTl,
            size = Size((WorldBounds.PASTURE_RIGHT - WorldBounds.PASTURE_LEFT) * scale, (WorldBounds.PASTURE_BOTTOM - WorldBounds.PASTURE_TOP) * scale),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF8C5B32),
            topLeft = pastTl,
            size = Size((WorldBounds.PASTURE_RIGHT - WorldBounds.PASTURE_LEFT) * scale, (WorldBounds.PASTURE_BOTTOM - WorldBounds.PASTURE_TOP) * scale),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.4f)
        )

        // Wooden Fishing Pier jutting into Lake
        val pierStart = toScreen(WorldBounds.PIER_X - 110f, WorldBounds.PIER_Y)
        val pierEnd = toScreen(WorldBounds.PIER_X + 35f, WorldBounds.PIER_Y)
        drawLine(Color(0xFF6B4226), pierStart, pierEnd, strokeWidth = 5.5f, cap = StrokeCap.Butt)
        drawLine(Color(0xFFC88B4E), pierStart, pierEnd, strokeWidth = 3.2f, cap = StrokeCap.Butt)

        // Village Kiosks & Workshops
        val stalls = listOf(
            WorldBounds.QUEST_BOARD_X to WorldBounds.QUEST_BOARD_Y,
            WorldBounds.WEAPON_STALL_X to WorldBounds.WEAPON_STALL_Y,
            WorldBounds.SEED_STALL_X to WorldBounds.SEED_STALL_Y,
            WorldBounds.TRADE_BOARD_X to WorldBounds.TRADE_BOARD_Y,
            WorldBounds.MAGIC_STALL_X to WorldBounds.MAGIC_STALL_Y,
            WorldBounds.WOOD_WORKSHOP_X to WorldBounds.WOOD_WORKSHOP_Y,
            WorldBounds.STONE_WORKSHOP_X to WorldBounds.STONE_WORKSHOP_Y,
            WorldBounds.RANK_MONUMENT_X to WorldBounds.RANK_MONUMENT_Y
        )
        for ((sxW, syW) in stalls) {
            val pt = toScreen(sxW, syW)
            drawRoundRect(
                color = Color(0xFF302014),
                topLeft = Offset(pt.x - 4.5f, pt.y - 4.5f),
                size = Size(9f, 9f),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
            drawRoundRect(
                color = Color(0xFFD98A3C),
                topLeft = Offset(pt.x - 3.2f, pt.y - 3.2f),
                size = Size(6.4f, 6.4f),
                cornerRadius = CornerRadius(1.8f, 1.8f)
            )
        }

        // Gerbang Wilayahku / Player Home (distinct golden roof icon)
        val housePt = toScreen(WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y)
        drawHouseIcon(housePt, scaleFactor = 1.0f)
    }

    // 8. Continent World Boundary Frame
    val worldTl = toScreen(0f, 0f)
    drawRect(
        color = SovereignGold.copy(alpha = 0.55f),
        topLeft = worldTl,
        size = Size(WorldBounds.WIDTH * scale, WorldBounds.HEIGHT * scale),
        style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    )

    // 9. Raid Arenas (if visible)
    for (arena in WorldBounds.raidArenas) {
        if (abs(arena.arenaX - pxW) > halfWorldW + arena.arenaRadius || abs(arena.arenaY - pyW) > halfWorldH + arena.arenaRadius) continue
        val ac = toScreen(arena.arenaX, arena.arenaY)
        val r = arena.arenaRadius * scale
        drawCircle(Color(arena.primaryHex).copy(alpha = 0.16f), radius = r, center = ac)
        drawCircle(Color(arena.primaryHex).copy(alpha = 0.85f), radius = r, center = ac, style = Stroke(width = 2.2f))
    }

    // 10. Nearby Landmark Diamonds
    for (lm in CombatCatalog.landmarks) {
        if (lm.id == "house") continue
        if (abs(lm.worldX - pxW) > halfWorldW || abs(lm.worldY - pyW) > halfWorldH) continue
        val pt = toScreen(lm.worldX, lm.worldY)
        val diamond = Path().apply {
            moveTo(pt.x, pt.y - 5.2f)
            lineTo(pt.x + 5.2f, pt.y)
            lineTo(pt.x, pt.y + 5.2f)
            lineTo(pt.x - 5.2f, pt.y)
            close()
        }
        drawPath(diamond, Color(0xFF0A1410))
        val inner = Path().apply {
            moveTo(pt.x, pt.y - 3.6f)
            lineTo(pt.x + 3.6f, pt.y)
            lineTo(pt.x, pt.y + 3.6f)
            lineTo(pt.x - 3.6f, pt.y)
            close()
        }
        drawPath(inner, Color(lm.colorHex))
    }

    // 11. Village NPCs (warm amber-gold dots with dark border)
    for (npc in GameCatalog.npcs) {
        if (abs(npc.worldX - pxW) > halfWorldW || abs(npc.worldY - pyW) > halfWorldH) continue
        val pt = toScreen(npc.worldX, npc.worldY)
        drawCircle(Color(0xFF141008), radius = 4.6f, center = pt)
        drawCircle(Color(0xFFFFD166), radius = 3.2f, center = pt)
    }
    if (christmasActive && abs(ChristmasEvent.SANTA_X - pxW) <= halfWorldW && abs(ChristmasEvent.SANTA_Y - pyW) <= halfWorldH) {
        val sPt = toScreen(ChristmasEvent.SANTA_X, ChristmasEvent.SANTA_Y)
        drawCircle(Color.White, radius = 5.2f, center = sPt)
        drawCircle(Color(0xFFE53935), radius = 3.5f, center = sPt)
    }

    // 12. Alive Monsters (culled to local radar viewport, crisp crimson with dark outline)
    for (m in state.monsters) {
        if (!m.isAlive) continue
        if (abs(m.x - pxW) > halfWorldW || abs(m.y - pyW) > halfWorldH) continue
        val pt = toScreen(m.x, m.y)
        drawCircle(Color(0xFF2A0808), radius = 4.0f, center = pt)
        drawCircle(Color(0xFFFF4D4D), radius = 2.7f, center = pt)
    }

    // 13. Online Players & Party Teammates
    for (mate in partyTeammates) {
        val pt = toScreen(mate.posX, mate.posY)
        val inside = pt.x in 6f..(size.width - 6f) && pt.y in 6f..(size.height - 6f)
        if (inside) {
            if (mate.isPartyMember) {
                drawCircle(LakeTurquoise.copy(alpha = 0.30f), radius = 8f, center = pt)
                drawCircle(Color.White, radius = 5.0f, center = pt)
                drawCircle(LakeTurquoise, radius = 3.4f, center = pt)
            } else {
                drawCircle(Color(0xFF0A1D12), radius = 4.8f, center = pt)
                drawCircle(Color.White, radius = 3.9f, center = pt)
                drawCircle(Color(0xFF4BE08A), radius = 2.7f, center = pt)
            }
        } else if (mate.isPartyMember) {
            // Edge directional indicator for off-screen Party Teammate
            drawEdgePointer(
                targetScreen = pt,
                color = LakeTurquoise,
                pulse = 0.6f,
                arrowSize = 5.5f
            )
        }
    }

    // 14. Active Waypoint (guide line + in-view pulsing pin OR off-screen edge arrow)
    state.waypoint?.let { wp ->
        val wPos = toScreen(wp.worldX, wp.worldY)
        val wpColor = Color(wp.colorHex)
        val pulse = 0.5f + 0.5f * sin(state.worldTime * 5.2f)
        drawLine(
            color = wpColor.copy(alpha = 0.85f),
            start = Offset(cx, cy),
            end = wPos,
            strokeWidth = 2.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
        )
        val inside = wPos.x in 8f..(size.width - 8f) && wPos.y in 8f..(size.height - 8f)
        if (inside) {
            drawCircle(wpColor.copy(alpha = 0.28f + pulse * 0.22f), radius = 8f + pulse * 3f, center = wPos)
            drawCircle(Color(0xFF0B1410), radius = 5.4f, center = wPos)
            drawCircle(wpColor, radius = 4.0f, center = wPos)
            drawCircle(Color.White, radius = 1.8f, center = wPos)
        } else {
            drawEdgePointer(targetScreen = wPos, color = wpColor, pulse = pulse, arrowSize = 7.5f)
        }
    }

    // 15. Active Raid Boss (pulsing beacon OR off-screen crimson/gold edge arrow)
    if (activeRaid != null && activeRaid.status == "ACTIVE" && activeRaid.currentHp > 0L) {
        val bPos = toScreen(state.bossX, state.bossY)
        val pulse = 0.5f + 0.5f * sin(state.worldTime * 6.5f)
        val inside = bPos.x in 8f..(size.width - 8f) && bPos.y in 8f..(size.height - 8f)
        if (inside) {
            drawCircle(Color(0xFFFF3B30).copy(alpha = 0.30f + pulse * 0.35f), radius = 9f + pulse * 4f, center = bPos)
            drawCircle(Color(0xFF2B0707), radius = 6.2f, center = bPos)
            drawCircle(CrimsonAlert, radius = 4.8f, center = bPos)
            drawCircle(SovereignGold, radius = 2.5f, center = bPos)
        } else {
            drawEdgePointer(targetScreen = bPos, color = Color(0xFFFF5252), pulse = pulse, arrowSize = 8f)
        }
    }

    // 16. Subtle Radar Range Ring around Player
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = size.minDimension * 0.32f,
        center = Offset(cx, cy),
        style = Stroke(width = 1f)
    )

    // 17. ULTRA-CLEAR PLAYER MARKER (Always Dead-Center with Facing Cone + Pulsing Halo + High-Contrast Arrow)
    drawPlayerBeacon(
        center = Offset(cx, cy),
        facingX = state.facingX,
        facingY = state.facingY,
        worldTime = state.worldTime,
        scale = 1.0f
    )
}

private fun DrawScope.drawEstateMinimap(state: GameWorldUiState) {
    val houseLv = state.save.houseLevel.toInt()
    val estW = EstateBounds.widthForHouseLevel(houseLv)
    val estH = EstateBounds.heightForHouseLevel(houseLv)
    val gateY = EstateBounds.exitGateY(houseLv)
    val sx = size.width / estW
    val sy = size.height / estH

    // Lush lawn base
    drawRect(color = Color(0xFF498B52), size = size)
    // Perimeter border trees/fence
    drawRect(
        color = Color(0xFF1F5432),
        size = size,
        style = Stroke(width = 6f)
    )
    // Paved walkway from South Exit Gate to House
    drawLine(
        color = Color(0xFF6B593E),
        start = Offset(EstateBounds.EXIT_GATE_X * sx, gateY * sy),
        end = Offset(EstateBounds.HOUSE_X * sx, EstateBounds.HOUSE_Y * sy + 8f),
        strokeWidth = 7f
    )
    drawLine(
        color = Color(0xFFE0C896),
        start = Offset(EstateBounds.EXIT_GATE_X * sx, gateY * sy),
        end = Offset(EstateBounds.HOUSE_X * sx, EstateBounds.HOUSE_Y * sy + 8f),
        strokeWidth = 4.2f
    )

    // Placed Pasture Pens
    for (pen in state.save.pasturePens) {
        val hw = EstateBounds.penHalfW(pen.penType)
        val hh = EstateBounds.penHalfH(pen.penType)
        val tl = Offset((pen.x - hw) * sx, (pen.y - hh) * sy)
        val sz = Size(hw * 2f * sx, hh * 2f * sy)
        drawRoundRect(Color(0xFF83D665), topLeft = tl, size = sz, cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFF6B4226), topLeft = tl, size = sz, cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 1.4f))
    }

    // Placed Farm Plots
    for (plot in state.save.farmPlots) {
        val pt = Offset(plot.x * sx, plot.y * sy)
        drawRoundRect(
            color = Color(0xFF9C6D3B),
            topLeft = Offset(pt.x - 3f, pt.y - 3f),
            size = Size(6f, 6f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
    }

    // Estate House (golden roof icon)
    drawHouseIcon(Offset(EstateBounds.HOUSE_X * sx, EstateBounds.HOUSE_Y * sy), scaleFactor = 1.0f)

    // Estate Steward NPC
    val npcPt = Offset(EstateBounds.NPC_X * sx, EstateBounds.NPC_Y * sy)
    drawCircle(Color(0xFF141008), radius = 4.8f, center = npcPt)
    drawCircle(Color(0xFFFFB74D), radius = 3.3f, center = npcPt)

    // South Exit Gate (bright turquoise bar)
    drawRoundRect(
        color = Color(0xFF0A242B),
        topLeft = Offset(EstateBounds.EXIT_GATE_X * sx - 13f, gateY * sy - 4f),
        size = Size(26f, 8f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = LakeTurquoise,
        topLeft = Offset(EstateBounds.EXIT_GATE_X * sx - 11f, gateY * sy - 2.5f),
        size = Size(22f, 5f),
        cornerRadius = CornerRadius(2f, 2f)
    )

    // Ultra-Clear Player Marker
    drawPlayerBeacon(
        center = Offset(state.playerX * sx, state.playerY * sy),
        facingX = state.facingX,
        facingY = state.facingY,
        worldTime = state.worldTime,
        scale = 0.92f
    )
}

private fun DrawScope.drawHouseInteriorMinimap(state: GameWorldUiState) {
    val sx = size.width / HouseInteriorBounds.WIDTH
    val sy = size.height / HouseInteriorBounds.HEIGHT

    // Dark timber walls + warm oak floor
    drawRect(color = Color(0xFF3E291A), size = size)
    drawRoundRect(
        color = Color(0xFF9C7248),
        topLeft = Offset(HouseInteriorBounds.FLOOR_LEFT * sx, HouseInteriorBounds.FLOOR_TOP * sy),
        size = Size(
            (HouseInteriorBounds.FLOOR_RIGHT - HouseInteriorBounds.FLOOR_LEFT) * sx,
            (HouseInteriorBounds.FLOOR_BOTTOM - HouseInteriorBounds.FLOOR_TOP) * sy
        ),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Placed Furniture
    for (furn in state.houseFurniture) {
        val pt = Offset(furn.x * sx, furn.y * sy)
        drawRoundRect(
            color = Color(0xFF5A3921),
            topLeft = Offset(pt.x - 4.5f, pt.y - 3.5f),
            size = Size(9f, 7f),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }

    // Exit Doorway (bright turquoise)
    val doorX = HouseInteriorBounds.EXIT_DOOR_X * sx
    val doorY = HouseInteriorBounds.EXIT_DOOR_Y * sy
    drawRoundRect(
        color = LakeTurquoise,
        topLeft = Offset(doorX - 10f, doorY - 3.5f),
        size = Size(20f, 6f),
        cornerRadius = CornerRadius(2f, 2f)
    )

    // House NPC Luna
    val lunaPt = Offset(state.houseNpc.x * sx, state.houseNpc.y * sy)
    drawCircle(Color(0xFF141008), radius = 4.6f, center = lunaPt)
    drawCircle(Color(0xFFFFB74D), radius = 3.2f, center = lunaPt)

    // Ultra-Clear Player Marker
    drawPlayerBeacon(
        center = Offset(state.playerX * sx, state.playerY * sy),
        facingX = state.facingX,
        facingY = state.facingY,
        worldTime = state.worldTime,
        scale = 0.92f
    )
}

private fun DrawScope.drawMiningCaveMinimap(
    state: GameWorldUiState,
    partyTeammates: List<PartyMemberInfo>
) {
    val sx = size.width / MiningCaveBounds.WIDTH
    val sy = size.height / MiningCaveBounds.HEIGHT

    // Dark rocky cavern wall + subterranean slate floor
    drawRect(color = Color(0xFF171820), size = size)
    drawRoundRect(
        color = Color(0xFF34313C),
        topLeft = Offset(MiningCaveBounds.FLOOR_LEFT * sx, MiningCaveBounds.FLOOR_TOP * sy),
        size = Size(
            (MiningCaveBounds.FLOOR_RIGHT - MiningCaveBounds.FLOOR_LEFT) * sx,
            (MiningCaveBounds.FLOOR_BOTTOM - MiningCaveBounds.FLOOR_TOP) * sy
        ),
        cornerRadius = CornerRadius(10f, 10f)
    )

    // Main dirt mining shafts
    val trailColor = Color(0xFF6B5B4D).copy(alpha = 0.80f)
    drawLine(trailColor, Offset(1200f * sx, 1545f * sy), Offset(1200f * sx, 380f * sy), strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawLine(trailColor, Offset(1200f * sx, 1220f * sy), Offset(420f * sx, 1020f * sy), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(trailColor, Offset(1200f * sx, 1220f * sy), Offset(1980f * sx, 1020f * sy), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(trailColor, Offset(1200f * sx, 760f * sy), Offset(450f * sx, 520f * sy), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(trailColor, Offset(1200f * sx, 760f * sy), Offset(1950f * sx, 520f * sy), strokeWidth = 3.5f, cap = StrokeCap.Round)

    // Alive Mining Resource Veins (color-coded: Stone gray, Iron orange-bronze, Gold yellow, Crystal cyan!)
    for (node in state.caveNodes) {
        if (node.isDepleted) continue
        val col = when (node.kind) {
            ResourceNodeKind.CRYSTAL_VEIN -> Color(0xFF64E3FF)
            ResourceNodeKind.GOLD_VEIN -> SovereignGold
            ResourceNodeKind.IRON_VEIN -> Color(0xFFD98A54)
            else -> Color(0xFF9EA6B2)
        }
        val pt = Offset(node.x * sx, node.y * sy)
        drawCircle(Color(0xFF101218), radius = 3.6f, center = pt)
        drawCircle(col, radius = 2.5f, center = pt)
    }

    // South Cave Exit Arch (bright gold-turquoise bar)
    drawRoundRect(
        color = SovereignGold,
        topLeft = Offset(MiningCaveBounds.EXIT_X * sx - 12f, MiningCaveBounds.EXIT_Y * sy - 3f),
        size = Size(24f, 5.5f),
        cornerRadius = CornerRadius(2.5f, 2.5f)
    )

    // Other Online Players mining inside the cave!
    for (mate in partyTeammates) {
        val pt = Offset(mate.posX * sx, mate.posY * sy)
        drawCircle(Color.White, radius = 4.2f, center = pt)
        drawCircle(if (mate.isPartyMember) LakeTurquoise else Color(0xFF4BE08A), radius = 2.9f, center = pt)
    }

    // Ultra-Clear Player Marker
    drawPlayerBeacon(
        center = Offset(state.playerX * sx, state.playerY * sy),
        facingX = state.facingX,
        facingY = state.facingY,
        worldTime = state.worldTime,
        scale = 0.92f
    )
}

private fun DrawScope.drawHouseIcon(center: Offset, scaleFactor: Float) {
    val s = 6.5f * scaleFactor
    // Dark shadow/outline house silhouette
    val roof = Path().apply {
        moveTo(center.x, center.y - s * 1.15f)
        lineTo(center.x + s * 1.15f, center.y - s * 0.1f)
        lineTo(center.x + s * 0.85f, center.y - s * 0.1f)
        lineTo(center.x + s * 0.85f, center.y + s * 0.9f)
        lineTo(center.x - s * 0.85f, center.y + s * 0.9f)
        lineTo(center.x - s * 0.85f, center.y - s * 0.1f)
        lineTo(center.x - s * 1.15f, center.y - s * 0.1f)
        close()
    }
    drawPath(roof, Color(0xFF161008), style = Stroke(width = 3.2f, join = StrokeJoin.Round))
    drawPath(roof, SovereignGold)
}

private fun DrawScope.drawEdgePointer(
    targetScreen: Offset,
    color: Color,
    pulse: Float,
    arrowSize: Float
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val dx = targetScreen.x - cx
    val dy = targetScreen.y - cy
    val angle = atan2(dy, dx)
    val cosA = cos(angle)
    val sinA = sin(angle)

    val marginX = size.width / 2f - 10f
    val marginY = size.height / 2f - 10f
    val tx = if (abs(cosA) > 0.001f) marginX / abs(cosA) else Float.MAX_VALUE
    val ty = if (abs(sinA) > 0.001f) marginY / abs(sinA) else Float.MAX_VALUE
    val t = minOf(tx, ty)

    val edgeCenter = Offset(cx + cosA * t, cy + sinA * t)
    val tip = Offset(edgeCenter.x + cosA * arrowSize, edgeCenter.y + sinA * arrowSize)
    val left = Offset(edgeCenter.x + cos(angle + 2.45f) * arrowSize * 0.85f, edgeCenter.y + sin(angle + 2.45f) * arrowSize * 0.85f)
    val right = Offset(edgeCenter.x + cos(angle - 2.45f) * arrowSize * 0.85f, edgeCenter.y + sin(angle - 2.45f) * arrowSize * 0.85f)

    val arrow = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(left.x, left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawCircle(
        color = color.copy(alpha = 0.25f + pulse * 0.25f),
        radius = arrowSize * 1.2f,
        center = edgeCenter
    )
    drawPath(arrow, Color(0xFF0A1410), style = Stroke(width = 3f, join = StrokeJoin.Round))
    drawPath(arrow, color)
}

private fun DrawScope.drawPlayerBeacon(
    center: Offset,
    facingX: Float,
    facingY: Float,
    worldTime: Float,
    scale: Float
) {
    val angle = atan2(facingY, facingX)
    val pulse = 0.5f + 0.5f * sin(worldTime * 4.4f)

    // 1. Directional Vision Cone (makes facing direction unmistakable!)
    val coneLength = 30f * scale
    val halfSpread = 0.44f // ~25 degrees each side
    val conePath = Path().apply {
        moveTo(center.x, center.y)
        lineTo(center.x + cos(angle - halfSpread) * coneLength, center.y + sin(angle - halfSpread) * coneLength)
        lineTo(center.x + cos(angle) * (coneLength * 1.08f), center.y + sin(angle) * (coneLength * 1.08f))
        lineTo(center.x + cos(angle + halfSpread) * coneLength, center.y + sin(angle + halfSpread) * coneLength)
        close()
    }
    drawPath(
        path = conePath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF4C2).copy(alpha = 0.48f),
                SovereignGold.copy(alpha = 0.16f),
                Color.Transparent
            ),
            center = center,
            radius = coneLength * 1.1f
        )
    )

    // 2. Animated Pulsing Radar Halo
    drawCircle(
        color = SovereignGold.copy(alpha = 0.22f + pulse * 0.22f),
        radius = (11.5f + pulse * 4.5f) * scale,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.55f - pulse * 0.30f),
        radius = (11.5f + pulse * 5.0f) * scale,
        center = center,
        style = Stroke(width = 1.4f)
    )

    // 3. Bold High-Contrast Directional Arrow (thick dark outline + crisp white body + vivid gold core)
    val tipR = 11.2f * scale
    val wingR = 8.4f * scale
    val notchR = 3.2f * scale
    val tip = Offset(center.x + cos(angle) * tipR, center.y + sin(angle) * tipR)
    val left = Offset(center.x + cos(angle + 2.38f) * wingR, center.y + sin(angle + 2.38f) * wingR)
    val notch = Offset(center.x - cos(angle) * notchR, center.y - sin(angle) * notchR)
    val right = Offset(center.x + cos(angle - 2.38f) * wingR, center.y + sin(angle - 2.38f) * wingR)

    val arrow = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(left.x, left.y)
        lineTo(notch.x, notch.y)
        lineTo(right.x, right.y)
        close()
    }
    // Thick dark contrast outline so arrow pops on snow, sand, grass, and water alike
    drawPath(arrow, color = Color(0xFF09120D), style = Stroke(width = 4.2f * scale, join = StrokeJoin.Round))
    drawPath(arrow, color = Color.White)

    // Inner bright gold chevron core
    val innerTip = Offset(center.x + cos(angle) * (tipR * 0.62f), center.y + sin(angle) * (tipR * 0.62f))
    val innerLeft = Offset(center.x + cos(angle + 2.38f) * (wingR * 0.48f), center.y + sin(angle + 2.38f) * (wingR * 0.48f))
    val innerRight = Offset(center.x + cos(angle - 2.38f) * (wingR * 0.48f), center.y + sin(angle - 2.38f) * (wingR * 0.48f))
    val innerArrow = Path().apply {
        moveTo(innerTip.x, innerTip.y)
        lineTo(innerLeft.x, innerLeft.y)
        lineTo(center.x, center.y)
        lineTo(innerRight.x, innerRight.y)
        close()
    }
    drawPath(innerArrow, color = SovereignGold)
}

@Composable
fun RaidBossHudBar(
    raid: BossRaidSession,
    telegraphProgress: Float,
    canSurrender: Boolean = true,
    onSurrender: () -> Unit = {},
    onOpenRaidPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bossDef = CombatCatalog.raidBossById[raid.bossId]
    val accent = if (bossDef != null) Color(bossDef.glowHex) else SovereignGold
    val warningActive = telegraphProgress > 0.2f

    Surface(
        onClick = onOpenRaidPanel,
        shape = RoundedCornerShape(14.dp),
        color = DeepForestBg.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (warningActive) 2.dp else 1.2.dp,
            color = if (warningActive) CrimsonAlert else accent.copy(alpha = 0.85f)
        ),
        shadowElevation = 8.dp,
        modifier = modifier
            .width(268.dp)
            .testTag("hud_raid_boss_bar")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = CrimsonAlert,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = raid.bossName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "T${raid.tier} • ${raid.participantUids.size}P",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (canSurrender) {
                        Surface(
                            onClick = onSurrender,
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonAlert.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, Color(0xFFFFCDD2))
                        ) {
                            Text(
                                text = "Menyerah",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { raid.hpFraction },
                color = CrimsonAlert,
                trackColor = ForestPanelSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "HP ${raid.currentHp} / ${raid.maxHp}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentText
                )
                if (warningActive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = SovereignGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "AWAS MAGMA!",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "Kawah Naga",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
        }
    }
}
