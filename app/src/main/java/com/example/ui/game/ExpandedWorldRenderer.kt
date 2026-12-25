package com.example.ui.game

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-quality open-world terrain, organic feathered biome transitions, rivers, lakes,
 * southern coastline, grand road network, culled architectural landmarks, and biome-localized
 * atmospheric particles for the 14,000 x 9,600 Lembah Agung continent.
 *
 * Uses seamless hand-painted ShaderBrush ground textures with multi-pass organic undulating
 * borders so every expanded region (West, North, East & South of Alun-Alun) matches and
 * elevates the starter valley's painterly RPG art style.
 */
fun DrawScope.drawExpandedContinentTerrain(
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas,
    cullMinX: Float,
    cullMaxX: Float,
    cullMinY: Float,
    cullMaxY: Float
) {
    fun rectVisible(x: Float, y: Float, w: Float, h: Float, pad: Float = 140f): Boolean =
        (x + w + pad) >= cullMinX && (x - pad) <= cullMaxX &&
            (y + h + pad) >= cullMinY && (y - pad) <= cullMaxY

    fun pointVisible(x: Float, y: Float, pad: Float = 260f): Boolean =
        x in (cullMinX - pad)..(cullMaxX + pad) && y in (cullMinY - pad)..(cullMaxY + pad)

    // =========================================================================
    // 1. HAND-PAINTED SEAMLESS BIOME TERRAINS WITH ORGANIC FEATHERED EDGES
    // =========================================================================

    // --- NEW NORTH-WEST & WEST DEEP FORESTS (Hutan Pinus Utara & Hutan Purba Barat) ---
    drawOrganicTexturedBiome(
        brush = atlas.forestMossBrush,
        left = -60f, top = -60f, right = 3240f, bottom = 2480f,
        seed = 1.1f, waveAmp = 72f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF173D2B).copy(alpha = 0.14f)
    )
    drawOrganicTexturedBiome(
        brush = atlas.forestMossBrush,
        left = -60f, top = 2320f, right = 1820f, bottom = 5560f,
        seed = 2.3f, waveAmp = 68f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF123828).copy(alpha = 0.16f)
    )

    // --- NEW FAR NORTH QUARRY (Tambang Emas Purba: Ancient Sandstone & Crystal Seams) ---
    drawOrganicTexturedBiome(
        brush = atlas.ancientRuinsBrush,
        left = 3140f, top = -60f, right = 5840f, bottom = 1120f,
        seed = 3.7f, waveAmp = 62f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF7D6234).copy(alpha = 0.12f)
    )

    // --- NEW NORTH-CENTER FOREST TRANSITION (Hutan Salju Utara) ---
    drawOrganicTexturedBiome(
        brush = atlas.forestMossBrush,
        left = 5560f, top = -60f, right = 8240f, bottom = 2480f,
        seed = 4.9f, waveAmp = 76f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF28525E).copy(alpha = 0.18f)
    )

    // --- EAST FORESTS (Rimba Goblin & Hutan Kabut Kuno) ---
    drawOrganicTexturedBiome(
        brush = atlas.forestMossBrush,
        left = 5360f, top = 2360f, right = 8220f, bottom = 4620f,
        seed = 5.4f, waveAmp = 68f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF134432).copy(alpha = 0.12f)
    )
    drawOrganicTexturedBiome(
        brush = atlas.forestMossBrush,
        left = 5420f, top = 4480f, right = 8220f, bottom = 7120f,
        seed = 6.8f, waveAmp = 72f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF123B46).copy(alpha = 0.24f)
    )

    // --- CRYSTAL HIGHLANDS (Dataran Tinggi Kristal) ---
    drawOrganicTexturedBiome(
        brush = atlas.crystalSlateBrush,
        left = 8040f, top = 2360f, right = 11180f, bottom = 4820f,
        seed = 7.5f, waveAmp = 74f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY
    )

    // --- GREAT NORTHERN GLACIER & FROSTPEAK TUNDRA (Gletser Utara & Puncak Salju Abadi) ---
    drawOrganicTexturedBiome(
        brush = atlas.snowTundraBrush,
        left = 8120f, top = -60f, right = 14080f, bottom = 2480f,
        seed = 8.2f, waveAmp = 82f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY
    )
    drawOrganicTexturedBiome(
        brush = atlas.snowTundraBrush,
        left = 11060f, top = 2340f, right = 14080f, bottom = 4960f,
        seed = 9.1f, waveAmp = 76f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY
    )

    // --- GOLDEN SAVANNA & OASIS SURYA (Sabana Oasis Surya) ---
    drawOrganicTexturedBiome(
        brush = atlas.savannaSandBrush,
        left = 8060f, top = 4680f, right = 11180f, bottom = 7120f,
        seed = 10.4f, waveAmp = 74f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY
    )

    // --- ANCIENT GOLEM RUINS (Expanded across West + South-West: x 0..6680, y 5460..7760) ---
    drawOrganicTexturedBiome(
        brush = atlas.ancientRuinsBrush,
        left = -60f, top = 5460f, right = 6680f, bottom = 7760f,
        seed = 11.7f, waveAmp = 72f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY
    )

    // --- SUNSET COVE & EMERALD COAST (Teluk Senja Barat & Pantai Zamrud: x 0..7180, y 7640..9660) ---
    drawOrganicTexturedBiome(
        brush = atlas.savannaSandBrush,
        left = -60f, top = 7640f, right = 7180f, bottom = 9660f,
        seed = 12.6f, waveAmp = 68f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFFFFE5A8).copy(alpha = 0.14f)
    )

    // --- AETHER MARSH (Rawa Aether: Crystal Slate + Mystical Violet-Teal Mist) ---
    drawOrganicTexturedBiome(
        brush = atlas.crystalSlateBrush,
        left = 7040f, top = 7000f, right = 10640f, bottom = 9660f,
        seed = 13.9f, waveAmp = 76f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF2B1B4E).copy(alpha = 0.28f)
    )

    // --- OBSIDIAN CANYON & DRAGON CALDERA (Ngarai Obsidian & Kawah Naga Agung) ---
    drawOrganicTexturedBiome(
        brush = atlas.volcanicBrush,
        left = 11060f, top = 4840f, right = 14080f, bottom = 7180f,
        seed = 14.5f, waveAmp = 72f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF211624).copy(alpha = 0.24f)
    )
    drawOrganicTexturedBiome(
        brush = atlas.volcanicBrush,
        left = 10520f, top = 7040f, right = 14080f, bottom = 9660f,
        seed = 15.8f, waveAmp = 76f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY,
        tintOverlay = Color(0xFF3A1414).copy(alpha = 0.18f)
    )

    // --- STARTER QUARRY SLATE ACCENT (Northeast of Alun-Alun) ---
    drawOrganicTexturedBiome(
        brush = atlas.ancientRuinsBrush,
        left = 4660f, top = 2420f, right = 5400f, bottom = 2940f,
        seed = 16.3f, waveAmp = 38f,
        cullMinX = cullMinX, cullMaxX = cullMaxX, cullMinY = cullMinY, cullMaxY = cullMaxY
    )

    // =========================================================================
    // 2. MICRO-TERRAIN ARTISTRY & PAINTERLY GROUND DETAILS (CULLED)
    // =========================================================================

    // A. TAMAN SAKURA BARAT (West of Alun-Alun — Scenic Blossom Meadow)
    if (rectVisible(1720f, 2400f, 1580f, 2100f)) {
        // Warm sunlit garden clearing & ornamental circular terrace
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD6E7).copy(alpha = 0.22f), Color.Transparent),
                center = Offset(2480f, 3220f),
                radius = 480f
            ),
            radius = 480f,
            center = Offset(2480f, 3220f)
        )
        // Carved stone blossom plaza at Taman Sakura heart
        drawCircle(Color(0xFF8C7A6B).copy(alpha = 0.72f), radius = 154f, center = Offset(2380f, 3220f))
        drawCircle(brush = atlas.cobbleBrush, radius = 142f, center = Offset(2380f, 3220f))
        drawCircle(Color(0xFFFFB2CF).copy(alpha = 0.65f), radius = 112f, center = Offset(2380f, 3220f), style = Stroke(4f))
        drawCircle(Color(0xFFFFE4EE).copy(alpha = 0.45f), radius = 64f, center = Offset(2380f, 3220f), style = Stroke(3f))

        // Hand-scattered pink sakura petal carpets & blooming flowerbeds
        val sakuraBeds = listOf(
            Offset(2980f, 2940f), Offset(2760f, 2860f), Offset(2520f, 2840f),
            Offset(2220f, 2920f), Offset(2020f, 2960f), Offset(2940f, 3480f),
            Offset(2660f, 3540f), Offset(2280f, 3580f), Offset(2040f, 3520f),
            Offset(2520f, 3960f), Offset(2860f, 4080f), Offset(2160f, 4120f)
        )
        val sway = sin(t * 2.0f) * 2.5f
        for ((idx, pt) in sakuraBeds.withIndex()) {
            if (!pointVisible(pt.x, pt.y, 120f)) continue
            drawOval(Color(0xFFFFC1D9).copy(alpha = 0.34f), Offset(pt.x - 54f, pt.y - 30f), Size(108f, 60f))
            drawCircle(Color(0xFF3E7847), 16f, pt)
            val c1 = if (idx % 2 == 0) Color(0xFFFF8AB8) else Color(0xFFFFC1E3)
            drawCircle(c1, 6f, Offset(pt.x - 10f + sway, pt.y - 6f))
            drawCircle(Color(0xFFFFF0F6), 5f, Offset(pt.x + 8f + sway, pt.y + 4f))
            drawCircle(c1, 4.5f, Offset(pt.x + 2f - sway, pt.y - 10f))
            drawCircle(Color(0xFFFFD54F), 3.5f, Offset(pt.x - 20f, pt.y + 10f))
        }
    }

    // B. BUKIT KINCIR UTARA (Directly North of Alun-Alun — Sunlit Terraced Hills)
    if (rectVisible(3200f, 1020f, 2480f, 1460f)) {
        // Gentle sunlit hill contour bands giving elevation feel
        val hills = listOf(
            Triple(Offset(3680f, 1860f), Size(540f, 300f), Color(0xFFA8EB75).copy(alpha = 0.16f)),
            Triple(Offset(4860f, 1820f), Size(580f, 320f), Color(0xFFA8EB75).copy(alpha = 0.16f)),
            Triple(Offset(4220f, 2060f), Size(680f, 240f), Color(0xFF96E066).copy(alpha = 0.14f))
        )
        for ((pos, sz, col) in hills) {
            if (!pointVisible(pos.x, pos.y, 400f)) continue
            drawOval(col, Offset(pos.x - sz.width / 2f, pos.y - sz.height / 2f), sz)
            drawOval(
                color = Color(0xFF569445).copy(alpha = 0.25f),
                topLeft = Offset(pos.x - sz.width / 2f, pos.y - sz.height / 2f),
                size = sz,
                style = Stroke(width = 4f)
            )
        }
        // Golden wildflower meadows around Bukit Kincir
        val hillFlowers = listOf(
            Offset(3580f, 1940f), Offset(3840f, 1820f), Offset(3460f, 2140f),
            Offset(4680f, 1920f), Offset(5020f, 1840f), Offset(4840f, 2120f),
            Offset(3960f, 2160f), Offset(4480f, 2140f), Offset(4220f, 1780f)
        )
        val sway = sin(t * 2.3f) * 2.5f
        for ((idx, pos) in hillFlowers.withIndex()) {
            if (!pointVisible(pos.x, pos.y, 90f)) continue
            drawCircle(Color(0xFF2D6638), 15f, pos)
            val col = when (idx % 3) {
                0 -> Color(0xFFFFD54F)
                1 -> Color(0xFFFF8A65)
                else -> Color(0xFFFFF8E1)
            }
            drawCircle(col, 5.5f, Offset(pos.x - 6f + sway, pos.y - 5f))
            drawCircle(Color(0xFFFFF3C4), 4.5f, Offset(pos.x + 7f + sway, pos.y + 3f))
            drawCircle(col, 4f, Offset(pos.x + 2f - sway, pos.y - 8f))
        }
    }

    // C. TAMBANG EMAS PURBA (Far North Quarry — Rail Tracks & Golden Ore Seams)
    if (rectVisible(3200f, 0f, 2600f, 1120f)) {
        // Minecart wooden rail track leading south from the Northern Mine Entrance
        val railX = 4480f
        drawLine(Color(0xFF5D4037), Offset(railX - 18f, 300f), Offset(railX - 18f, 1020f), strokeWidth = 5f)
        drawLine(Color(0xFF5D4037), Offset(railX + 18f, 300f), Offset(railX + 18f, 1020f), strokeWidth = 5f)
        var ry = 320f
        while (ry <= 1000f) {
            drawLine(Color(0xFF795548), Offset(railX - 26f, ry), Offset(railX + 26f, ry), strokeWidth = 6f)
            ry += 28f
        }
        // Shimmering exposed gold veins on the quarry floor
        val goldSeams = listOf(Offset(3860f, 520f), Offset(4180f, 740f), Offset(4860f, 640f), Offset(5220f, 780f))
        val pulse = 0.40f + 0.30f * sin(t * 3.5f)
        for (pt in goldSeams) {
            if (!pointVisible(pt.x, pt.y, 120f)) continue
            drawLine(Color(0xFFFFCA28).copy(alpha = pulse), Offset(pt.x - 36f, pt.y - 12f), Offset(pt.x + 38f, pt.y + 14f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFF59D).copy(alpha = pulse * 0.8f), Offset(pt.x - 16f, pt.y + 18f), Offset(pt.x + 24f, pt.y - 16f), strokeWidth = 3f, cap = StrokeCap.Round)
        }
    }

    // D. WEST & NORTH DEEP FORESTS (Mossy Glades & Glowing Mushrooms)
    if (rectVisible(0f, 0f, 3200f, 5500f)) {
        val glades = listOf(
            Offset(860f, 3680f), Offset(1240f, 2940f), Offset(620f, 4460f),
            Offset(1480f, 1240f), Offset(860f, 880f), Offset(2460f, 1180f)
        )
        for ((i, g) in glades.withIndex()) {
            if (!pointVisible(g.x, g.y, 180f)) continue
            drawOval(Color(0xFF66BB6A).copy(alpha = 0.14f), Offset(g.x - 110f, g.y - 68f), Size(220f, 136f))
            val glow = 0.45f + 0.30f * sin(t * 2.8f + i)
            drawCircle(Color(0xFF80F2FF).copy(alpha = glow), 5f, Offset(g.x - 32f, g.y + 18f))
            drawCircle(Color(0xFF9BFFB0).copy(alpha = glow), 4f, Offset(g.x + 40f, g.y - 16f))
        }
    }

    // E. PADANG BUNGA SELATAN (South Blossom Meadow Wildflowers)
    if (rectVisible(3200f, 3780f, 2300f, 1780f)) {
        val patches = listOf(
            Offset(3580f, 4120f) to Color(0xFFFF8A65),
            Offset(4120f, 4240f) to Color(0xFFFFD54F),
            Offset(4680f, 4340f) to Color(0xFFFF80AB),
            Offset(5080f, 4640f) to Color(0xFF80DEEA),
            Offset(3620f, 5140f) to Color(0xFFFFD54F),
            Offset(4340f, 5180f) to Color(0xFFFF80AB),
            Offset(4960f, 5140f) to Color(0xFFFFF59D)
        )
        val sway = sin(t * 2.2f) * 2.5f
        for ((pos, col) in patches) {
            if (!pointVisible(pos.x, pos.y, 80f)) continue
            drawCircle(Color(0xFF2E6B3A), 16f, pos)
            drawCircle(col, 6f, Offset(pos.x - 7f + sway, pos.y - 5f))
            drawCircle(Color.White, 4.5f, Offset(pos.x + 8f + sway, pos.y + 3f))
            drawCircle(col, 4.5f, Offset(pos.x + 2f - sway, pos.y - 8f))
        }
    }

    // F. DATARAN TINGGI KRISTAL (Glowing Crystal Veins & Arcane Circles)
    if (rectVisible(8050f, 2380f, 3100f, 2440f)) {
        val crystalClusters = listOf(
            Offset(8680f, 2940f), Offset(10240f, 3020f), Offset(8860f, 4240f),
            Offset(10380f, 4260f), Offset(9580f, 4120f)
        )
        val shimmer = 0.25f + 0.20f * sin(t * 3.4f)
        for (c in crystalClusters) {
            if (!pointVisible(c.x, c.y, 180f)) continue
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF5CE1FF).copy(alpha = shimmer), Color.Transparent),
                    center = c,
                    radius = 120f
                ),
                radius = 120f,
                center = c
            )
            drawCircle(Color(0xFF8BE9FF).copy(alpha = 0.42f), 58f, c, style = Stroke(2.5f))
        }
    }

    // G. PUNCAK SALJU ABADI & GLETSER UTARA (Sculpted Snowdrifts & Glacial Cracks)
    if (rectVisible(8120f, 0f, 5900f, 4960f)) {
        val drifts = listOf(
            Offset(9420f, 840f), Offset(10860f, 1480f), Offset(12840f, 1680f),
            Offset(11820f, 3040f), Offset(13240f, 2980f), Offset(12140f, 4340f), Offset(13380f, 4260f)
        )
        for (d in drifts) {
            if (!pointVisible(d.x, d.y, 260f)) continue
            drawOval(Color.White.copy(alpha = 0.34f), Offset(d.x - 140f, d.y - 44f), Size(280f, 88f))
            drawOval(Color(0xFFB3E5FC).copy(alpha = 0.26f), Offset(d.x - 120f, d.y + 8f), Size(240f, 40f))
        }
    }

    // H. SABANA EMAS & OASIS SURYA (Lush Feathered Emerald Grass Ring around Oasis!)
    if (pointVisible(WorldBounds.OASIS_X, WorldBounds.OASIS_Y, 540f)) {
        drawOval(
            brush = atlas.grassBrush,
            topLeft = Offset(WorldBounds.OASIS_X - 445f, WorldBounds.OASIS_Y - 330f),
            size = Size(890f, 660f),
            alpha = 0.42f
        )
        drawOval(
            brush = atlas.grassBrush,
            topLeft = Offset(WorldBounds.OASIS_X - 385f, WorldBounds.OASIS_Y - 285f),
            size = Size(770f, 570f),
            alpha = 0.85f
        )
    }

    // I. RERUNTUHAN GOLEM (Carved Mandala Temple Plaza Flooring)
    if (rectVisible(0f, 5460f, 6680f, 2300f)) {
        val ruinPlazas = listOf(Offset(1620f, 6680f), Offset(4880f, 6680f), Offset(3320f, 6320f))
        for (rp in ruinPlazas) {
            if (!pointVisible(rp.x, rp.y, 320f)) continue
            drawCircle(Color(0xFF4F463B).copy(alpha = 0.65f), 205f, rp)
            drawCircle(brush = atlas.cobbleBrush, radius = 192f, center = rp, alpha = 0.85f)
            drawCircle(Color(0xFFD9B87A).copy(alpha = 0.48f), 148f, rp, style = Stroke(4f))
            drawCircle(Color(0xFFD9B87A).copy(alpha = 0.36f), 84f, rp, style = Stroke(3f))
        }
    }

    // J. RAWA AETHER (Luminous Violet-Turquoise Marsh Pools)
    if (rectVisible(7040f, 7000f, 3600f, 2600f)) {
        val marshPools = listOf(
            Triple(Offset(8180f, 7960f), 195f, 118f),
            Triple(Offset(9560f, 8040f), 215f, 128f),
            Triple(Offset(8840f, 8980f), 235f, 134f),
            Triple(Offset(7860f, 9020f), 170f, 102f)
        )
        val glow = 0.30f + 0.22f * sin(t * 2.8f)
        for ((pos, rx, ry) in marshPools) {
            if (!pointVisible(pos.x, pos.y, rx + 60f)) continue
            drawOval(Color(0xFF4A2575).copy(alpha = 0.55f), Offset(pos.x - rx - 14f, pos.y - ry - 10f), Size((rx + 14f) * 2f, (ry + 10f) * 2f))
            drawOval(brush = atlas.waterBrush, topLeft = Offset(pos.x - rx, pos.y - ry), size = Size(rx * 2f, ry * 2f), alpha = 0.72f)
            drawOval(Color(0xFFB388FF).copy(alpha = glow), Offset(pos.x - rx * 0.7f, pos.y - ry * 0.7f), Size(rx * 1.4f, ry * 1.4f))
        }
    }

    // K. NGARAI OBSIDIAN & KAWAH NAGA AGUNG (Glowing Magma Veins & Grand Raid Arena)
    if (rectVisible(10520f, 4840f, 3560f, 4800f)) {
        val lavaPulse = 0.55f + 0.38f * sin(t * 3.8f)
        val magmaCracks = listOf(
            Offset(11520f, 5420f) to Offset(12240f, 5680f),
            Offset(12920f, 5480f) to Offset(13540f, 5880f),
            Offset(11480f, 6520f) to Offset(12320f, 6780f),
            Offset(11080f, 7620f) to Offset(11760f, 7920f),
            Offset(13060f, 7560f) to Offset(13640f, 8040f),
            Offset(11180f, 9080f) to Offset(11960f, 8820f),
            Offset(12880f, 8980f) to Offset(13580f, 9160f)
        )
        for ((start, end) in magmaCracks) {
            if (!rectVisible(minOf(start.x, end.x), minOf(start.y, end.y), abs(end.x - start.x) + 40f, abs(end.y - start.y) + 40f)) continue
            drawLine(Color(0xFFFF3D00).copy(alpha = lavaPulse * 0.45f), start, end, strokeWidth = 18f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFAB40).copy(alpha = lavaPulse), start, end, strokeWidth = 6f, cap = StrokeCap.Round)
        }
    }

    // L. ALL 3 DISTINCT RAID BOSS ARENAS (Tier I Crystal, Tier II Volcanic, Tier III Abyssal)
    for (arena in WorldBounds.raidArenas) {
        if (!pointVisible(arena.arenaX, arena.arenaY, arena.arenaRadius + 160f)) continue
        val ax = arena.arenaX
        val ay = arena.arenaY
        val ar = arena.arenaRadius
        val primary = Color(arena.primaryHex)
        val glow = Color(arena.glowHex)
        val pulse = 0.55f + 0.30f * sin(t * 2.6f + arena.tier)
        val darkCenter = when (arena.tier) {
            1 -> Color(0xFF0C2236).copy(alpha = 0.74f)
            3 -> Color(0xFF200A2C).copy(alpha = 0.78f)
            else -> Color(0xFF2B1114).copy(alpha = 0.74f)
        }
        // Ambient ritual crater floor glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.30f * pulse), darkCenter, Color.Transparent),
                center = Offset(ax, ay),
                radius = ar + 68f
            ),
            radius = ar + 68f,
            center = Offset(ax, ay)
        )
        // Outer etched ritual border with soft bloom
        drawCircle(primary.copy(alpha = 0.22f * pulse), radius = ar + 8f, center = Offset(ax, ay), style = Stroke(width = 16f))
        drawCircle(primary.copy(alpha = 0.62f + 0.24f * sin(t * 2.5f + arena.tier)), radius = ar, center = Offset(ax, ay), style = Stroke(width = 7.5f))
        drawCircle(glow.copy(alpha = 0.48f), radius = ar * 0.68f, center = Offset(ax, ay), style = Stroke(width = 3.8f))
        drawCircle(primary.copy(alpha = 0.40f), radius = ar * 0.34f, center = Offset(ax, ay), style = Stroke(width = 3f))
        // Slowly rotating arcane rune spokes & glowing perimeter sigil orbs
        val spin = t * 0.16f * (if (arena.tier == 2) -1f else 1f)
        for (i in 0 until 8) {
            val ang = i * (PI.toFloat() / 4f) + spin
            drawLine(
                color = glow.copy(alpha = 0.36f),
                start = Offset(ax + cos(ang) * ar * 0.36f, ay + sin(ang) * ar * 0.36f),
                end = Offset(ax + cos(ang) * ar * 0.96f, ay + sin(ang) * ar * 0.96f),
                strokeWidth = 2.8f,
                cap = StrokeCap.Round
            )
            val orbX = ax + cos(ang) * ar
            val orbY = ay + sin(ang) * ar
            drawCircle(glow.copy(alpha = 0.35f * pulse), radius = 12f, center = Offset(orbX, orbY))
            drawCircle(Color.White.copy(alpha = 0.72f * pulse), radius = 4.2f, center = Offset(orbX, orbY))
        }
    }

    // =========================================================================
    // 3. GRAND INTERCONNECTED CONTINENT ROAD NETWORK (WEST, NORTH, EAST & SOUTH)
    // =========================================================================
    val roadShadow = Color(0xFF284227).copy(alpha = 0.28f)
    val roadBorder = Color(0xFF7D613C).copy(alpha = 0.88f)
    fun drawRoadSegment(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = 74f) {
        val minX = minOf(x1, x2) - width
        val minY = minOf(y1, y2) - width
        val rw = abs(x2 - x1) + width * 2f
        val rh = abs(y2 - y1) + width * 2f
        if (!rectVisible(minX, minY, rw, rh, 60f)) return
        drawLine(roadShadow, Offset(x1, y1), Offset(x2, y2), strokeWidth = width + 24f, cap = StrokeCap.Round)
        drawLine(roadBorder, Offset(x1, y1), Offset(x2, y2), strokeWidth = width + 14f, cap = StrokeCap.Round)
        drawLine(atlas.cobbleBrush, Offset(x1, y1), Offset(x2, y2), strokeWidth = width, cap = StrokeCap.Round)
    }

    // --- NEW WEST EXPANSION ROADS (Straight left from Alun-Alun!) ---
    drawRoadSegment(3240f, 3200f, 760f, 3200f, 78f)          // West Sakura Boulevard -> Sungai Barat Bridge -> Hutan Purba Barat
    drawRoadSegment(2380f, 3200f, 2380f, 5600f, 64f)         // Taman Sakura South Trail -> Reruntuhan Barat
    drawRoadSegment(860f, 1240f, 860f, 5600f, 62f)           // Far-West Frontier Trail (North Pinewoods -> Hutan Purba -> West Ruins)
    drawRoadSegment(860f, 5600f, 4380f, 5600f, 68f)          // Southern Ruins West-East Avenue (crosses Sungai Barat South Bridge)
    drawRoadSegment(1420f, 5600f, 1420f, 8980f, 66f)         // Teluk Senja Coastal Promenade -> West Pier

    // --- NEW NORTH EXPANSION ROADS (Straight up from Alun-Alun & Gerbang Wilayahku!) ---
    drawRoadSegment(4010f, 2400f, 4010f, 1840f, 62f)         // West leg around House up to Bukit Kincir Utara
    drawRoadSegment(4444f, 2400f, 4444f, 1840f, 62f)         // East leg around House up to Bukit Kincir Utara
    drawRoadSegment(3640f, 1840f, 4820f, 1840f, 66f)         // Bukit Kincir Scenic Terrace Promenade (south of Telaga Embun)
    drawRoadSegment(4220f, 1840f, 4220f, 1620f, 56f)         // Approach to Telaga Embun Utara Viewing Deck
    drawRoadSegment(3640f, 1840f, 3640f, 1240f, 64f)         // West ascent past Telaga Embun to North Crossroad
    drawRoadSegment(4820f, 1840f, 4820f, 1240f, 64f)         // East ascent past Telaga Embun to North Crossroad
    drawRoadSegment(860f, 1240f, 11420f, 1240f, 70f)         // GRAND NORTHERN ALPINE HIGHWAY (Pinewoods -> Goldmine -> Snow Woods -> Glacier!)
    drawRoadSegment(4480f, 1240f, 4480f, 580f, 66f)          // Tambang Emas Purba Quarry Ascent
    drawRoadSegment(11420f, 1240f, 11420f, 3160f, 68f)       // Glacier -> Frostpeak Connector

    // --- SHIFTED EAST & SOUTH CONTINENT ROADS (connecting seamlessly to Alun-Alun) ---
    drawRoadSegment(4800f, 3195f, 12000f, 3190f, 76f)        // Northern Imperial Highway (Alun-Alun -> Rimba Goblin -> Crystal -> Frostpeak)
    drawRoadSegment(4380f, 3540f, 4380f, 7700f, 72f)         // Southern Blossom & Ruins Avenue
    drawRoadSegment(4380f, 7700f, 5040f, 7700f, 68f)         // Pantai Zamrud Bend
    drawRoadSegment(5040f, 7700f, 5040f, 8990f, 68f)         // Pantai Zamrud Pier Approach
    drawRoadSegment(4380f, 5600f, 12560f, 5600f, 74f)        // Central Heartland Crossroad (Ruins -> Hutan Kabut -> Sabana -> Obsidian)
    drawRoadSegment(6650f, 3195f, 6650f, 7000f, 66f)         // Central Forest Corridor
    drawRoadSegment(6650f, 7000f, 8820f, 7000f, 68f)         // South Bridge Road -> Rawa Aether
    drawRoadSegment(10600f, 3190f, 10600f, 8350f, 66f)       // Crystal -> Savanna -> Marsh Spine
    drawRoadSegment(12000f, 3190f, 12000f, 8350f, 72f)       // Eastern Frontier Highway (Frostpeak -> Obsidian -> Kawah Naga)
    drawRoadSegment(5040f, 8350f, 11820f, 8350f, 72f)        // Southern Causeway (Pantai Zamrud -> Rawa Aether -> Raid Altar!)

    // =========================================================================
    // 4. TWO FLOWING RIVERS (SUNGAI BARAT & SUNGAI ZAMRUD) + 7 WOODEN BRIDGES
    // =========================================================================
    // Sungai Barat (Western River, y: 0..6200)
    if (rectVisible(1450f, 0f, 660f, 6260f)) {
        drawNaturalRiver(
            t = t,
            atlas = atlas,
            yStart = 0f,
            yEnd = 6200f,
            riverWidth = 132f,
            centerXFn = WorldLayout::westRiverCenterX,
            cullMinY = cullMinY,
            cullMaxY = cullMaxY
        )
        // 3 Grand Wooden Bridges across Sungai Barat
        for (bridgeY in listOf(1240f, 3200f, 5600f)) {
            if (pointVisible(WorldLayout.westRiverCenterX(bridgeY), bridgeY, 220f)) {
                drawWoodenRiverBridge(WorldLayout.westRiverCenterX(bridgeY), bridgeY, halfSpan = 112f, bridgeHalfH = 74f)
            }
        }
    }

    // Sungai Zamrud (Eastern Emerald River, y: 0..7450)
    if (rectVisible(7780f, 0f, 720f, 7500f)) {
        drawNaturalRiver(
            t = t,
            atlas = atlas,
            yStart = 0f,
            yEnd = 7450f,
            riverWidth = 144f,
            centerXFn = WorldLayout::riverCenterX,
            cullMinY = cullMinY,
            cullMaxY = cullMaxY
        )
        // 4 Grand Wooden Bridges across Sungai Zamrud
        for (bridgeY in listOf(1240f, 3190f, 5600f, 7000f)) {
            if (pointVisible(WorldLayout.riverCenterX(bridgeY), bridgeY, 220f)) {
                drawWoodenRiverBridge(WorldLayout.riverCenterX(bridgeY), bridgeY, halfSpan = 122f, bridgeHalfH = 76f)
            }
        }
    }

    // =========================================================================
    // 5. SIX EXPANDED LAKES & OASIS (Starter Lake is drawn by WorldCanvas)
    // =========================================================================
    // 5a. Telaga Embun Utara (Bukit Kincir Utara — with walkable south viewing deck)
    if (pointVisible(WorldBounds.DEW_LAKE_X, WorldBounds.DEW_LAKE_Y, WorldBounds.DEW_LAKE_RX + 140f)) {
        drawContinentLake(
            cx = WorldBounds.DEW_LAKE_X, cy = WorldBounds.DEW_LAKE_Y,
            rx = WorldBounds.DEW_LAKE_RX, ry = WorldBounds.DEW_LAKE_RY,
            shoreColor = Color(0xFFD9C794), tintColor = Color(0xFF4DD0E1).copy(alpha = 0.14f),
            t = t, atlas = atlas
        )
        // Walkable South Wooden Viewing Deck (x: 4155..4285, y: 1545..1670)
        drawWoodenPierVertical(cx = 4220f, topY = 1545f, bottomY = 1665f, width = 112f)
        val lilyBob = sin(t * 1.9f) * 2.5f
        drawSprite(atlas.lakeLily, cx = WorldBounds.DEW_LAKE_X - 115f, bottomY = WorldBounds.DEW_LAKE_Y + 35f + lilyBob, targetHeight = 76f)
        drawSprite(atlas.lakeLily, cx = WorldBounds.DEW_LAKE_X + 125f, bottomY = WorldBounds.DEW_LAKE_Y - 22f - lilyBob, targetHeight = 70f, flipX = true)
        drawSprite(atlas.lakeBoat, cx = WorldBounds.DEW_LAKE_X + 86f, bottomY = WorldBounds.DEW_LAKE_Y + 72f + sin(t * 2.0f) * 3f, targetHeight = 82f, rotationDegrees = sin(t * 1.5f) * 2.2f)
    }

    // 5b. Danau Gletser Utara (Far North-East Glacier Lake)
    if (pointVisible(WorldBounds.GLACIER_LAKE_X, WorldBounds.GLACIER_LAKE_Y, WorldBounds.GLACIER_LAKE_RX + 140f)) {
        drawContinentLake(
            cx = WorldBounds.GLACIER_LAKE_X, cy = WorldBounds.GLACIER_LAKE_Y,
            rx = WorldBounds.GLACIER_LAKE_RX, ry = WorldBounds.GLACIER_LAKE_RY,
            shoreColor = Color(0xFFE1F5FE), tintColor = Color(0xFFB3E5FC).copy(alpha = 0.42f),
            t = t, atlas = atlas, isFrozen = true
        )
    }

    // 5c. Telaga Teratai (Padang Bunga Selatan — with walkable east deck)
    if (pointVisible(WorldBounds.LOTUS_POND_X, WorldBounds.LOTUS_POND_Y, WorldBounds.LOTUS_POND_RX + 140f)) {
        drawContinentLake(
            cx = WorldBounds.LOTUS_POND_X, cy = WorldBounds.LOTUS_POND_Y,
            rx = WorldBounds.LOTUS_POND_RX, ry = WorldBounds.LOTUS_POND_RY,
            shoreColor = Color(0xFFD9C08B), tintColor = Color(0xFF26A69A).copy(alpha = 0.14f),
            t = t, atlas = atlas
        )
        drawSprite(atlas.lakeDock, cx = WorldBounds.LOTUS_POND_X + 215f, bottomY = WorldBounds.LOTUS_POND_Y + 46f, targetHeight = 132f, flipX = true)
        val bob = sin(t * 1.8f) * 2.5f
        drawSprite(atlas.lakeLily, cx = WorldBounds.LOTUS_POND_X - 82f, bottomY = WorldBounds.LOTUS_POND_Y - 12f + bob, targetHeight = 76f)
        drawSprite(atlas.lakeLily, cx = WorldBounds.LOTUS_POND_X + 46f, bottomY = WorldBounds.LOTUS_POND_Y + 86f - bob, targetHeight = 72f, flipX = true)
    }

    // 5d. Telaga Aether (Dataran Tinggi Kristal — with south viewing deck)
    if (pointVisible(WorldBounds.AETHER_LAKE_X, WorldBounds.AETHER_LAKE_Y, WorldBounds.AETHER_LAKE_RX + 140f)) {
        drawContinentLake(
            cx = WorldBounds.AETHER_LAKE_X, cy = WorldBounds.AETHER_LAKE_Y,
            rx = WorldBounds.AETHER_LAKE_RX, ry = WorldBounds.AETHER_LAKE_RY,
            shoreColor = Color(0xFF90A4AE), tintColor = Color(0xFF40C4FF).copy(alpha = 0.28f),
            t = t, atlas = atlas
        )
        drawWoodenPierVertical(cx = WorldBounds.AETHER_LAKE_X, topY = WorldBounds.AETHER_LAKE_Y + 135f, bottomY = WorldBounds.AETHER_LAKE_Y + 265f, width = 114f)
    }

    // 5e. Danau Es Beku (Puncak Salju Abadi)
    if (pointVisible(WorldBounds.FROST_LAKE_X, WorldBounds.FROST_LAKE_Y, WorldBounds.FROST_LAKE_RX + 140f)) {
        drawContinentLake(
            cx = WorldBounds.FROST_LAKE_X, cy = WorldBounds.FROST_LAKE_Y,
            rx = WorldBounds.FROST_LAKE_RX, ry = WorldBounds.FROST_LAKE_RY,
            shoreColor = Color(0xFFE3F2FD), tintColor = Color(0xFF81D4FA).copy(alpha = 0.44f),
            t = t, atlas = atlas, isFrozen = true
        )
    }

    // 5f. Oasis Surya (Sabana Emas)
    if (pointVisible(WorldBounds.OASIS_X, WorldBounds.OASIS_Y, WorldBounds.OASIS_RX + 140f)) {
        drawContinentLake(
            cx = WorldBounds.OASIS_X, cy = WorldBounds.OASIS_Y,
            rx = WorldBounds.OASIS_RX, ry = WorldBounds.OASIS_RY,
            shoreColor = Color(0xFFEAD299), tintColor = Color(0xFF00BCD4).copy(alpha = 0.16f),
            t = t, atlas = atlas
        )
        drawSprite(atlas.lakeBoat, cx = WorldBounds.OASIS_X + 70f, bottomY = WorldBounds.OASIS_Y + 42f + sin(t * 2f) * 3f, targetHeight = 82f)
    }

    // =========================================================================
    // 6. SOUTHERN EMERALD OCEAN & TELUK SENJA COASTLINE (x: 0..7250, y > ~9080)
    // =========================================================================
    if (rectVisible(0f, 8820f, 7350f, 840f)) {
        val wetSandPath = Path()
        val oceanPath = Path()
        val foamPath = Path()
        val foamPath2 = Path()
        val foamShift = sin(t * 2.2f) * 10f
        var x = 0f
        while (x <= 7280f) {
            val sy = WorldLayout.oceanShoreY(x)
            if (x == 0f) {
                wetSandPath.moveTo(0f, sy - 46f)
                oceanPath.moveTo(0f, sy)
                foamPath.moveTo(0f, sy + 14f + foamShift)
                foamPath2.moveTo(0f, sy + 52f + sin(t * 1.9f + 1.4f) * 11f)
            } else {
                wetSandPath.lineTo(x, sy - 46f)
                oceanPath.lineTo(x, sy)
                foamPath.lineTo(x, sy + 14f + sin(t * 2.4f + x * 0.006f) * 9f)
                foamPath2.lineTo(x, sy + 52f + sin(t * 1.9f + x * 0.005f + 1.4f) * 10f)
            }
            x += 120f
        }
        wetSandPath.lineTo(7280f, WorldBounds.HEIGHT)
        wetSandPath.lineTo(0f, WorldBounds.HEIGHT)
        wetSandPath.close()

        oceanPath.lineTo(7280f, WorldBounds.HEIGHT)
        oceanPath.lineTo(0f, WorldBounds.HEIGHT)
        oceanPath.close()

        // Wet golden shoreline band with subtle darkened water-edge rim
        drawPath(wetSandPath, color = Color(0xFFC8A66A).copy(alpha = 0.72f))
        // Hand-painted turquoise ocean water texture + coastal shallow-to-deep vertical gradient
        drawPath(oceanPath, brush = atlas.waterBrush)
        drawPath(
            oceanPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4BE0E8).copy(alpha = 0.22f),
                    Color(0xFF0E6E91).copy(alpha = 0.26f),
                    Color(0xFF063752).copy(alpha = 0.44f)
                ),
                startY = 9000f,
                endY = WorldBounds.HEIGHT
            )
        )
        // Dual animated seafoam wave crests (foreground bright crest + trailing surf line)
        drawPath(foamPath2, color = Color(0xFFCCF6FF).copy(alpha = 0.36f), style = Stroke(width = 7f, cap = StrokeCap.Round))
        drawPath(foamPath, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = 10f, cap = StrokeCap.Round))
        drawPath(foamPath, color = Color(0xFF80F2FF).copy(alpha = 0.32f), style = Stroke(width = 18f, cap = StrokeCap.Round))

        // Sparkling sunlit ocean diamond glints
        val glintStart = ((cullMinX / 220f).toInt() * 220f).coerceAtLeast(120f)
        val glintEnd = cullMaxX.coerceAtMost(7150f)
        var gx = glintStart
        while (gx <= glintEnd) {
            val gy = WorldLayout.oceanShoreY(gx) + 95f + ((gx.toInt() % 3) * 58f)
            val shimmer = (0.18f + 0.75f * sin(t * 3.4f + gx * 0.015f)).coerceIn(0f, 1f)
            if (shimmer > 0.35f) {
                val sr = 3.5f + shimmer * 3.5f
                drawLine(Color.White.copy(alpha = shimmer * 0.65f), Offset(gx - sr * 1.4f, gy), Offset(gx + sr * 1.4f, gy), strokeWidth = 2f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = shimmer * 0.55f), Offset(gx, gy - sr), Offset(gx, gy + sr), strokeWidth = 1.8f, cap = StrokeCap.Round)
            }
            gx += 220f
        }

        // 2 Walkable Coastal Wooden Piers (Teluk Senja Barat & Pantai Zamrud)
        if (pointVisible(1420f, 9110f, 260f)) {
            drawWoodenPierVertical(cx = 1420f, topY = 8940f, bottomY = 9280f, width = 128f)
            drawSprite(atlas.lakeBoat, cx = 1610f, bottomY = 9240f + sin(t * 2.1f) * 4f, targetHeight = 88f, rotationDegrees = sin(t * 1.7f) * 2.5f)
        }
        if (pointVisible(5040f, 9120f, 260f)) {
            drawWoodenPierVertical(cx = 5040f, topY = 8950f, bottomY = 9290f, width = 132f)
            drawSprite(atlas.lakeBoat, cx = 5240f, bottomY = 9255f + sin(t * 1.9f) * 4f, targetHeight = 90f, rotationDegrees = sin(t * 1.5f) * 2.6f)
        }
    }

    // Subtle regional ground title banners near each Raid Arena
    for (arena in WorldBounds.raidArenas) {
        if (pointVisible(arena.arenaX, arena.arenaY, arena.arenaRadius + 260f)) {
            drawContext.canvas.nativeCanvas.drawText(
                arena.arenaName.uppercase(),
                arena.arenaX,
                arena.arenaY - arena.arenaRadius - 24f,
                labelPaint
            )
        }
    }
}

/**
 * Draws a richly textured biome polygon with natural sinusoidal undulating borders
 * and 3 feathered alpha passes so biome transitions blend organically with zero harsh seams.
 */
private fun DrawScope.drawOrganicTexturedBiome(
    brush: Brush,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    seed: Float,
    waveAmp: Float,
    cullMinX: Float,
    cullMaxX: Float,
    cullMinY: Float,
    cullMaxY: Float,
    tintOverlay: Color? = null
) {
    val margin = waveAmp + 110f
    if (right + margin < cullMinX || left - margin > cullMaxX ||
        bottom + margin < cullMinY || top - margin > cullMaxY
    ) return

    // 3 concentric feathered organic passes (outer soft feather -> mid blend -> full crisp core)
    val outerPath = buildOrganicBiomePath(left - 75f, top - 75f, right + 75f, bottom + 75f, seed, waveAmp)
    val midPath = buildOrganicBiomePath(left - 22f, top - 22f, right + 22f, bottom + 22f, seed + 0.35f, waveAmp * 0.88f)
    val corePath = buildOrganicBiomePath(left + 36f, top + 36f, right - 36f, bottom - 36f, seed + 0.70f, waveAmp * 0.72f)

    drawPath(outerPath, brush = brush, alpha = 0.36f)
    drawPath(midPath, brush = brush, alpha = 0.74f)
    drawPath(corePath, brush = brush, alpha = 1.0f)

    if (tintOverlay != null) {
        drawPath(midPath, color = tintOverlay)
    }
}

private fun buildOrganicBiomePath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    seed: Float,
    waveAmp: Float
): Path {
    val path = Path()
    val w = (right - left).coerceAtLeast(100f)
    val h = (bottom - top).coerceAtLeast(100f)
    val stepsX = 12
    val stepsY = 10

    fun jitter(i: Int, sideOffset: Float): Float =
        (sin(i * 1.15f + seed + sideOffset) * 0.65f + cos(i * 2.3f - seed * 1.4f + sideOffset) * 0.35f) * waveAmp

    // Top edge (left -> right)
    for (i in 0..stepsX) {
        val frac = i.toFloat() / stepsX
        val px = left + w * frac
        val edgeScale = if (top <= 0f) 0f else sin(frac * PI.toFloat())
        val py = top + jitter(i, 0.0f) * edgeScale
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    // Right edge (top -> bottom)
    for (i in 1..stepsY) {
        val frac = i.toFloat() / stepsY
        val edgeScale = if (right >= WorldBounds.WIDTH) 0f else sin(frac * PI.toFloat())
        val px = right + jitter(i, 2.1f) * edgeScale
        val py = top + h * frac
        path.lineTo(px, py)
    }
    // Bottom edge (right -> left)
    for (i in 1..stepsX) {
        val frac = i.toFloat() / stepsX
        val edgeScale = if (bottom >= WorldBounds.HEIGHT) 0f else sin(frac * PI.toFloat())
        val px = right - w * frac
        val py = bottom + jitter(i, 4.3f) * edgeScale
        path.lineTo(px, py)
    }
    // Left edge (bottom -> top)
    for (i in 1 until stepsY) {
        val frac = i.toFloat() / stepsY
        val edgeScale = if (left <= 0f) 0f else sin(frac * PI.toFloat())
        val px = left + jitter(i, 6.5f) * edgeScale
        val py = bottom - h * frac
        path.lineTo(px, py)
    }
    path.close()
    return path
}

private fun DrawScope.drawNaturalRiver(
    t: Float,
    atlas: GameSpriteAtlas,
    yStart: Float,
    yEnd: Float,
    riverWidth: Float,
    centerXFn: (Float) -> Float,
    cullMinY: Float,
    cullMaxY: Float
) {
    val segStart = (cullMinY - 260f).coerceAtLeast(yStart)
    val segEnd = (cullMaxY + 260f).coerceAtMost(yEnd)
    if (segStart >= segEnd) return

    val riverPath = Path()
    var y = segStart
    var first = true
    while (y <= segEnd + 90f) {
        val cy = y.coerceAtMost(yEnd)
        val cx = centerXFn(cy)
        if (first) {
            riverPath.moveTo(cx, cy)
            first = false
        } else {
            riverPath.lineTo(cx, cy)
        }
        y += 95f
    }

    // Layered riverbank: soft grass shadow -> warm sandy pebbles -> shallow turquoise edge -> deep river core
    drawPath(riverPath, Color(0xFF21452B).copy(alpha = 0.34f), style = Stroke(width = riverWidth + 58f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(riverPath, Color(0xFFD5BE8A).copy(alpha = 0.88f), style = Stroke(width = riverWidth + 30f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(riverPath, Color(0xFF8BEAF5).copy(alpha = 0.34f), style = Stroke(width = riverWidth + 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(riverPath, brush = atlas.waterBrush, style = Stroke(width = riverWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(riverPath, Color(0xFF0F6B8C).copy(alpha = 0.26f), style = Stroke(width = riverWidth * 0.62f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(riverPath, Color(0xFF07425C).copy(alpha = 0.18f), style = Stroke(width = riverWidth * 0.30f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Animated downstream shimmer dashes + sunlit specular glints
    val flowOffset = (t * 52f) % 130f
    var fy = ((segStart / 130f).toInt() * 130f) + flowOffset
    while (fy < segEnd) {
        val cx = centerXFn(fy)
        val cx2 = centerXFn((fy + 46f).coerceAtMost(yEnd))
        drawLine(Color(0xFFE0FAFF).copy(alpha = 0.42f), Offset(cx - 22f, fy), Offset(cx2 - 17f, fy + 46f), strokeWidth = 4.2f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.34f), Offset(cx + 22f, fy + 16f), Offset(cx2 + 17f, fy + 56f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFF9BF2FF).copy(alpha = 0.26f), Offset(cx - 2f, fy + 32f), Offset(cx2 + 2f, fy + 76f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        val sparkle = (0.25f + 0.65f * sin(t * 4.2f + fy * 0.04f)).coerceIn(0f, 1f)
        if (sparkle > 0.52f) {
            drawCircle(Color.White.copy(alpha = sparkle * 0.72f), radius = 2.8f, center = Offset(cx + sin(fy * 0.03f) * 26f, fy + 24f))
        }
        fy += 130f
    }
}

private fun DrawScope.drawWoodenRiverBridge(cx: Float, cy: Float, halfSpan: Float, bridgeHalfH: Float) {
    val left = cx - halfSpan
    val top = cy - bridgeHalfH
    val w = halfSpan * 2f
    val h = bridgeHalfH * 2f

    // Water wake shimmer & deep drop shadow onto river
    drawRoundRect(Color(0xFFCCF5FF).copy(alpha = 0.26f), Offset(left - 6f, top + h - 2f), Size(w + 12f, 18f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF071D28).copy(alpha = 0.44f), Offset(left + 7f, top + 13f), Size(w, h), CornerRadius(14f, 14f))
    // Outer dark timber frame
    drawRoundRect(Color(0xFF4F2F14), Offset(left, top), Size(w, h), CornerRadius(12f, 12f))
    // Warm sunlit oak plank deck with subtle center highlight gradient
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFB8834E), Color(0xFFA67342), Color(0xFF8C5D32)),
            startY = top + 8f,
            endY = top + h - 8f
        ),
        topLeft = Offset(left + 6f, top + 8f),
        size = Size(w - 12f, h - 16f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Vertical deck planks with top bevel edge
    var px = left + 18f
    while (px < left + w - 12f) {
        drawLine(Color(0xFF5A3518).copy(alpha = 0.76f), Offset(px, top + 9f), Offset(px, top + h - 9f), strokeWidth = 3.2f)
        drawLine(Color(0xFFE0B17A).copy(alpha = 0.34f), Offset(px + 2.4f, top + 10f), Offset(px + 2.4f, top + h - 10f), strokeWidth = 1.4f)
        px += 20f
    }
    // Top & bottom timber guardrails + sunlit top rim + brass-capped posts
    drawRoundRect(Color(0xFF472910), Offset(left - 4f, top - 4f), Size(w + 8f, 14f), CornerRadius(5f, 5f))
    drawLine(Color(0xFFC9945E).copy(alpha = 0.55f), Offset(left, top - 1f), Offset(left + w, top - 1f), strokeWidth = 2f)
    drawRoundRect(Color(0xFF472910), Offset(left - 4f, top + h - 10f), Size(w + 8f, 14f), CornerRadius(5f, 5f))
    drawLine(Color(0xFFC9945E).copy(alpha = 0.45f), Offset(left, top + h - 7f), Offset(left + w, top + h - 7f), strokeWidth = 2f)
    for (postX in listOf(left, left + w * 0.33f, left + w * 0.67f, left + w)) {
        drawCircle(Color(0xFF3A200C), 9.5f, Offset(postX, top + 3f))
        drawCircle(Color(0xFFE6B97A), 6.5f, Offset(postX, top + 2.5f))
        drawCircle(Color(0xFFFFF0C8).copy(alpha = 0.75f), 2.5f, Offset(postX - 1.5f, top + 1f))
        drawCircle(Color(0xFF3A200C), 9.5f, Offset(postX, top + h - 3f))
        drawCircle(Color(0xFFE6B97A), 6.5f, Offset(postX, top + h - 3.5f))
        drawCircle(Color(0xFFFFF0C8).copy(alpha = 0.75f), 2.5f, Offset(postX - 1.5f, top + h - 5f))
    }
}

private fun DrawScope.drawWoodenPierVertical(cx: Float, topY: Float, bottomY: Float, width: Float) {
    val left = cx - width / 2f
    val h = bottomY - topY
    // Soft water reflection ripple around pier pilings + cast shadow
    drawRoundRect(Color(0xFFB8F2FF).copy(alpha = 0.24f), Offset(left - 5f, topY + 6f), Size(width + 10f, h + 4f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF071D28).copy(alpha = 0.42f), Offset(left + 8f, topY + 10f), Size(width, h), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF523216), Offset(left, topY), Size(width, h), CornerRadius(10f, 10f))
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFB8834E), Color(0xFFA87444), Color(0xFF8C5D32)),
            startX = left + 7f,
            endX = left + width - 7f
        ),
        topLeft = Offset(left + 7f, topY + 6f),
        size = Size(width - 14f, h - 12f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    var py = topY + 18f
    while (py < bottomY - 12f) {
        drawLine(Color(0xFF5D3818).copy(alpha = 0.74f), Offset(left + 8f, py), Offset(left + width - 8f, py), strokeWidth = 3f)
        drawLine(Color(0xFFE0B17A).copy(alpha = 0.34f), Offset(left + 9f, py + 2.2f), Offset(left + width - 9f, py + 2.2f), strokeWidth = 1.3f)
        py += 18f
    }
    // Wooden mooring bollards with sunlit brass/wood top highlight
    for (by in listOf(topY + 16f, (topY + bottomY) / 2f, bottomY - 16f)) {
        drawCircle(Color(0xFF3E220D), 9.5f, Offset(left + 6f, by))
        drawCircle(Color(0xFFE2B376), 5.6f, Offset(left + 6f, by))
        drawCircle(Color(0xFFFFF2CF).copy(alpha = 0.7f), 2.1f, Offset(left + 4.5f, by - 1.5f))
        drawCircle(Color(0xFF3E220D), 9.5f, Offset(left + width - 6f, by))
        drawCircle(Color(0xFFE2B376), 5.6f, Offset(left + width - 6f, by))
        drawCircle(Color(0xFFFFF2CF).copy(alpha = 0.7f), 2.1f, Offset(left + width - 7.5f, by - 1.5f))
    }
}

private fun DrawScope.drawContinentLake(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    shoreColor: Color,
    tintColor: Color,
    t: Float,
    atlas: GameSpriteAtlas,
    isFrozen: Boolean = false
) {
    // Soft feathered outer shoreline + damp inner sand rim
    drawOval(shoreColor.copy(alpha = 0.42f), Offset(cx - rx - 40f, cy - ry - 36f), Size((rx + 40f) * 2f, (ry + 36f) * 2f))
    drawOval(shoreColor, Offset(cx - rx - 20f, cy - ry - 18f), Size((rx + 20f) * 2f, (ry + 18f) * 2f))
    // Hand-painted lake water + depth gradient + animated shoreline foam
    drawOval(brush = atlas.waterBrush, topLeft = Offset(cx - rx, cy - ry), size = Size(rx * 2f, ry * 2f))
    drawOval(color = tintColor, topLeft = Offset(cx - rx, cy - ry), size = Size(rx * 2f, ry * 2f))
    if (!isFrozen) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF07364F).copy(alpha = 0.34f), Color(0xFF106C8A).copy(alpha = 0.08f), Color(0xFF8BF3FF).copy(alpha = 0.20f)),
                center = Offset(cx, cy),
                radius = maxOf(rx, ry)
            ),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        // Soft sunlit caustic sheen rings drifting slowly across water surface
        val causticShift = sin(t * 1.1f + cx * 0.01f) * 14f
        drawOval(
            color = Color(0xFFB2F7FF).copy(alpha = 0.14f),
            topLeft = Offset(cx - rx * 0.56f + causticShift, cy - ry * 0.46f),
            size = Size(rx * 1.1f, ry * 0.82f),
            style = Stroke(width = 3.5f)
        )
        val foamA = 0.30f + 0.16f * sin(t * 2.0f + cx * 0.01f)
        drawOval(
            color = Color(0xFFE0F7FA).copy(alpha = foamA),
            topLeft = Offset(cx - rx + 6f, cy - ry + 6f),
            size = Size((rx - 6f) * 2f, (ry - 6f) * 2f),
            style = Stroke(width = 4.5f)
        )
    }

    if (isFrozen) {
        // Gleaming glacial ice specular sheen + crystalline fracture highlights
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent, Color(0xFFB3E5FC).copy(alpha = 0.24f)),
                start = Offset(cx - rx * 0.7f, cy - ry * 0.7f),
                end = Offset(cx + rx * 0.7f, cy + ry * 0.7f)
            ),
            topLeft = Offset(cx - rx * 0.85f, cy - ry * 0.85f),
            size = Size(rx * 1.7f, ry * 1.7f)
        )
        drawLine(Color.White.copy(alpha = 0.70f), Offset(cx - rx * 0.55f, cy - ry * 0.25f), Offset(cx + rx * 0.42f, cy + ry * 0.35f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.54f), Offset(cx - rx * 0.15f, cy + ry * 0.42f), Offset(cx + rx * 0.52f, cy - ry * 0.30f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    } else {
        val r1 = 24f + ((t * 18f) % 44f)
        val a1 = (1f - ((t * 18f) % 44f) / 44f) * 0.55f
        drawCircle(Color.White.copy(alpha = a1), radius = r1, center = Offset(cx - rx * 0.2f, cy - ry * 0.15f), style = Stroke(3f))
        // 3 twinkling water diamond sparkles
        for (i in 0..2) {
            val sp = (0.2f + 0.7f * sin(t * 3.2f + i * 2.1f + cx * 0.01f)).coerceIn(0f, 1f)
            val sx = cx + (i - 1) * rx * 0.42f
            val sy = cy + (if (i == 1) -ry * 0.25f else ry * 0.22f)
            drawCircle(Color.White.copy(alpha = sp * 0.70f), radius = 2.4f + sp * 1.6f, center = Offset(sx, sy))
        }
    }
}

/**
 * Adds culled architectural landmarks, windmills, watchtowers, mine entrances, ruins monuments,
 * glowing street lanterns, berry bushes, wagons, and chests across ALL regions (West, North, South & East).
 */
fun addExpandedContinentProps(
    depthQueue: MutableList<Pair<Float, DrawScope.() -> Unit>>,
    visibleLamps: MutableList<LitLampLight>,
    isNight: Boolean,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas,
    cullMinX: Float,
    cullMaxX: Float,
    cullMinY: Float,
    cullMaxY: Float
) {
    fun vis(x: Float, y: Float) = x in cullMinX..cullMaxX && y in cullMinY..cullMaxY

    // 1. ALL 3 DISTINCT RAID CANDI ALTARS (Tier I Crystal, Tier II Kawah Naga, Tier III Abyssal)
    for (arena in WorldBounds.raidArenas) {
        if (!vis(arena.altarX, arena.altarY)) continue
        val ax = arena.altarX
        val ay = arena.altarY + 34f
        val glowCol = Color(arena.primaryHex)
        depthQueue.add(ay to {
            drawBuildingFoundation(ax, ay - 16f, width = 148f, height = 46f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowCol.copy(alpha = 0.35f + 0.20f * sin(t * 3.5f + arena.tier)), Color.Transparent),
                    center = Offset(ax, ay - 52f),
                    radius = 96f
                ),
                radius = 96f,
                center = Offset(ax, ay - 52f)
            )
            drawSprite(atlas.candiAltar, cx = ax, bottomY = ay, targetHeight = 148f)
            drawContext.canvas.nativeCanvas.drawText(arena.altarLabel, ax, ay + 24f, labelPaint)
        })
    }

    // 2. NEW NORTH EXPANSION LANDMARKS (Bukit Kincir Utara & Tambang Emas Purba)
    val windmills = listOf(
        Offset(3620f, 1740f),
        Offset(4860f, 1720f),
        Offset(2440f, 4660f)
    )
    for (p in windmills) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawBuildingFoundation(p.x, p.y - 16f, width = 104f, height = 36f)
            val wmFrame = atlas.windmillFrames[((t * 8f + p.x * 0.01f).toInt()) and 7]
            drawSprite(wmFrame, cx = p.x, bottomY = p.y, targetHeight = 152f)
        })
    }

    // Northern Gold Mine Entrances + Tool Crates
    val mineEntrances = listOf(
        Offset(4480f, 340f),
        Offset(3960f, 390f),
        Offset(9560f, 2740f),
        Offset(12240f, 5240f)
    )
    for (p in mineEntrances) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawBuildingFoundation(p.x, p.y - 16f, width = 148f, height = 48f)
            drawSprite(atlas.mineEntrance, cx = p.x, bottomY = p.y, targetHeight = 152f)
        })
    }

    // 3. WATCHTOWERS & FRONTIER MONUMENTS (West, North, East & South)
    val watchtowers = listOf(
        Offset(1560f, 3060f),   // Taman Sakura West Bridge Guard Tower
        Offset(1520f, 1100f),   // Hutan Pinus North Bridge Tower
        Offset(6650f, 3060f),   // Rimba Goblin Outpost
        Offset(7920f, 3040f),   // Sungai Zamrud North Bridge Tower
        Offset(7940f, 5440f),   // Sungai Zamrud Central Bridge Tower
        Offset(11820f, 5480f),  // Ngarai Obsidian Watchtower
        Offset(11260f, 1120f)   // Gletser Utara Outpost
    )
    for (p in watchtowers) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawBuildingFoundation(p.x, p.y - 14f, width = 94f, height = 34f)
            val wtFrame = atlas.watchtowerFrames[((t * 7f + p.y * 0.01f).toInt()) and 7]
            drawSprite(wtFrame, cx = p.x, bottomY = p.y, targetHeight = 144f)
        })
    }

    val monuments = listOf(
        Offset(2380f, 3220f),   // Taman Sakura Centerpiece Monument
        Offset(4880f, 6680f),   // Reruntuhan Golem East Shrine
        Offset(1620f, 6680f),   // Reruntuhan Golem West Shrine
        Offset(8820f, 8240f),   // Rawa Aether Sunken Obelisk
        Offset(11980f, 3860f)   // Frostpeak Monument
    )
    for (p in monuments) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawBuildingFoundation(p.x, p.y - 14f, width = 88f, height = 30f)
            drawSprite(atlas.structMonument, cx = p.x, bottomY = p.y, targetHeight = 124f)
        })
    }

    // 4. ROAD SIGNPOSTS, CARAVAN WAGONS & TREASURE CHESTS
    val wagons = listOf(
        Offset(2840f, 3120f), Offset(4620f, 1940f), Offset(9460f, 5480f), Offset(4920f, 8240f)
    )
    for (p in wagons) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawGroundedShadow(p.x, p.y - 6f, 118f, 34f, alpha = 0.38f)
            drawSprite(atlas.propWagon, cx = p.x, bottomY = p.y, targetHeight = 104f)
        })
    }

    // Biome-themed Street Lamps across ALL continent regions (0=Wood, 1=Stone, 2=Royal, 3=Crystal)
    val continentLamps = listOf(
        // 1. Taman Sakura Barat & Sungai Barat Bridge (Wood & Royal)
        Triple(2980f, 3130f, 0), Triple(2640f, 3130f, 0), Triple(2380f, 3520f, 0),
        Triple(2140f, 3130f, 2), Triple(1880f, 3125f, 2), Triple(1640f, 3125f, 0),
        Triple(2380f, 4380f, 0), Triple(2380f, 5220f, 0),
        // 2. Hutan Purba Barat & Jalur Barat (Wood)
        Triple(1120f, 3180f, 0), Triple(860f, 2480f, 0), Triple(860f, 3260f, 0),
        Triple(860f, 4080f, 0), Triple(860f, 4920f, 0), Triple(1420f, 5600f, 0),
        Triple(1420f, 6480f, 0), Triple(1420f, 7280f, 0),
        // 3. Hutan Pinus Utara (Wood & Stone)
        Triple(860f, 1340f, 0), Triple(1380f, 1240f, 0), Triple(1860f, 1165f, 1),
        Triple(2460f, 1240f, 0), Triple(3120f, 1320f, 0),
        // 4. Bukit Kincir Utara & Telaga Embun (Wood & Royal)
        Triple(3960f, 2180f, 2), Triple(4480f, 2180f, 2), Triple(4040f, 1780f, 0),
        Triple(4400f, 1780f, 0), Triple(4120f, 1620f, 2), Triple(4320f, 1620f, 2),
        // 5. Padang Bunga Selatan & Reruntuhan Golem (Wood & Stone)
        Triple(4380f, 4420f, 0), Triple(4380f, 5120f, 0), Triple(4380f, 5840f, 1),
        Triple(4860f, 6460f, 1), Triple(4460f, 6860f, 1), Triple(4380f, 7560f, 0),
        // 6. Rimba Goblin (Hutan Timur Tengah) & Hutan Kabut Kuno (Wood & Stone)
        Triple(5580f, 3180f, 0), Triple(6180f, 3180f, 0), Triple(6650f, 3420f, 0),
        Triple(7280f, 3220f, 0), Triple(6650f, 4280f, 0),
        Triple(5460f, 5540f, 0), Triple(6280f, 5540f, 0), Triple(6650f, 5820f, 0),
        Triple(7280f, 5540f, 0), Triple(6650f, 6880f, 1),
        // 7. Northern Alpine Highway, Tambang Emas Purba & Gletser / Puncak Salju Abadi (Stone & Crystal)
        Triple(4360f, 1165f, 1), Triple(4640f, 760f, 1), Triple(5680f, 1165f, 1),
        Triple(6480f, 1165f, 1), Triple(8000f, 1165f, 3), Triple(8260f, 1165f, 3),
        Triple(10200f, 1220f, 3), Triple(11520f, 1180f, 3), Triple(12650f, 1420f, 3),
        Triple(11960f, 2480f, 3), Triple(11960f, 3560f, 3), Triple(12480f, 4120f, 3),
        // 8. Sungai Zamrud Bridges, Dataran Kristal & Altar Raid I (Royal & Crystal)
        Triple(6380f, 3120f, 2), Triple(7980f, 3115f, 2), Triple(8260f, 3115f, 2),
        Triple(9080f, 3860f, 3), Triple(9080f, 4120f, 3), Triple(9260f, 4340f, 3),
        Triple(9860f, 3920f, 3),
        // 9. Sabana Oasis Surya, Ngarai Obsidian & Kawah Naga (Wood, Stone & Crystal)
        Triple(7980f, 5525f, 1), Triple(8260f, 5525f, 1), Triple(9120f, 5560f, 0),
        Triple(9520f, 5560f, 0), Triple(9920f, 5580f, 0), Triple(10780f, 5560f, 1),
        Triple(11620f, 5480f, 1), Triple(12240f, 5620f, 1), Triple(12280f, 6360f, 3),
        Triple(11980f, 7420f, 3), Triple(11520f, 8240f, 3),
        // 10. Rawa Aether (Crystal & Stone)
        Triple(7680f, 7000f, 1), Triple(8480f, 7000f, 3), Triple(8820f, 7820f, 3),
        Triple(8820f, 8380f, 3), Triple(9620f, 8350f, 3),
        // 11. Pantai Teluk Senja Barat (Sepanjang Pesisir Pasir & Dermaga Barat — Wood & Royal)
        Triple(680f, 8240f, 0), Triple(1080f, 8280f, 0), Triple(1420f, 7960f, 0),
        Triple(1420f, 8480f, 2), Triple(1880f, 8340f, 0), Triple(2480f, 8360f, 0),
        Triple(3120f, 8360f, 0), Triple(1355f, 8920f, 2), Triple(1485f, 8920f, 2),
        // 12. Pantai Zamrud (Sepanjang Pesisir Pasir Emas, Promenade & Dermaga Laut — Wood & Royal)
        Triple(3780f, 8340f, 0), Triple(4380f, 8340f, 0), Triple(5040f, 7960f, 2),
        Triple(5040f, 8420f, 2), Triple(5640f, 8350f, 0), Triple(6280f, 8350f, 0),
        Triple(6920f, 8350f, 0), Triple(4970f, 8930f, 2), Triple(5110f, 8930f, 2)
    )
    for ((lx, ly, style) in continentLamps) {
        if (!vis(lx, ly)) continue
        if (isNight) visibleLamps.add(LitLampLight(lx, ly, style))
        depthQueue.add(ly to {
            drawGroundedShadow(lx, ly - 4f, 34f, 11f, alpha = 0.28f)
            drawSprite(atlas.lampBitmap(style, lit = isNight), cx = lx, bottomY = ly, targetHeight = 92f)
        })
    }

    val bushes = listOf(
        Offset(2740f, 3360f), Offset(2180f, 3380f), Offset(3760f, 1980f), Offset(4680f, 1980f),
        Offset(3880f, 4280f), Offset(4660f, 4460f), Offset(9340f, 5860f), Offset(9980f, 5880f)
    )
    for (p in bushes) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawGroundedShadow(p.x, p.y - 4f, 54f, 16f, alpha = 0.32f)
            drawSprite(atlas.propBerryBush, cx = p.x, bottomY = p.y, targetHeight = 56f)
        })
    }
}

/**
 * Biome-localized atmospheric particles rendered only inside the active camera viewport:
 * - Pink Sakura Petals in Taman Sakura Barat
 * - Drifting Snowflakes in Gletser Utara & Puncak Salju Abadi
 * - Rising Fiery Embers in Ngarai Obsidian & Kawah Naga Agung
 * - Arcane Crystal/Aether Motes in Dataran Kristal & Rawa Aether
 * - Warm Golden Fireflies across Forests, Bukit Kincir Utara & Starter Valley
 */
fun DrawScope.drawLocalizedAtmosphere(
    t: Float,
    camX: Float,
    camY: Float,
    visibleW: Float,
    visibleH: Float
) {
    val cx = camX + visibleW / 2f
    val cy = camY + visibleH / 2f

    val isSnow = (cy < 2400f && cx >= 7600f) || (cx >= 11060f && cy < 4960f)
    val isVolcanic = (cx >= 10520f && cy >= 4840f)
    val isSakura = (cx in 1720f..3320f && cy in 2360f..4480f)
    val isCrystal = (cx in 8040f..11100f && cy in 2360f..4820f) || (cx in 7040f..10600f && cy >= 7000f)

    // Subtle localized biome atmospheric haze so each region has distinct mood & depth
    val biomeMistColor = when {
        isSnow -> Color(0xFFD6F3FF).copy(alpha = 0.08f)
        isVolcanic -> Color(0xFFFF5722).copy(alpha = 0.08f)
        isSakura -> Color(0xFFFFB6D5).copy(alpha = 0.07f)
        isCrystal -> Color(0xFF8C7BFF).copy(alpha = 0.07f)
        else -> null
    }
    if (biomeMistColor != null) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, biomeMistColor),
                center = Offset(cx, cy),
                radius = maxOf(visibleW, visibleH) * 0.68f
            ),
            topLeft = Offset(camX, camY),
            size = Size(visibleW, visibleH)
        )
    }

    val count = if (isSnow || isSakura) 26 else 20
    for (i in 0 until count) {
        val seedX = ((i * 397 + 131) % 1000) / 1000f
        val seedY = ((i * 673 + 257) % 1000) / 1000f

        when {
            isSnow -> {
                val px = camX + ((seedX * visibleW + t * (28f + (i % 4) * 8f) + sin(t * 1.4f + i) * 24f) % visibleW + visibleW) % visibleW
                val py = camY + ((seedY * visibleH + t * (46f + (i % 3) * 14f)) % visibleH + visibleH) % visibleH
                val r = 2.4f + (i % 3) * 1.1f
                drawCircle(Color(0xFFB3E5FC).copy(alpha = 0.30f), radius = r * 2.1f, center = Offset(px, py))
                drawCircle(Color.White.copy(alpha = 0.82f), radius = r, center = Offset(px, py))
            }
            isSakura -> {
                val px = camX + ((seedX * visibleW + t * (24f + (i % 3) * 8f) + sin(t * 1.8f + i) * 28f) % visibleW + visibleW) % visibleW
                val py = camY + ((seedY * visibleH + t * (28f + (i % 4) * 7f)) % visibleH + visibleH) % visibleH
                val flutter = sin(t * 3.4f + i * 1.7f)
                val petalCol = if (i % 2 == 0) Color(0xFFFF9EC4) else Color(0xFFFFD6E9)
                val pw = 8.5f
                val ph = (3.0f + abs(flutter) * 3.2f)
                drawOval(Color(0xFFFF6CA8).copy(alpha = 0.22f), Offset(px - 2f, py + 2f), Size(pw + 2f, ph + 1f))
                drawOval(petalCol.copy(alpha = 0.88f), Offset(px, py), Size(pw, ph))
                drawCircle(Color.White.copy(alpha = 0.65f), radius = 1.6f, center = Offset(px + pw * 0.35f, py + ph * 0.35f))
            }
            isVolcanic -> {
                val px = camX + ((seedX * visibleW + sin(t * 2.2f + i) * 24f) % visibleW + visibleW) % visibleW
                val py = camY + ((seedY * visibleH - t * (38f + (i % 4) * 10f)) % visibleH + visibleH) % visibleH
                val glow = 0.45f + 0.45f * sin(t * 5f + i)
                val r = 2.8f + (i % 2) * 1.3f
                drawCircle(Color(0xFFFF3D00).copy(alpha = glow * 0.34f), radius = r * 2.6f, center = Offset(px, py))
                drawCircle(Color(0xFFFF7043).copy(alpha = glow * 0.90f), radius = r, center = Offset(px, py))
                drawCircle(Color(0xFFFFF59D).copy(alpha = glow * 0.85f), radius = r * 0.45f, center = Offset(px, py))
            }
            isCrystal -> {
                val px = camX + ((seedX * visibleW + sin(t * 1.2f + i) * 22f) % visibleW + visibleW) % visibleW
                val py = camY + ((seedY * visibleH - t * 18f) % visibleH + visibleH) % visibleH
                val glow = 0.35f + 0.50f * sin(t * 3.8f + i)
                val col = if (i % 2 == 0) Color(0xFF64E3FF) else Color(0xFFC792FF)
                val s = 4.2f + (i % 2) * 1.4f
                drawCircle(col.copy(alpha = glow * 0.30f), radius = s * 2.2f, center = Offset(px, py))
                drawLine(col.copy(alpha = glow), Offset(px - s, py), Offset(px + s, py), strokeWidth = 1.8f, cap = StrokeCap.Round)
                drawLine(col.copy(alpha = glow), Offset(px, py - s), Offset(px, py + s), strokeWidth = 1.8f, cap = StrokeCap.Round)
                drawCircle(Color.White.copy(alpha = glow * 0.88f), radius = 1.6f, center = Offset(px, py))
            }
            else -> {
                val px = camX + ((seedX * visibleW + sin(t * 0.9f + i * 1.3f) * 32f) % visibleW + visibleW) % visibleW
                val py = camY + ((seedY * visibleH + cos(t * 1.1f + i * 0.8f) * 24f) % visibleH + visibleH) % visibleH
                val pulse = 0.25f + 0.55f * (0.5f + 0.5f * sin(t * 3.2f + i))
                drawCircle(Color(0xFFFFEA70).copy(alpha = pulse * 0.28f), radius = 8.5f, center = Offset(px, py))
                drawCircle(Color(0xFFFFF5B8).copy(alpha = pulse * 0.92f), radius = 2.8f, center = Offset(px, py))
            }
        }
    }
}
