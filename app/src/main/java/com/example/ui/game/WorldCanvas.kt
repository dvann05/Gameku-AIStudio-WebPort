package com.example.ui.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.BossRaidSession
import com.example.data.FarmPlotState
import com.example.data.ChristmasEvent
import com.example.data.ChristmasPropCoord
import com.example.data.GameCatalog
import com.example.data.NpcDef
import com.example.data.PartyMemberInfo
import com.example.data.PlacedPasturePen
import com.example.game.AnimalFacing
import com.example.game.AnimalWorldPos
import com.example.game.EstateBounds
import com.example.game.GameWorldUiState
import com.example.game.HeroActionKind
import com.example.game.HouseInteriorBounds
import com.example.game.MiningCaveBounds
import com.example.game.NearbyTarget
import com.example.game.ResourceNode
import com.example.game.ResourceNodeKind
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class LitLampLight(
    val worldX: Float,
    val worldY: Float,
    val style: Int // 0=Wood, 1=Stone, 2=Royal, 3=Crystal
)

@Composable
fun WorldCanvas(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    selectedRemotePlayerUid: String? = null,
    onTapPenRoof: (String) -> Unit = {},
    onTapPlayer: (PartyMemberInfo) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val latestState by rememberUpdatedState(state)
    val latestTeammates by rememberUpdatedState(partyTeammates)
    val latestOnTapPenRoof by rememberUpdatedState(onTapPenRoof)
    val latestOnTapPlayer by rememberUpdatedState(onTapPlayer)
    val atlas = rememberGameSpriteAtlas()
    val remoteVisuals = remember { HashMap<String, RemotePlayerVisualState>() }
    val lastRemoteAnimTime = remember { floatArrayOf(-1f) }
    val visibleLamps = remember { ArrayList<LitLampLight>(64) }
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFF7F2E4")
            textAlign = Paint.Align.CENTER
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(210, 12, 22, 16))
        }
    }
    val subPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFF2C14E")
            textAlign = Paint.Align.CENTER
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(3f, 0f, 1.5f, android.graphics.Color.argb(220, 10, 18, 12))
        }
    }
    val popupPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, android.graphics.Color.argb(230, 8, 14, 10))
        }
    }

    val depthQueue = remember { ArrayList<Pair<Float, DrawScope.() -> Unit>>(96) }
    val ambientBirds = remember { createAmbientBirds() }
    val lastBirdTime = remember { floatArrayOf(0f) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val st = latestState
                    val viewW = size.width.toFloat()
                    val viewH = size.height.toFloat()
                    val zoom = (minOf(viewW / 980f, viewH / 540f)).coerceIn(0.85f, 1.45f)
                    val visibleW = viewW / zoom
                    val visibleH = viewH / zoom
                    val camX = st.playerX - visibleW / 2f
                    val camY = st.playerY - visibleH / 2f
                    val wx = tapOffset.x / zoom + camX
                    val wy = tapOffset.y / zoom + camY

                    // 1. Tap another online player to open Player Interaction Card
                    val tappedMate = latestTeammates.minByOrNull { mate ->
                        val vis = remoteVisuals[mate.uid]
                        val rx = vis?.renderX ?: mate.posX
                        val ry = (vis?.renderY ?: mate.posY) - 26f
                        WorldLayout.distance(wx, wy, rx, ry)
                    }
                    if (tappedMate != null) {
                        val vis = remoteVisuals[tappedMate.uid]
                        val rx = vis?.renderX ?: tappedMate.posX
                        val ry = (vis?.renderY ?: tappedMate.posY) - 26f
                        if (WorldLayout.distance(wx, wy, rx, ry) <= 68f) {
                            latestOnTapPlayer(tappedMate)
                            return@detectTapGestures
                        }
                    }

                    // 2. Tap pasture pen roof badge inside Wilayahku to harvest
                    if (!st.inEstate || st.save.pasturePens.isEmpty()) return@detectTapGestures
                    for (pen in st.save.pasturePens) {
                        val (rx, ry) = EstateBounds.penRoofBadgePos(pen)
                        val (bx, by) = EstateBounds.penBuildingPos(pen)
                        val h = EstateBounds.penBuildingHeight(pen.penType)
                        val hitBadge = WorldLayout.distance(wx, wy, rx, ry) <= 72f
                        val hitRoof = kotlin.math.abs(wx - bx) <= 74f && wy in (by - h - 10f)..(by - 20f)
                        if (hitBadge || hitRoof) {
                            latestOnTapPenRoof(pen.penId)
                            break
                        }
                    }
                }
            }
    ) {
        val viewW = size.width
        val viewH = size.height
        val zoom = (minOf(viewW / 980f, viewH / 540f)).coerceIn(0.85f, 1.45f)

        val visibleW = viewW / zoom
        val visibleH = viewH / zoom
        val houseLv = state.save.houseLevel.toInt()
        val mapW = when {
            state.inHouseInterior -> HouseInteriorBounds.WIDTH
            state.inMiningCave -> MiningCaveBounds.WIDTH
            state.inEstate -> EstateBounds.widthForHouseLevel(houseLv)
            else -> WorldBounds.WIDTH
        }
        val mapH = when {
            state.inHouseInterior -> HouseInteriorBounds.HEIGHT
            state.inMiningCave -> MiningCaveBounds.HEIGHT
            state.inEstate -> EstateBounds.heightForHouseLevel(houseLv)
            else -> WorldBounds.HEIGHT
        }
        // Camera locked directly to player center (unclamped so outer unexplored land/ocean + clouds show at map edges!)
        val camX = state.playerX - visibleW / 2f
        val camY = state.playerY - visibleH / 2f
        val shakeMag = if (state.screenShakeTimer > 0f) state.screenShakeIntensity * (state.screenShakeTimer / 0.22f).coerceIn(0f, 1f) else 0f
        val shakeX = if (shakeMag > 0.1f) sin(state.worldTime * 88f) * shakeMag else 0f
        val shakeY = if (shakeMag > 0.1f) cos(state.worldTime * 73f) * shakeMag * 0.8f else 0f

        withTransform({
            scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
            translate(left = -camX + shakeX, top = -camY + shakeY)
        }) {
            val t = state.worldTime
            val nowMs = System.currentTimeMillis()

            if (state.inHouseInterior) {
                // === DALAM RUMAH (DEDICATED HOUSE INTERIOR + 80x80 GRID FURNITURE PLACEMENT) ===
                drawRect(
                    color = Color(0xFF1A120C),
                    topLeft = Offset(camX - 200f, camY - 200f),
                    size = Size(visibleW + 400f, visibleH + 400f)
                )
                drawImage(
                    image = atlas.getHouseInteriorBg(),
                    dstOffset = IntOffset(0, 0),
                    dstSize = IntSize(HouseInteriorBounds.WIDTH.toInt(), HouseInteriorBounds.HEIGHT.toInt())
                )
                // Warm, bright indoor ceiling & chandelier ambient glow (always bright day or night)
                val lampWarmth = 0.15f + 0.03f * sin(t * 2.2f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFF4CC).copy(alpha = lampWarmth),
                            Color(0xFFFFE09A).copy(alpha = lampWarmth * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(HouseInteriorBounds.WIDTH * 0.5f, HouseInteriorBounds.HEIGHT * 0.45f),
                        radius = HouseInteriorBounds.WIDTH * 0.55f
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(HouseInteriorBounds.WIDTH, HouseInteriorBounds.HEIGHT)
                )
                // Soft diagonal sunlit window shafts & cozy hearth glow for placed fireplaces/stoves
                for (winX in listOf(380f, 800f, 1220f)) {
                    val beam = Path().apply {
                        moveTo(winX - 42f, 130f)
                        lineTo(winX + 42f, 130f)
                        lineTo(winX + 120f, 470f)
                        lineTo(winX - 10f, 470f)
                        close()
                    }
                    drawPath(
                        path = beam,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFF8DC).copy(alpha = 0.15f), Color(0xFFFFE8A6).copy(alpha = 0.04f), Color.Transparent),
                            startY = 130f,
                            endY = 470f
                        )
                    )
                }
                for (f in state.houseFurniture) {
                    if (f.itemId == "furn_fireplace" || f.itemId == "furn_stove") {
                        val hearthFlick = 0.88f + 0.12f * sin(t * 7.5f + f.x * 0.05f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFAB40).copy(alpha = 0.28f * hearthFlick),
                                    Color(0xFFFF7043).copy(alpha = 0.10f * hearthFlick),
                                    Color.Transparent
                                ),
                                center = Offset(f.x, f.y + 18f),
                                radius = 155f
                            ),
                            radius = 155f,
                            center = Offset(f.x, f.y + 18f)
                        )
                    }
                }
                // Subtle sunlit indoor dust motes
                for (mIdx in 0..11) {
                    val mx = 220f + ((mIdx * 173f + t * 8f) % 1160f)
                    val my = 200f + ((mIdx * 97f + sin(t * 1.1f + mIdx) * 18f) % 520f)
                    val ma = (0.18f + 0.22f * sin(t * 2.4f + mIdx * 1.6f)).coerceIn(0f, 1f)
                    drawCircle(Color(0xFFFFF5CC).copy(alpha = ma), 2.4f, Offset(mx, my))
                }
                // Crisp golden exit door indicator on the doormat inside the house
                val doorPulse = 0.55f + 0.30f * sin(t * 3.2f)
                drawRoundRect(
                    color = Color(0xFF1A120C).copy(alpha = 0.72f),
                    topLeft = Offset(HouseInteriorBounds.EXIT_DOOR_X - 64f, HouseInteriorBounds.EXIT_DOOR_Y + 26f),
                    size = Size(128f, 26f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color(0xFFF2C14E).copy(alpha = doorPulse),
                    topLeft = Offset(HouseInteriorBounds.EXIT_DOOR_X - 64f, HouseInteriorBounds.EXIT_DOOR_Y + 26f),
                    size = Size(128f, 26f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 2f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    "← Pintu Keluar",
                    HouseInteriorBounds.EXIT_DOOR_X,
                    HouseInteriorBounds.EXIT_DOOR_Y + 45f,
                    labelPaint
                )

                // 1. Flat Floor Rugs (walkable & drawn underneath furniture & player!)
                for (f in state.houseFurniture) {
                    if (f.itemId != "furn_rug") continue
                    val bmp = atlas.getFurnitureSprite(f.itemId, f.rotation) ?: continue
                    val th = HouseInteriorBounds.furnitureTargetHeight(f.itemId)
                    drawSprite(bitmap = bmp, cx = f.x, bottomY = f.y + th * 0.50f, targetHeight = th)
                }

                // 2. Farming-Style 80x80 Snap-to-Grid Overlay & Ghost Preview when holding Furniture!
                val placeFurn = state.nearbyTarget as? NearbyTarget.PlaceHouseFurniture
                if (placeFurn != null) {
                    val gs = HouseInteriorBounds.GRID_SIZE
                    val half = gs / 2f
                    val gx = placeFurn.worldX
                    val gy = placeFurn.worldY
                    for (dc in -3..3) {
                        for (dr in -2..2) {
                            val cellCx = gx + dc * gs
                            val cellCy = gy + dr * gs
                            if (cellCx < 35f || cellCx > 1565f || cellCy < 225f || cellCy > 865f) continue
                            val isCenter = dc == 0 && dr == 0
                            drawRect(
                                color = if (isCenter) {
                                    (if (placeFurn.canPlace) Color(0xFF3CCB7F) else Color(0xFFFF5252)).copy(alpha = 0.28f)
                                } else {
                                    Color(0xFFFFF8E1).copy(alpha = 0.08f)
                                },
                                topLeft = Offset(cellCx - half, cellCy - half),
                                size = Size(gs, gs)
                            )
                            drawRect(
                                color = if (isCenter) {
                                    (if (placeFurn.canPlace) Color(0xFF3CCB7F) else Color(0xFFFF5252)).copy(alpha = 0.92f)
                                } else {
                                    Color(0xFFFFE082).copy(alpha = 0.26f)
                                },
                                topLeft = Offset(cellCx - half, cellCy - half),
                                size = Size(gs, gs),
                                style = Stroke(width = if (isCenter) 3.2f else 1.2f)
                            )
                        }
                    }
                    val previewBmp = atlas.getFurnitureSprite(placeFurn.itemId, placeFurn.rotation)
                    if (previewBmp != null) {
                        val th = HouseInteriorBounds.furnitureTargetHeight(placeFurn.itemId)
                        val tint = (if (placeFurn.canPlace) Color(0xFF3CCB7F) else Color(0xFFFF5252)).copy(alpha = 0.28f)
                        if (placeFurn.itemId != "furn_rug") {
                            drawGroundedShadow(gx, gy + 36f, th * 0.72f, 20f, alpha = 0.34f)
                        }
                        drawSprite(
                            bitmap = previewBmp,
                            cx = gx,
                            bottomY = if (placeFurn.itemId == "furn_rug") gy + th * 0.50f else gy + 42f,
                            targetHeight = th,
                            alpha = 0.80f,
                            tintOverlay = tint
                        )
                    }
                } else {
                    // Highlight ring on targeted furniture or exit door
                    state.nearbyTarget?.let { drawTargetRing(it, t) }
                }

                // 3. Y-Depth Sorted Standing Furniture, Grounded House NPC (Luna), & Player Character
                depthQueue.clear()
                for (f in state.houseFurniture) {
                    if (f.itemId == "furn_rug") continue
                    val bmp = atlas.getFurnitureSprite(f.itemId, f.rotation) ?: continue
                    val th = HouseInteriorBounds.furnitureTargetHeight(f.itemId)
                    depthQueue.add((f.y + 34f) to {
                        // Firm floor contact shadow & grounded bottom anchor (zero floating!)
                        drawGroundedShadow(f.x, f.y + 36f, th * 0.72f, 20f, alpha = 0.44f)
                        drawSprite(bitmap = bmp, cx = f.x, bottomY = f.y + 42f, targetHeight = th)
                    })
                }

                // Dedicated Indoor House NPC (Luna) — strictly grounded on the wooden floor / seat!
                val houseNpc = state.houseNpc
                val npcSprites = atlas.getHouseNpcSprites()
                val npcSheet = when {
                    houseNpc.isMoving -> npcSprites.walk
                    houseNpc.activity == com.example.game.HouseNpcActivity.MOPPING -> npcSprites.mop
                    houseNpc.activity == com.example.game.HouseNpcActivity.COOKING -> npcSprites.cook
                    houseNpc.activity == com.example.game.HouseNpcActivity.SITTING -> npcSprites.sit
                    else -> npcSprites.dance
                }
                val npcFrames = when (houseNpc.facing) {
                    AnimalFacing.UP -> npcSheet.up
                    AnimalFacing.LEFT -> npcSheet.left
                    AnimalFacing.RIGHT -> npcSheet.right
                    AnimalFacing.DOWN -> npcSheet.down
                }
                val npcFps = when {
                    houseNpc.isMoving -> 7.5f
                    houseNpc.activity == com.example.game.HouseNpcActivity.SITTING -> 3.0f
                    else -> 6.0f
                }
                val npcFrameIdx = ((houseNpc.animTime * npcFps).toInt() % npcFrames.size.coerceAtLeast(1))
                    .coerceIn(0, npcFrames.lastIndex.coerceAtLeast(0))
                val npcBmp = npcFrames[npcFrameIdx]
                val seatedFurn = if (!houseNpc.isMoving && houseNpc.activity == com.example.game.HouseNpcActivity.SITTING) {
                    state.houseFurniture.firstOrNull { it.furnitureId == houseNpc.targetFurnitureId }
                } else null
                val npcDepthY = if (seatedFurn != null) seatedFurn.y + 36f else houseNpc.y + 24f
                depthQueue.add(npcDepthY to {
                    val drawX = seatedFurn?.x ?: houseNpc.x
                    val drawBottomY = if (seatedFurn != null) seatedFurn.y + 35f else houseNpc.y + 25f
                    val drawH = if (seatedFurn != null) 108f else 112f
                    if (seatedFurn == null) {
                        // Grounded shoe contact shadow directly on the wooden floor
                        drawGroundedShadow(drawX, drawBottomY - 3f, 46f, 14f, alpha = 0.44f)
                    }
                    drawSprite(
                        bitmap = npcBmp,
                        cx = drawX,
                        bottomY = drawBottomY,
                        targetHeight = drawH
                    )
                    // Nameplate & current activity pill above Luna's head
                    val tagY = drawBottomY - drawH - 12f
                    drawRoundRect(
                        color = Color(0xFF1A120C).copy(alpha = 0.72f),
                        topLeft = Offset(drawX - 56f, tagY - 14f),
                        size = Size(112f, 22f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        houseNpc.name,
                        drawX,
                        tagY + 2f,
                        labelPaint
                    )
                    val actLabel = if (houseNpc.isMoving) "Berjalan" else houseNpc.activity.label
                    drawContext.canvas.nativeCanvas.drawText(
                        actLabel,
                        drawX,
                        tagY - 19f,
                        subPaint
                    )
                })

                depthQueue.add((state.playerY + 24f) to { drawPlayerCharacter(state, labelPaint, subPaint, atlas) })
                depthQueue.sortBy { it.first }
                for ((_, drawEntity) in depthQueue) {
                    drawEntity()
                }

                // Floating Popups inside House
                for (pop in state.popups) {
                    val progress = (pop.ageSeconds / 1.45f).coerceIn(0f, 1f)
                    val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
                    val rise = progress * 55f
                    popupPaint.color = pop.colorHex.toInt()
                    popupPaint.alpha = alpha
                    drawContext.canvas.nativeCanvas.drawText(pop.text, pop.worldX, pop.worldY - rise, popupPaint)
                }
                return@withTransform
            }

            if (state.inMiningCave) {
                // === GUA TAMBANG (SHARED MULTIPLAYER SUBTERRANEAN MINING CAVERN) ===
                val cW = MiningCaveBounds.WIDTH
                val cH = MiningCaveBounds.HEIGHT

                // 1. Deep dark bedrock outside cave walls
                drawRect(
                    color = Color(0xFF101218),
                    topLeft = Offset(camX - 240f, camY - 240f),
                    size = Size(visibleW + 480f, visibleH + 480f)
                )

                // 2. Carved Cavern Perimeter Rock Walls & Ledge Rim
                drawRoundRect(
                    color = Color(0xFF222129),
                    topLeft = Offset(45f, 55f),
                    size = Size(cW - 90f, cH - 80f),
                    cornerRadius = CornerRadius(110f, 110f)
                )
                drawRoundRect(
                    color = Color(0xFF393640),
                    topLeft = Offset(95f, 110f),
                    size = Size(cW - 190f, cH - 170f),
                    cornerRadius = CornerRadius(90f, 90f),
                    style = Stroke(width = 24f)
                )

                // 3. Subterranean Slate & Earth Cavern Floor (textured with atlas.texCrystalSlate + depth bevel)
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF423E48), Color(0xFF333039), Color(0xFF26242C)),
                        center = Offset(cW * 0.5f, cH * 0.48f),
                        radius = cW * 0.62f
                    ),
                    topLeft = Offset(115f, 130f),
                    size = Size(cW - 230f, cH - 210f),
                    cornerRadius = CornerRadius(82f, 82f)
                )
                // Tiled natural slate stone grain (viewport-culled for 60 FPS)
                val slateTile = 320
                val txStart = ((camX.toInt() / slateTile) * slateTile).coerceAtLeast(120)
                val tyStart = ((camY.toInt() / slateTile) * slateTile).coerceAtLeast(135)
                val txEnd = (camX + visibleW + slateTile).toInt().coerceAtMost((cW - 120f).toInt())
                val tyEnd = (camY + visibleH + slateTile).toInt().coerceAtMost((cH - 90f).toInt())
                var ty = tyStart
                while (ty < tyEnd) {
                    var tx = txStart
                    while (tx < txEnd) {
                        val drawW = (txEnd - tx).coerceAtMost(slateTile)
                        val drawH = (tyEnd - ty).coerceAtMost(slateTile)
                        if (drawW > 0 && drawH > 0) {
                            drawImage(
                                image = atlas.texCrystalSlate,
                                dstOffset = IntOffset(tx, ty),
                                dstSize = IntSize(drawW, drawH),
                                alpha = 0.24f
                            )
                        }
                        tx += slateTile
                    }
                    ty += slateTile
                }
                // Inner cavern wall shadow bevel for crisp 3D depth
                drawRoundRect(
                    color = Color(0xFF110F16).copy(alpha = 0.52f),
                    topLeft = Offset(118f, 133f),
                    size = Size(cW - 236f, cH - 216f),
                    cornerRadius = CornerRadius(80f, 80f),
                    style = Stroke(width = 18f)
                )

                // Deep North Crystal Vault Floor Tint (subtle cool cyan-violet mineral glow)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF3DA5C4).copy(alpha = 0.28f), Color(0xFF5D4696).copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(1200f, 360f),
                        radius = 580f
                    ),
                    topLeft = Offset(620f, 110f),
                    size = Size(1160f, 500f)
                )

                // Shimmering mineral cracks embedded in cavern floor (gold in central-north, crystal cyan in deep north)
                val mineralPulse = 0.55f + 0.35f * sin(t * 2.4f)
                drawLine(Color(0xFFF2C14E).copy(alpha = 0.32f * mineralPulse), Offset(860f, 650f), Offset(960f, 610f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(Color(0xFFF2C14E).copy(alpha = 0.32f * mineralPulse), Offset(1460f, 620f), Offset(1555f, 660f), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(Color(0xFF64E3FF).copy(alpha = 0.42f * mineralPulse), Offset(1040f, 330f), Offset(1150f, 300f), strokeWidth = 3.8f, cap = StrokeCap.Round)
                drawLine(Color(0xFF64E3FF).copy(alpha = 0.42f * mineralPulse), Offset(1260f, 305f), Offset(1370f, 345f), strokeWidth = 3.8f, cap = StrokeCap.Round)
                drawLine(Color(0xFFA77BFF).copy(alpha = 0.36f * mineralPulse), Offset(1160f, 430f), Offset(1245f, 410f), strokeWidth = 3.2f, cap = StrokeCap.Round)

                // 4. Dirt Mining Trails & Mine-Cart Wooden Planks radiating from South Entrance
                val trailOutline = Color(0xFF25201D).copy(alpha = 0.70f)
                val trailFill = Color(0xFF5A4C40).copy(alpha = 0.85f)
                val caveTrails = listOf(
                    Offset(1200f, 1560f) to Offset(1200f, 380f),   // Main Central Shaft
                    Offset(1200f, 1220f) to Offset(420f, 1020f),   // South-West Gallery
                    Offset(1200f, 1220f) to Offset(1980f, 1020f),  // South-East Gallery
                    Offset(1200f, 760f) to Offset(450f, 520f),     // North-West Gold Gallery
                    Offset(1200f, 760f) to Offset(1950f, 520f)     // North-East Gold Gallery
                )
                for ((a, b) in caveTrails) {
                    drawLine(trailOutline, a, b, strokeWidth = 96f, cap = StrokeCap.Round)
                    drawLine(trailFill, a, b, strokeWidth = 76f, cap = StrokeCap.Round)
                }
                // Wooden mine-cart rail sleepers along main central shaft
                var railY = 1480f
                while (railY >= 480f) {
                    drawLine(Color(0xFF3B281B).copy(alpha = 0.72f), Offset(1168f, railY), Offset(1232f, railY), strokeWidth = 6f, cap = StrokeCap.Round)
                    railY -= 44f
                }
                drawLine(Color(0xFF7D8590).copy(alpha = 0.65f), Offset(1180f, 1490f), Offset(1180f, 470f), strokeWidth = 3.2f)
                drawLine(Color(0xFF7D8590).copy(alpha = 0.65f), Offset(1220f, 1490f), Offset(1220f, 470f), strokeWidth = 3.2f)

                // Subtle rocky floor pebbles & mineral glints
                for (i in 0 until 42) {
                    val px = 210f + ((i * 211) % 1980)
                    val py = 230f + ((i * 157) % 1260)
                    val isGlint = i % 5 == 0
                    drawOval(
                        color = if (isGlint) Color(0xFF7CE8FF).copy(alpha = 0.25f + 0.15f * sin(t * 2.5f + i)) else Color(0xFF1F1D24).copy(alpha = 0.45f),
                        topLeft = Offset(px, py),
                        size = Size(if (isGlint) 10f else 18f, if (isGlint) 6f else 10f)
                    )
                }

                // 5. Warm & Crystal Floor Light Pools under Cave Lamps (dual-layer volumetric glow)
                for ((lx, ly) in MiningCaveBounds.stoneLamps) {
                    val flick = 0.92f + 0.08f * sin(t * 5.2f + lx * 0.03f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFE082).copy(alpha = 0.36f * flick),
                                Color(0xFFFFA726).copy(alpha = 0.14f * flick),
                                Color.Transparent
                            ),
                            center = Offset(lx, ly - 16f),
                            radius = 205f
                        ),
                        radius = 205f,
                        center = Offset(lx, ly - 16f)
                    )
                    drawCircle(Color(0xFFFFF3C4).copy(alpha = 0.26f * flick), 34f, Offset(lx, ly - 52f))
                }
                for ((lx, ly) in MiningCaveBounds.crystalLamps) {
                    val pulse = 0.88f + 0.12f * sin(t * 3.6f + lx * 0.02f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF80F2FF).copy(alpha = 0.40f * pulse),
                                Color(0xFF9B6BFF).copy(alpha = 0.15f * pulse),
                                Color.Transparent
                            ),
                            center = Offset(lx, ly - 16f),
                            radius = 225f
                        ),
                        radius = 225f,
                        center = Offset(lx, ly - 16f)
                    )
                    drawCircle(Color(0xFFE0FAFF).copy(alpha = 0.28f * pulse), 36f, Offset(lx, ly - 56f))
                }

                // 6. Sunlit South Cave Exit Tunnel + Sunbeam Shaft + Pulsing "KELUAR GUA" Indicator
                val exitPulse = 0.55f + 0.30f * sin(t * 3.0f)
                val exitShaft = Path().apply {
                    moveTo(MiningCaveBounds.EXIT_X - 88f, MiningCaveBounds.EXIT_Y + 60f)
                    lineTo(MiningCaveBounds.EXIT_X + 88f, MiningCaveBounds.EXIT_Y + 60f)
                    lineTo(MiningCaveBounds.EXIT_X + 145f, MiningCaveBounds.EXIT_Y - 190f)
                    lineTo(MiningCaveBounds.EXIT_X - 145f, MiningCaveBounds.EXIT_Y - 190f)
                    close()
                }
                drawPath(
                    path = exitShaft,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFFFFE599).copy(alpha = 0.16f), Color(0xFFFFF4C2).copy(alpha = 0.34f)),
                        startY = MiningCaveBounds.EXIT_Y - 190f,
                        endY = MiningCaveBounds.EXIT_Y + 60f
                    )
                )
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF0B8).copy(alpha = 0.52f), Color(0xFFF2C14E).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(MiningCaveBounds.EXIT_X, MiningCaveBounds.EXIT_Y + 25f),
                        radius = 175f
                    ),
                    topLeft = Offset(MiningCaveBounds.EXIT_X - 175f, MiningCaveBounds.EXIT_Y - 125f),
                    size = Size(350f, 230f)
                )
                drawRoundRect(
                    color = Color(0xFF14181F).copy(alpha = 0.82f),
                    topLeft = Offset(MiningCaveBounds.EXIT_X - 72f, MiningCaveBounds.EXIT_Y - 10f),
                    size = Size(144f, 30f),
                    cornerRadius = CornerRadius(11f, 11f)
                )
                drawRoundRect(
                    color = Color(0xFFF2C14E).copy(alpha = exitPulse),
                    topLeft = Offset(MiningCaveBounds.EXIT_X - 72f, MiningCaveBounds.EXIT_Y - 10f),
                    size = Size(144f, 30f),
                    cornerRadius = CornerRadius(11f, 11f),
                    style = Stroke(width = 2.2f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    "▼ KELUAR GUA ▼",
                    MiningCaveBounds.EXIT_X,
                    MiningCaveBounds.EXIT_Y + 11f,
                    labelPaint
                )

                // Active Target Ring
                state.nearbyTarget?.let { drawTargetRing(it, t) }

                // 7. Y-Depth Sorted Entities inside Gua Tambang (Rocks, Lamps, Crates, Online Players & Local Player!)
                depthQueue.clear()
                val cullMinX = camX - 240f
                val cullMaxX = camX + visibleW + 240f
                val cullMinY = camY - 260f
                val cullMaxY = camY + visibleH + 260f
                fun inCaveView(wx: Float, wy: Float): Boolean =
                    wx in cullMinX..cullMaxX && wy in cullMinY..cullMaxY

                // Rocky border boulders along North, West & East cavern walls (natural carved cave feel using existing spr_rock_stone!)
                for (bx in 170..2230 step 190) {
                    val fx = bx.toFloat()
                    if (inCaveView(fx, 145f)) {
                        depthQueue.add(145f to {
                            drawSprite(atlas.rockStone, cx = fx, bottomY = 162f, targetHeight = 104f)
                        })
                    }
                }
                for (by in 260..1460 step 200) {
                    val fy = by.toFloat()
                    if (inCaveView(118f, fy)) {
                        depthQueue.add(fy to {
                            drawSprite(atlas.rockStone, cx = 118f, bottomY = fy, targetHeight = 96f)
                        })
                    }
                    if (inCaveView(cW - 118f, fy)) {
                        depthQueue.add(fy to {
                            drawSprite(atlas.rockStone, cx = cW - 118f, bottomY = fy, targetHeight = 96f)
                        })
                    }
                }
                // South Exit Tunnel framing boulders beside the sunlit exit
                for (bx in listOf(260f, 480f, 700f, 920f, 1480f, 1700f, 1920f, 2140f)) {
                    if (inCaveView(bx, cH - 72f)) {
                        depthQueue.add((cH - 60f) to {
                            drawSprite(atlas.rockStone, cx = bx, bottomY = cH - 58f, targetHeight = 98f)
                        })
                    }
                }

                // 26 Balanced Mining Resource Nodes (Stone, Iron, Gold, Crystal — existing assets!)
                for (node in state.caveNodes) {
                    if (node.isDepleted || !inCaveView(node.x, node.y)) continue
                    depthQueue.add((node.y + 24f) to { drawResourceNode(node, t, atlas) })
                }

                // Mining Supply Crates (existing spr_mine_crate)
                for ((cxC, cyC) in MiningCaveBounds.mineCrates) {
                    if (!inCaveView(cxC, cyC)) continue
                    depthQueue.add((cyC + 10f) to {
                        drawGroundedShadow(cxC, cyC, 60f, 18f, alpha = 0.48f)
                        drawSprite(atlas.mineCrate, cx = cxC, bottomY = cyC, targetHeight = 64f)
                    })
                }

                // Stone & Crystal Cave Lamps (existing spr_lamp_stone_on / spr_lamp_crystal_on)
                for ((lx, ly) in MiningCaveBounds.stoneLamps) {
                    if (!inCaveView(lx, ly)) continue
                    depthQueue.add((ly + 8f) to {
                        drawGroundedShadow(lx, ly, 36f, 12f, alpha = 0.42f)
                        drawSprite(atlas.lampStoneOn, cx = lx, bottomY = ly, targetHeight = 86f)
                    })
                }
                for ((lx, ly) in MiningCaveBounds.crystalLamps) {
                    if (!inCaveView(lx, ly)) continue
                    depthQueue.add((ly + 8f) to {
                        drawGroundedShadow(lx, ly, 38f, 12f, alpha = 0.42f)
                        drawSprite(atlas.lampCrystalOn, cx = lx, bottomY = ly, targetHeight = 92f)
                    })
                }

                // Shared Multiplayer Online Players inside Gua Tambang!
                val prevRemoteT = lastRemoteAnimTime[0]
                val remoteDt = if (prevRemoteT < 0f) 0.016f else (t - prevRemoteT).coerceIn(0.001f, 0.1f)
                lastRemoteAnimTime[0] = t
                val activeRemoteUids = partyTeammates.map { it.uid }.toHashSet()
                remoteVisuals.keys.retainAll(activeRemoteUids)
                for (mate in partyTeammates) {
                    val vis = remoteVisuals.getOrPut(mate.uid) {
                        RemotePlayerVisualState(
                            renderX = mate.posX,
                            renderY = mate.posY,
                            facing = mate.facing.ifBlank { "down" }
                        )
                    }
                    val dx = mate.posX - vis.renderX
                    val dy = mate.posY - vis.renderY
                    val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    if (dist > 280f) {
                        vis.renderX = mate.posX
                        vis.renderY = mate.posY
                        vis.isMoving = false
                    } else {
                        val blend = (1f - kotlin.math.exp(-11f * remoteDt)).coerceIn(0.08f, 1f)
                        vis.renderX += dx * blend
                        vis.renderY += dy * blend
                        vis.isMoving = dist > 2.2f || mate.action == "walk"
                        if (vis.isMoving) vis.walkPhase += remoteDt * 7.8f
                    }
                    if (mate.facing.isNotBlank()) vis.facing = mate.facing
                    val isActionLoop = mate.action == "mine" || mate.action == "swing" || mate.action == "sword" || mate.action == "skill"
                    if (isActionLoop) {
                        vis.activeAction = mate.action
                        if (vis.swingTimer <= 0f) vis.swingTimer = 0.44f
                    }
                    if (vis.swingTimer > 0f) {
                        vis.swingTimer = (vis.swingTimer - remoteDt).coerceAtLeast(0f)
                    } else if (!isActionLoop) {
                        vis.activeAction = mate.action
                    }
                    if (!inCaveView(vis.renderX, vis.renderY)) continue
                    val mateEmote = state.emoteBubbles[mate.uid]?.text
                    val isSel = selectedRemotePlayerUid == mate.uid
                    depthQueue.add((vis.renderY + 24f) to {
                        drawPartyTeammate(mate, vis, t, labelPaint, subPaint, atlas, mateEmote, isSel)
                    })
                }

                // Local Player Character
                depthQueue.add((state.playerY + 24f) to { drawPlayerCharacter(state, labelPaint, subPaint, atlas) })
                depthQueue.sortBy { it.first }
                for ((_, drawEntity) in depthQueue) {
                    drawEntity()
                }

                // Action Particles (ore sparks!)
                for (pt in state.particles) {
                    val alpha = (1f - pt.age / pt.lifetime).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(pt.colorHex).copy(alpha = alpha),
                        radius = pt.size * (0.6f + 0.4f * alpha),
                        center = Offset(pt.x, pt.y)
                    )
                }

                // Ambient subterranean crystal & gold dust motes drifting softly in cave air with glow halos
                for (i in 0 until 24) {
                    val mx = 220f + ((i * 239) % 1960) + sin(t * 0.9f + i * 1.3f) * 28f
                    val my = 240f + ((i * 181) % 1200) + cos(t * 0.7f + i * 0.9f) * 22f
                    if (!inCaveView(mx, my)) continue
                    val isCrystalZone = my < 620f
                    val moteAlpha = 0.24f + 0.28f * (0.5f + 0.5f * sin(t * 2.8f + i * 1.7f))
                    val moteCol = if (isCrystalZone) Color(0xFF7BE8FF) else Color(0xFFFFD97D)
                    val r = if (i % 3 == 0) 3.2f else 2.2f
                    drawCircle(moteCol.copy(alpha = moteAlpha * 0.32f), r * 2.8f, Offset(mx, my))
                    drawCircle(moteCol.copy(alpha = moteAlpha), r, Offset(mx, my))
                }

                // Floating Popups inside Cave
                for (pop in state.popups) {
                    val progress = (pop.ageSeconds / 1.45f).coerceIn(0f, 1f)
                    val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
                    val rise = progress * 55f
                    popupPaint.color = pop.colorHex.toInt()
                    popupPaint.alpha = alpha
                    drawContext.canvas.nativeCanvas.drawText(pop.text, pop.worldX, pop.worldY - rise, popupPaint)
                }
                return@withTransform
            }

            // 0. Unexplored Outer World Backdrop (warm earthy land, or deep sea outside coastal/beach borders)
            drawOutOfBoundsBackdrop(
                camX = camX,
                camY = camY,
                visibleW = visibleW,
                visibleH = visibleH,
                mapW = mapW,
                mapH = mapH,
                inEstate = state.inEstate,
                t = t,
                atlas = atlas
            )

            val isNight = state.dayTimePhase >= 0.5455f
            visibleLamps.clear()

            if (state.inEstate) {
                // === WILAYAHKU (DEDICATED PRIVATE PLAYER ESTATE CANVAS — EXPANDS WITH HOUSE LEVEL) ===
                drawEstateTerrain(houseLv, t, labelPaint, atlas)

                // Placed Pasture Pens (Ground & Wooden Fences)
                for (pen in state.save.pasturePens) {
                    drawPlacedPasturePenGround(pen, atlas)
                }

                // Placed Farm Plots (Free-placed anywhere in Wilayahku with live countdown timers!)
                drawPlacedFarmPlots(
                    plots = state.save.farmPlots,
                    hasWindmill = state.save.structures.contains("windmill"),
                    nowMs = nowMs,
                    t = t,
                    timerPaint = subPaint,
                    atlas = atlas
                )

                // Active Target Ring or Free-Placement Ghost Preview
                val target = state.nearbyTarget
                if (target is NearbyTarget.PlaceEstateItem) {
                    drawEstatePlacementGhost(target, houseLv, t, labelPaint, atlas)
                } else if (target != null) {
                    drawTargetRing(target, t)
                }

                // Y-Depth Sorted Estate Entities
                depthQueue.clear()
                val cullMinX = camX - 260f
                val cullMaxX = camX + visibleW + 260f
                val cullMinY = camY - 280f
                val cullMaxY = camY + visibleH + 280f
                fun inView(wx: Float, wy: Float): Boolean =
                    wx in cullMinX..cullMaxX && wy in cullMinY..cullMaxY

                // Player House (Lv.1 .. Lv.12 Isometric Sprites!)
                if (inView(EstateBounds.HOUSE_X, EstateBounds.HOUSE_Y)) {
                    depthQueue.add((EstateBounds.HOUSE_Y + 66f) to {
                        drawEstateHouse(state.save.houseLevel.toInt(), t, labelPaint, atlas)
                    })
                }

                // Estate Steward NPC (Pengurus Nara)
                val steward = GameCatalog.estateNpc
                if (inView(steward.worldX, steward.worldY)) {
                    depthQueue.add((steward.worldY + 24f) to {
                        drawVillagerNpc(steward, t, labelPaint, subPaint, atlas)
                    })
                }

                // Event Natal Decorations inside Wilayahku courtyard (until 2 Jan 2027)
                if (ChristmasEvent.isActive()) {
                    val et = ChristmasEvent.estateChristmasTree
                    if (inView(et.x, et.y)) {
                        depthQueue.add((et.y + 32f) to { drawChristmasTreeProp(et, t, atlas) })
                    }
                    val es = ChristmasEvent.estateSnowman
                    if (inView(es.x, es.y)) {
                        depthQueue.add((es.y + 22f) to { drawSnowmanProp(es, t, atlas) })
                    }
                }

                // Built Estate Structures (placed freely inside Wilayahku)
                for (placed in state.save.placedStructures) {
                    val struct = GameCatalog.structures.firstOrNull { it.id == placed.structureId } ?: continue
                    if (inView(placed.x, placed.y)) {
                        depthQueue.add((placed.y + 34f) to {
                            drawEstateStructureSingle(struct.id, struct.name, placed.x, placed.y, t, labelPaint, atlas)
                        })
                    }
                }

                // Cozy Street Lamps inside Wilayahku (Off during Siang/Sore, Lit at Malam!)
                val gateY = EstateBounds.exitGateY(state.save.houseLevel.toInt())
                val estateLamps = listOf(
                    Triple(EstateBounds.HOUSE_X - 185f, EstateBounds.HOUSE_Y + 72f, 2),
                    Triple(EstateBounds.HOUSE_X + 185f, EstateBounds.HOUSE_Y + 72f, 2),
                    Triple(EstateBounds.NPC_X - 78f, EstateBounds.NPC_Y + 18f, 0),
                    Triple(EstateBounds.EXIT_GATE_X - 108f, gateY - 22f, 0),
                    Triple(EstateBounds.EXIT_GATE_X + 108f, gateY - 22f, 0),
                    Triple(420f, 520f, 0),
                    Triple(1780f, 520f, 1),
                    Triple(1100f, 920f, 2)
                )
                for ((lx, ly, style) in estateLamps) {
                    if (!inView(lx, ly)) continue
                    if (isNight) visibleLamps.add(LitLampLight(lx, ly, style))
                    depthQueue.add(ly to {
                        drawGroundedShadow(lx, ly - 4f, 34f, 11f, alpha = 0.28f)
                        drawSprite(atlas.lampBitmap(style, lit = isNight), cx = lx, bottomY = ly, targetHeight = 92f)
                    })
                }

                // Coops, Barns & Front Fence inside each Placed Pasture Pen (Pigeon pen has NO fence!)
                for (pen in state.save.pasturePens) {
                    if (pen.penType == "pigeon") {
                        if (inView(pen.x, pen.y)) {
                            depthQueue.add((pen.y + 18f) to {
                                // Subtle contact shadow tucked directly under the 4 stone pillar legs (grounded!)
                                drawGroundedShadow(pen.x, pen.y + 8f, 92f, 28f, alpha = 0.24f)
                                drawSprite(atlas.penPigeon, cx = pen.x, bottomY = pen.y + 40f, targetHeight = 178f)
                            })
                        }
                        continue
                    }
                    val halfW = EstateBounds.penHalfW(pen.penType)
                    val halfH = EstateBounds.penHalfH(pen.penType)
                    val bx = when (pen.penType) {
                        "sheep" -> pen.x - halfW + 126f
                        "cow" -> pen.x - halfW + 120f
                        "rabbit" -> pen.x - halfW + 114f
                        else -> pen.x - halfW + 98f
                    }
                    val by = when (pen.penType) {
                        "sheep" -> pen.y - halfH + 154f
                        "cow" -> pen.y - halfH + 152f
                        "rabbit" -> pen.y - halfH + 140f
                        else -> pen.y - halfH + 116f
                    }
                    val buildingH = when (pen.penType) {
                        "cow" -> 174f
                        "sheep" -> 168f
                        "rabbit" -> 158f
                        else -> 152f
                    }
                    if (inView(bx, by)) {
                        depthQueue.add((by - 12f) to {
                            if (pen.penType == "chicken") {
                                drawBuildingFoundation(bx, by - 14f, width = 136f, height = 44f)
                            } else {
                                // Subtle shadow tucked under building walls so feathered grass base sits flush on terrain
                                drawGroundedShadow(bx - 6f, by - 46f, 128f, 36f, alpha = 0.22f)
                            }
                            drawSprite(atlas.penBuildingFor(pen.penType), cx = bx, bottomY = by, targetHeight = buildingH)
                        })
                    }
                    // Front wooden fence with a clear OPEN ENTRANCE ("sela masuk") at bottom-center (depth-sorted)
                    val bottomY = pen.y + halfH
                    if (inView(pen.x, bottomY)) {
                        depthQueue.add((bottomY + 6f) to {
                            val left = pen.x - halfW
                            val right = pen.x + halfW
                            val gateHalfW = 48f
                            val sideSpan = (halfW - gateHalfW).coerceAtLeast(60f)
                            val segsPerSide = if (sideSpan > 155f) 3 else 2
                            val segStep = sideSpan / segsPerSide
                            for (i in 0 until segsPerSide) {
                                val lx = left + segStep * (i + 0.5f)
                                val rx = right - segStep * (i + 0.5f)
                                drawSprite(atlas.fenceStraight, cx = lx, bottomY = bottomY + 6f, targetHeight = 48f)
                                drawSprite(atlas.fenceStraight, cx = rx, bottomY = bottomY + 6f, targetHeight = 48f)
                            }
                            drawSprite(atlas.fencePost, cx = pen.x - gateHalfW, bottomY = bottomY + 6f, targetHeight = 48f)
                            drawSprite(atlas.fencePost, cx = pen.x + gateHalfW, bottomY = bottomY + 6f, targetHeight = 48f)
                        })
                    }
                }

                // Animated Livestock inside Placed Pens
                for (anim in state.animalPositions) {
                    if (!inView(anim.x, anim.y)) continue
                    val animState = state.save.animals.firstOrNull { it.animalId == anim.animalId }
                    val ready = animState != null && nowMs >= animState.readyAtMs
                    depthQueue.add((anim.y + 20f) to { drawLivestock(anim, ready, t, atlas) })
                }

                // Player Character
                depthQueue.add((state.playerY + 24f) to { drawPlayerCharacter(state, labelPaint, subPaint, atlas) })
                if (state.teleportFxTimer > 0f) {
                    depthQueue.add((state.teleportFxY + 34f) to {
                        drawTeleportVfx(
                            x = state.teleportFxX,
                            y = state.teleportFxY,
                            timer = state.teleportFxTimer,
                            duration = state.teleportFxDuration,
                            tier = state.teleportFxTier,
                            atlas = atlas
                        )
                    })
                }

                depthQueue.sortBy { it.first }
                for ((_, drawEntity) in depthQueue) {
                    drawEntity()
                }

                // Harvest Item Icon + "SIAP!" or Live Countdown Timer above every Coop Roof!
                drawPenRoofBadges(
                    pens = state.save.pasturePens,
                    animals = state.save.animals,
                    nowMs = nowMs,
                    t = t,
                    labelPaint = subPaint,
                    atlas = atlas
                )

                drawActionParticles(state.particles)
            if (state.mageProjectiles.isNotEmpty()) {
                drawMageProjectiles(state.mageProjectiles, atlas)
            }
                drawAmbientAtmosphere(t)
                drawFrontierClouds(camX, camY, visibleW, visibleH, mapW, mapH, t)

                // Waypoint Directional Guide Arrow inside Estate
                state.waypoint?.let { wp ->
                    drawWaypointGuideArrow(state.playerX, state.playerY, wp, t, labelPaint)
                }

                // Floating Reward Popups
                for (pop in state.popups) {
                    val progress = (pop.ageSeconds / 1.45f).coerceIn(0f, 1f)
                    val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
                    val rise = progress * 55f
                    popupPaint.color = pop.colorHex.toInt()
                    popupPaint.alpha = alpha
                    drawContext.canvas.nativeCanvas.drawText(pop.text, pop.worldX, pop.worldY - rise, popupPaint)
                }
                return@withTransform
            }

            // === MAIN WORLD (LEMBAH AGUNG — 14,000 x 9,600 EXPANDED CONTINENT) ===
            val cullMinX = camX - 280f
            val cullMaxX = camX + visibleW + 280f
            val cullMinY = camY - 300f
            val cullMaxY = camY + visibleH + 300f
            fun inView(wx: Float, wy: Float): Boolean =
                wx in cullMinX..cullMaxX && wy in cullMinY..cullMaxY

            // 1. Lush Valley Terrain Base & Expanded 12-Biome Continent
            drawTerrainAndBiomes(t, atlas)
            drawExpandedContinentTerrain(t, labelPaint, atlas, cullMinX, cullMaxX, cullMinY, cullMaxY)

            // 2. Cobblestone Village Paths & Courtyard
            drawVillageRoads(atlas)

            // 3. Turquoise Lake, Ripples & Wooden Fishing Pier
            drawLakeAndPier(t, atlas)

            // 4. Active Target Highlight Ring (on ground under entities)
            state.nearbyTarget?.let { target ->
                drawTargetRing(target, t)
            }

            // 4b. Special Aether Skill Shockwave (on ground)
            drawSpecialSkillWave(state.playerX, state.playerY, state.skillFlashTimer)

            // 5. Y-Depth Sorted World Entities (Reused queue + viewport culling for smooth 60fps!)
            depthQueue.clear()

            // Gerbang Wilayahku (House Building Entrance in Main World)
            if (inView(WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y)) {
                depthQueue.add((WorldBounds.HOUSE_Y + 62f) to {
                    drawMainWorldEstateGate(
                        unlocked = state.save.estateUnlocked,
                        houseLevel = state.save.houseLevel.toInt(),
                        t = t,
                        labelPaint = labelPaint,
                        atlas = atlas
                    )
                })
            }

            // Ambient Wild Birds (non-targetable, scattered moderately across world, flee when approached)
            val birdDt = (t - lastBirdTime[0]).coerceIn(0f, 0.08f)
            lastBirdTime[0] = t
            updateAmbientBirds(ambientBirds, state.playerX, state.playerY, birdDt)
            for (b in ambientBirds) {
                if (!inView(b.x, b.y)) continue
                depthQueue.add((b.y + if (b.isFlying) 42f else 8f) to {
                    drawAmbientBird(b, t, atlas)
                })
            }

            // Expanded Grand Village Plaza Landmarks & Interactive Kiosks
            if (inView(WorldBounds.TRADE_BOARD_X, WorldBounds.TRADE_BOARD_Y)) {
                depthQueue.add((WorldBounds.TRADE_BOARD_Y + 32f) to { drawTradeStall(labelPaint, atlas) })
            }
            if (inView(WorldBounds.RANK_MONUMENT_X, WorldBounds.RANK_MONUMENT_Y)) {
                depthQueue.add((WorldBounds.RANK_MONUMENT_Y + 32f) to { drawSovereignMonument(t, labelPaint, atlas) })
            }

            // Interactive Kiosks & Atmospheric Village, Quarry & Expanded Continent Decor Props
            addWorldDecorProps(depthQueue, visibleLamps, isNight, t, labelPaint, atlas, cullMinX, cullMaxX, cullMinY, cullMaxY)
            addExpandedContinentProps(depthQueue, visibleLamps, isNight, t, labelPaint, atlas, cullMinX, cullMaxX, cullMinY, cullMaxY)

            // Resource Nodes (Trees & Crystal Quarry Rocks — culled off-screen)
            for (node in state.nodes) {
                if (!inView(node.x, node.y)) continue
                if (!node.isDepleted) {
                    depthQueue.add((node.y + 24f) to { drawResourceNode(node, t, atlas) })
                } else {
                    drawDepletedStump(node)
                }
            }

            // Villager NPCs
            for (npc in GameCatalog.npcs) {
                if (!inView(npc.worldX, npc.worldY)) continue
                depthQueue.add((npc.worldY + 24f) to { drawVillagerNpc(npc, t, labelPaint, subPaint, atlas) })
            }

            // Event Natal: NPC Sinterklas (Alun-Alun), Pohon Natal Besar Kelap-Kelip & Manusia Salju (Semua Map)
            val christmasActive = ChristmasEvent.isActive()
            if (christmasActive) {
                if (inView(ChristmasEvent.SANTA_X, ChristmasEvent.SANTA_Y)) {
                    depthQueue.add((ChristmasEvent.SANTA_Y + 24f) to {
                        drawSantaClausNpc(t, labelPaint, subPaint, atlas)
                    })
                }
                for (tree in ChristmasEvent.christmasTrees) {
                    if (!inView(tree.x, tree.y)) continue
                    depthQueue.add((tree.y + 32f) to { drawChristmasTreeProp(tree, t, atlas) })
                }
                for (snow in ChristmasEvent.snowmen) {
                    if (!inView(snow.x, snow.y)) continue
                    depthQueue.add((snow.y + 22f) to { drawSnowmanProp(snow, t, atlas) })
                }
            }

            // Patrolling Frontier Monsters
            for (mon in state.monsters) {
                if (mon.species == com.example.data.MonsterSpecies.GIFT_GOBLIN && !christmasActive) continue
                if (mon.isAlive && inView(mon.x, mon.y)) {
                    depthQueue.add((mon.y + 20f) to { drawWorldMonster(mon, t, labelPaint, atlas) })
                }
            }

            // Active Multiplayer Raid Boss at its live Arena position (generous culling for colossal 345px boss + telegraph)
            val bossInView = activeRaid != null &&
                state.bossX in (camX - 440f)..(camX + visibleW + 440f) &&
                state.bossY in (camY - 460f)..(camY + visibleH + 460f)
            if (bossInView && activeRaid != null) {
                depthQueue.add((state.bossY + 76f) to {
                    drawRaidBossEntity(
                        raid = activeRaid,
                        bossX = state.bossX,
                        bossY = state.bossY,
                        bossFacing = state.bossFacing,
                        bossIsMoving = state.bossIsMoving,
                        bossAttackAnimTimer = state.bossAttackAnimTimer,
                        bossAttackAnimDuration = state.bossAttackAnimDuration,
                        bossHitFlash = state.bossHitFlash,
                        telegraphProgress = state.bossTelegraphProgress,
                        t = t,
                        labelPaint = labelPaint,
                        atlas = atlas
                    )
                })
            }

            // Online Party Teammates & Multiplayer Players (smoothly interpolated + animated)
            val prevRemoteT = lastRemoteAnimTime[0]
            val remoteDt = if (prevRemoteT < 0f) 0.016f else (t - prevRemoteT).coerceIn(0.001f, 0.1f)
            lastRemoteAnimTime[0] = t
            val activeRemoteUids = partyTeammates.map { it.uid }.toHashSet()
            remoteVisuals.keys.retainAll(activeRemoteUids)
            for (mate in partyTeammates) {
                val vis = remoteVisuals.getOrPut(mate.uid) {
                    RemotePlayerVisualState(
                        renderX = mate.posX,
                        renderY = mate.posY,
                        facing = mate.facing.ifBlank { "down" }
                    )
                }
                val dx = mate.posX - vis.renderX
                val dy = mate.posY - vis.renderY
                val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                if (dist > 280f) {
                    vis.renderX = mate.posX
                    vis.renderY = mate.posY
                    vis.isMoving = false
                } else {
                    val blend = (1f - kotlin.math.exp(-11f * remoteDt)).coerceIn(0.08f, 1f)
                    vis.renderX += dx * blend
                    vis.renderY += dy * blend
                    vis.isMoving = dist > 2.2f || mate.action == "walk"
                    if (vis.isMoving) {
                        vis.walkPhase += remoteDt * 7.8f
                    }
                }
                if (mate.facing.isNotBlank()) vis.facing = mate.facing
                if (mate.action.startsWith("s2:")) {
                    val parts = mate.action.removePrefix("s2:").split(",")
                    val rtx = parts.getOrNull(0)?.toFloatOrNull() ?: vis.renderX
                    val rty = parts.getOrNull(1)?.toFloatOrNull() ?: vis.renderY
                    if (vis.skill2Elapsed < 0f) {
                        vis.skill2Elapsed = 0f
                        vis.skill2TargetX = rtx
                        vis.skill2TargetY = rty
                    } else if (vis.skill2Elapsed < 1.0f) {
                        vis.skill2TargetX = rtx
                        vis.skill2TargetY = rty
                    }
                }
                if (vis.skill2Elapsed >= 0f) {
                    vis.skill2Elapsed += remoteDt
                    if (vis.skill2Elapsed >= 1.66f) {
                        vis.skill2Elapsed = -1f
                    } else if (vis.skill2Elapsed >= 0.40f && inView(vis.skill2TargetX, vis.skill2TargetY)) {
                        val rState = com.example.game.ActiveSkill2State(
                            active = true,
                            elapsed = vis.skill2Elapsed,
                            targetX = vis.skill2TargetX,
                            targetY = vis.skill2TargetY,
                            tier = mate.equippedTier.coerceIn(1, 5)
                        )
                        val rFeetY = vis.skill2TargetY + 26f
                        val rDepthY = if (vis.skill2Elapsed < 0.76f) rFeetY - 14f else rFeetY + 32f
                        depthQueue.add(rDepthY to {
                            drawSkill2SkyStrikeVfx(rState, rFeetY, isBossTarget = false, atlas = atlas)
                        })
                    }
                }
                val isActionLoop = mate.action == "swing" || mate.action == "sword" ||
                    mate.action == "skill" || mate.action == "mine" || mate.action == "chop" ||
                    mate.action == "hoe" || mate.action == "water" || mate.action == "harvest" || mate.action == "fish_catch"
                if (isActionLoop) {
                    vis.activeAction = mate.action
                    val cycleDur = if (mate.action == "sword" || mate.action == "swing") 0.32f else 0.44f
                    if (vis.swingTimer <= 0f) vis.swingTimer = cycleDur
                }
                if (vis.swingTimer > 0f) {
                    vis.swingTimer = (vis.swingTimer - remoteDt).coerceAtLeast(0f)
                } else if (!isActionLoop) {
                    vis.activeAction = mate.action
                }
                if (!inView(vis.renderX, vis.renderY)) continue
                val mateEmote = state.emoteBubbles[mate.uid]?.text
                val isSel = selectedRemotePlayerUid == mate.uid
                depthQueue.add((vis.renderY + 24f) to {
                    drawPartyTeammate(mate, vis, t, labelPaint, subPaint, atlas, mateEmote, isSel)
                })
            }

            // Player Character + Walk Dust + Chop/Sword Swing Arc + Title + Emote Bubble
            depthQueue.add((state.playerY + 24f) to { drawPlayerCharacter(state, labelPaint, subPaint, atlas) })
            // Skill 2 Sky Lightning Strike VFX (12-frame 6x2: top L->R then bottom L->R; starts at 0.40s before 1.0s cast ends!)
            if (state.skill2.active && state.skill2.elapsed >= 0.40f) {
                val s2 = state.skill2
                val isBossTarget = s2.targetRaidId != null
                val feetY = s2.targetY + if (isBossTarget) 76f else 26f
                // Frames 0..2 (0.40..0.76s): render UNDER monster/boss soles so target stands ON the rune circle!
                // Frames 3..11 (0.76..1.66s): render OVER target as sky lightning crashes down!
                val vfxDepthY = if (s2.elapsed < 0.76f) feetY - 14f else feetY + 32f
                depthQueue.add(vfxDepthY to {
                    drawSkill2SkyStrikeVfx(s2, feetY, isBossTarget, atlas)
                })
            }
            if (state.teleportFxTimer > 0f) {
                depthQueue.add((state.teleportFxY + 34f) to {
                    drawTeleportVfx(
                        x = state.teleportFxX,
                        y = state.teleportFxY,
                        timer = state.teleportFxTimer,
                        duration = state.teleportFxDuration,
                        tier = state.teleportFxTier,
                        atlas = atlas
                    )
                })
            }

            // Sort back-to-front by footY so player naturally walks behind/in front of buildings & trees!
            depthQueue.sortBy { it.first }
            for ((_, drawEntity) in depthQueue) {
                drawEntity()
            }

            // 12a. Action Feedback Particles (wood chips, ore sparks, water splashes, hit/crit bursts)
            drawActionParticles(state.particles)
            if (state.mageProjectiles.isNotEmpty()) {
                drawMageProjectiles(state.mageProjectiles, atlas)
            }

            // 12b. Waypoint Directional Guide Arrow
            state.waypoint?.let { wp ->
                drawWaypointGuideArrow(state.playerX, state.playerY, wp, t, labelPaint)
            }

            // 13. Biome-Localized Ambient Atmosphere (Fireflies, Snow, Crystal Sparkles & Embers)
            drawLocalizedAtmosphere(t, camX, camY, visibleW, visibleH)

            // 13b. Loot preview above targeted monster (common + rare signature drop)
            (state.nearbyTarget as? NearbyTarget.Monster)?.let { tgt ->
                val live = state.monsters.firstOrNull { it.id == tgt.monster.id }
                if (live != null && live.isAlive) {
                    val loot = com.example.data.MonsterLoot.lootFor(live.species)
                    val startX = live.x - (loot.size - 1) * 17f
                    for ((i, id) in loot.withIndex()) {
                        val bmp = atlas.getItemBitmap(id) ?: continue
                        val ix = startX + i * 34f
                        val iy = live.y - 92f
                        drawCircle(Color(0xCC14241A), 15f, Offset(ix, iy - 13f))
                        drawCircle(if (i == 0) Color(0xFF9FB3A5) else Color(0xFFF2C14E), 15f, Offset(ix, iy - 13f), style = Stroke(1.6f))
                        drawSprite(bitmap = bmp, cx = ix, bottomY = iy, targetHeight = 26f)
                    }
                }
            }

            // 14. Floating Reward Popups (+ monster loot drops popping out)
            for (pop in state.popups) {
                if (pop.iconItemId != null) {
                    if (inView(pop.worldX, pop.worldY)) drawLootDrop(pop, atlas, popupPaint)
                    continue
                }
                val progress = (pop.ageSeconds / 1.45f).coerceIn(0f, 1f)
                val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
                val rise = progress * 55f
                popupPaint.color = pop.colorHex.toInt()
                popupPaint.alpha = alpha
                drawContext.canvas.nativeCanvas.drawText(
                    pop.text,
                    pop.worldX,
                    pop.worldY - rise,
                    popupPaint
                )
            }

            // 14b. Soft Semi-Transparent Frontier Clouds over Out-of-Bounds Territory
            drawFrontierClouds(camX, camY, visibleW, visibleH, mapW, mapH, t)
        }

        // 15. Screen-Space Day–Night Cycle Lighting, Localized Lamp Glow, Fireflies & Light Rain
        // Hanya diterapkan di area luar ruangan: di dalam rumah (Wilayahku) & di dalam Gua Tambang selalu terang dan bebas hujan
        if (!state.inHouseInterior && !state.inMiningCave) {
            drawDayNightAndWeatherOverlay(
                phase = state.dayTimePhase,
                isRaining = state.isRaining,
                t = state.worldTime,
                viewW = viewW,
                viewH = viewH,
                camX = camX,
                camY = camY,
                zoom = zoom,
                litLamps = visibleLamps
            )
        }
    }
}

private fun DrawScope.drawTerrainAndBiomes(t: Float, atlas: GameSpriteAtlas) {
    val ox = WorldBounds.OX
    val oy = WorldBounds.OY

    // Rich hand-painted sunlit meadow base (seamless tiled texture — clean ground under trees & mining!)
    drawRect(
        brush = atlas.grassBrush,
        topLeft = Offset.Zero,
        size = Size(WorldBounds.WIDTH, WorldBounds.HEIGHT)
    )

    // Homestead warm sunlit highlight (Heart of Lembah Agung)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFB6EE7E).copy(alpha = 0.22f), Color(0xFF9BE06A).copy(alpha = 0.08f), Color.Transparent),
            center = Offset(1030f + ox, 347f + oy),
            radius = 340f
        ),
        topLeft = Offset(725f + ox, 110f + oy),
        size = Size(610f, 475f),
        cornerRadius = CornerRadius(64f, 64f)
    )
    // Soft painterly sunlit grass dapples around the village & meadow
    val dapples = listOf(
        Triple(440f + ox, 520f + oy, 220f),
        Triple(1420f + ox, 440f + oy, 200f),
        Triple(480f + ox, 1140f + oy, 240f),
        Triple(1380f + ox, 1280f + oy, 230f)
    )
    for ((dx, dy, dr) in dapples) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFBCEE7A).copy(alpha = 0.14f), Color.Transparent),
                center = Offset(dx, dy),
                radius = dr
            ),
            radius = dr,
            center = Offset(dx, dy)
        )
    }

    // Decorative wildflower tufts with swaying blades & golden stamens around Alun-Alun
    val flowers = listOf(
        Offset(830f + ox, 640f + oy) to Color(0xFFF6D55C),
        Offset(860f + ox, 665f + oy) to Color(0xFFFF8A65),
        Offset(910f + ox, 940f + oy) to Color(0xFFF7F2E4),
        Offset(1140f + ox, 975f + oy) to Color(0xFFF6D55C),
        Offset(1460f + ox, 700f + oy) to Color(0xFF80DEEA),
        Offset(770f + ox, 1080f + oy) to Color(0xFFFF8A65),
        Offset(1320f + ox, 1150f + oy) to Color(0xFFF6D55C),
        Offset(660f + ox, 420f + oy) to Color(0xFFF7F2E4)
    )
    val sway = sin(t * 2.2f) * 2.5f
    for ((pos, col) in flowers) {
        drawOval(Color(0xFF1A3D22).copy(alpha = 0.35f), Offset(pos.x - 14f, pos.y - 3f), Size(28f, 14f))
        drawCircle(Color(0xFF2D6638), radius = 12f, center = pos)
        drawLine(Color(0xFF4CA855), Offset(pos.x - 8f, pos.y + 3f), Offset(pos.x - 12f + sway, pos.y - 10f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFF5DC464), Offset(pos.x + 8f, pos.y + 3f), Offset(pos.x + 11f + sway, pos.y - 9f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        drawCircle(col, radius = 4.6f, center = Offset(pos.x - 5f + sway, pos.y - 4f))
        drawCircle(Color(0xFFFFF59D), radius = 1.6f, center = Offset(pos.x - 5f + sway, pos.y - 4f))
        drawCircle(col, radius = 4.2f, center = Offset(pos.x + 5f + sway, pos.y + 2f))
        drawCircle(Color(0xFFFFF59D), radius = 1.5f, center = Offset(pos.x + 5f + sway, pos.y + 2f))
        drawCircle(col.copy(alpha = 0.9f), radius = 3.6f, center = Offset(pos.x + 1f + sway * 0.8f, pos.y - 8f))
    }

    // Perimeter valley stone border
    drawRect(
        color = Color(0xFF203827).copy(alpha = 0.45f),
        topLeft = Offset(12f, 12f),
        size = Size(WorldBounds.WIDTH - 24f, WorldBounds.HEIGHT - 24f),
        style = Stroke(width = 16f)
    )
}

private fun DrawScope.drawOutOfBoundsBackdrop(
    camX: Float,
    camY: Float,
    visibleW: Float,
    visibleH: Float,
    mapW: Float,
    mapH: Float,
    inEstate: Boolean,
    t: Float,
    atlas: GameSpriteAtlas
) {
    val seesOutside = camX < 0f || camY < 0f || (camX + visibleW) > mapW || (camY + visibleH) > mapH
    if (!seesOutside) return

    val pad = 120f
    val left = camX - pad
    val top = camY - pad
    val w = visibleW + pad * 2f
    val h = visibleH + pad * 2f

    // Warm earthy/meadow land continuing seamlessly outside playable borders
    drawRect(
        color = Color(0xFF6B5A42),
        topLeft = Offset(left, top),
        size = Size(w, h)
    )
    drawRect(
        brush = atlas.grassBrush,
        topLeft = Offset(left, top),
        size = Size(w, h),
        alpha = 0.48f
    )

    // For Valley southern coast (Teluk Senja & Pantai Zamrud: x < 7350, y >= 9050), extend open ocean water!
    if (!inEstate && (camY + visibleH) > 8950f && camX < 7450f) {
        val seaTop = 9050f
        val seaRight = 7350f
        val drawLeft = minOf(left, -pad)
        val drawW = (seaRight - drawLeft).coerceAtLeast(0f)
        val drawH = ((camY + visibleH + pad) - seaTop).coerceAtLeast(0f)
        if (drawW > 0f && drawH > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2187A3), Color(0xFF166480), Color(0xFF0E4963)),
                    startY = seaTop,
                    endY = seaTop + 900f
                ),
                topLeft = Offset(drawLeft, seaTop),
                size = Size(drawW, drawH)
            )
            // Gentle drifting ocean wave crests
            val waveCol = Color(0xFF9BE7F5).copy(alpha = 0.28f)
            val startRow = ((maxOf(seaTop + 40f, camY) - seaTop) / 110f).toInt().coerceAtLeast(0)
            val endRow = (((camY + visibleH + 80f) - seaTop) / 110f).toInt().coerceAtMost(24)
            for (r in startRow..endRow) {
                val wy = seaTop + 50f + r * 110f
                val startCol = (maxOf(drawLeft, camX - 180f) / 240f).toInt()
                val endCol = (minOf(seaRight - 60f, camX + visibleW + 120f) / 240f).toInt()
                for (c in startCol..endCol) {
                    val wx = c * 240f + ((r and 1) * 110f) + sin(t * 1.4f + r * 0.9f + c) * 18f
                    if (wx + 70f < seaRight) {
                        drawLine(
                            color = waveCol,
                            start = Offset(wx, wy),
                            end = Offset(wx + 64f, wy),
                            strokeWidth = 3.5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawFrontierClouds(
    camX: Float,
    camY: Float,
    visibleW: Float,
    visibleH: Float,
    mapW: Float,
    mapH: Float,
    t: Float
) {
    // Only draw clouds when the viewport is near or outside the playable map boundary
    val margin = 90f
    val nearEdge = camX < margin || camY < margin || (camX + visibleW) > (mapW - margin) || (camY + visibleH) > (mapH - margin)
    if (!nearEdge) return

    val cellSize = 270f
    val minCol = ((camX - 240f) / cellSize).toInt()
    val maxCol = ((camX + visibleW + 240f) / cellSize).toInt()
    val minRow = ((camY - 220f) / cellSize).toInt()
    val maxRow = ((camY + visibleH + 220f) / cellSize).toInt()

    val cloudShadow = Color(0xFFB8C9D4)
    val cloudBody = Color(0xFFF6F4EC)
    val cloudHighlight = Color(0xFFFFFFFF)

    for (row in minRow..maxRow) {
        for (col in minCol..maxCol) {
            val hash = ((row * 73856093) xor (col * 19349663)) and 0x7FFFFFFF
            val jitterX = ((hash % 110) - 55).toFloat()
            val jitterY = (((hash / 113) % 110) - 55).toFloat()
            val drift = sin(t * 0.22f + (hash % 62) * 0.1f) * 26f
            val cx = col * cellSize + cellSize * 0.5f + jitterX + drift
            val cy = row * cellSize + cellSize * 0.5f + jitterY

            // Skip cells comfortably inside playable map so gameplay stays 100% unobstructed!
            val outsideX = if (cx < 0f) -cx else if (cx > mapW) cx - mapW else 0f
            val outsideY = if (cy < 0f) -cy else if (cy > mapH) cy - mapH else 0f
            val outDist = maxOf(outsideX, outsideY)
            if (outDist < 10f) continue

            // Keep some natural gaps (~25% skipped) so land/ocean underneath peeks clearly through!
            if ((hash % 4) == 0 && outDist < 260f) continue

            val depthAlpha = (0.34f + (outDist / 380f).coerceIn(0f, 0.34f))
            val rMain = 76f + (hash % 36).toFloat()

            // Soft 3-puff cloud cluster (semi-transparent so ground/sea below remains visible)
            drawOval(
                color = cloudShadow.copy(alpha = depthAlpha * 0.42f),
                topLeft = Offset(cx - rMain * 1.15f, cy - rMain * 0.28f),
                size = Size(rMain * 2.3f, rMain * 0.92f)
            )
            drawCircle(
                color = cloudBody.copy(alpha = depthAlpha * 0.85f),
                radius = rMain * 0.78f,
                center = Offset(cx - rMain * 0.55f, cy + 4f)
            )
            drawCircle(
                color = cloudBody.copy(alpha = depthAlpha * 0.88f),
                radius = rMain * 0.82f,
                center = Offset(cx + rMain * 0.52f, cy + 6f)
            )
            drawCircle(
                color = cloudHighlight.copy(alpha = depthAlpha * 0.92f),
                radius = rMain * 0.92f,
                center = Offset(cx, cy - rMain * 0.16f)
            )
        }
    }
}

private fun DrawScope.drawVillageRoads(atlas: GameSpriteAtlas) {
    val ox = WorldBounds.OX
    val oy = WorldBounds.OY
    val roadShadow = Color(0xFF284227).copy(alpha = 0.30f)
    val roadBorder = Color(0xFF8C6E45)
    val roadInnerTrim = Color(0xFFE6D0A3).copy(alpha = 0.32f)

    // Main North-South avenue from House to Village Plaza
    drawRoundRect(roadShadow, Offset(966f + ox, 416f + oy), Size(108f, 468f), CornerRadius(34f, 34f))
    drawRoundRect(roadBorder, Offset(972f + ox, 420f + oy), Size(96f, 460f), CornerRadius(30f, 30f))
    drawRoundRect(atlas.cobbleBrush, Offset(980f + ox, 426f + oy), Size(80f, 448f), CornerRadius(26f, 26f))

    // Northern scenic avenues looping left & right of Gerbang Wilayahku up into Bukit Kincir Utara
    drawRoundRect(roadShadow, Offset(770f + ox, -44f + oy), Size(80f, 398f), CornerRadius(26f, 26f))
    drawRoundRect(roadBorder, Offset(776f + ox, -40f + oy), Size(68f, 390f), CornerRadius(22f, 22f))
    drawRoundRect(atlas.cobbleBrush, Offset(782f + ox, -34f + oy), Size(56f, 378f), CornerRadius(18f, 18f))
    drawRoundRect(roadShadow, Offset(1204f + ox, -44f + oy), Size(80f, 398f), CornerRadius(26f, 26f))
    drawRoundRect(roadBorder, Offset(1210f + ox, -40f + oy), Size(68f, 390f), CornerRadius(22f, 22f))
    drawRoundRect(atlas.cobbleBrush, Offset(1216f + ox, -34f + oy), Size(56f, 378f), CornerRadius(18f, 18f))

    // East-West grand road connecting Taman Sakura Barat, Alun-Alun, Trade Board, and Pier
    drawRoundRect(roadShadow, Offset(-4f + ox, 754f + oy), Size(1608f, 100f), CornerRadius(36f, 36f))
    drawRoundRect(roadBorder, Offset(0f + ox, 760f + oy), Size(1600f, 88f), CornerRadius(32f, 32f))
    drawRoundRect(atlas.cobbleBrush, Offset(6f + ox, 768f + oy), Size(1588f, 72f), CornerRadius(26f, 26f))

    // Expanded Grand Village Plaza Cobblestone Courtyard (wide & spacious!)
    drawRoundRect(roadShadow, Offset(572f + ox, 492f + oy), Size(1056f, 836f), CornerRadius(62f, 62f))
    drawRoundRect(roadBorder, Offset(580f + ox, 500f + oy), Size(1040f, 820f), CornerRadius(58f, 58f))
    drawRoundRect(atlas.cobbleBrush, Offset(594f + ox, 514f + oy), Size(1012f, 792f), CornerRadius(52f, 52f))
    drawRoundRect(roadInnerTrim, Offset(600f + ox, 520f + oy), Size(1000f, 780f), CornerRadius(48f, 48f), style = Stroke(3f))
    // Ornate Nusantara Stone Mandala Medallion at the heart of Alun-Alun
    val mCx = 1100f + ox
    val mCy = 900f + oy
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF2DFB4).copy(alpha = 0.24f), Color(0xFFCBB182).copy(alpha = 0.10f), Color.Transparent),
            center = Offset(mCx, mCy),
            radius = 150f
        ),
        radius = 150f,
        center = Offset(mCx, mCy)
    )
    drawCircle(Color(0xFFE5CE9E).copy(alpha = 0.62f), radius = 144f, center = Offset(mCx, mCy), style = Stroke(5.0f))
    drawCircle(Color(0xFF8C6E45).copy(alpha = 0.40f), radius = 136f, center = Offset(mCx, mCy), style = Stroke(2.0f))
    drawCircle(Color(0xFFE5CE9E).copy(alpha = 0.44f), radius = 96f, center = Offset(mCx, mCy), style = Stroke(3.2f))
    for (s in 0..7) {
        val a = s * (PI.toFloat() / 4f)
        drawLine(
            color = Color(0xFFE8D5A8).copy(alpha = 0.36f),
            start = Offset(mCx + cos(a) * 44f, mCy + sin(a) * 44f),
            end = Offset(mCx + cos(a) * 134f, mCy + sin(a) * 134f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFF5E3B8).copy(alpha = 0.48f),
            radius = 5.5f,
            center = Offset(mCx + cos(a) * 118f, mCy + sin(a) * 118f)
        )
    }

    // Trail to Forest & Quarry
    drawRoundRect(atlas.cobbleBrush, Offset(620f + ox, 315f + oy), Size(380f, 46f), CornerRadius(20f, 20f), alpha = 0.85f)
    drawRoundRect(atlas.cobbleBrush, Offset(1040f + ox, 315f + oy), Size(430f, 46f), CornerRadius(20f, 20f), alpha = 0.85f)
}

private fun DrawScope.drawLakeAndPier(t: Float, atlas: GameSpriteAtlas) {
    val ox = WorldBounds.OX
    val oy = WorldBounds.OY

    // Soft outer grass bank + warm sandy shore rim
    drawOval(
        color = Color(0xFF284F32).copy(alpha = 0.28f),
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X - 38f,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y - 38f
        ),
        size = Size((WorldBounds.LAKE_RADIUS_X + 38f) * 2f, (WorldBounds.LAKE_RADIUS_Y + 38f) * 2f)
    )
    drawOval(
        color = Color(0xFFD9C08B),
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X - 24f,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y - 24f
        ),
        size = Size((WorldBounds.LAKE_RADIUS_X + 24f) * 2f, (WorldBounds.LAKE_RADIUS_Y + 24f) * 2f)
    )
    // Hand-painted turquoise lake water texture + shallow-to-deep depth gradient + foam shore
    drawOval(
        brush = atlas.waterBrush,
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y
        ),
        size = Size(WorldBounds.LAKE_RADIUS_X * 2f, WorldBounds.LAKE_RADIUS_Y * 2f)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF0A4966).copy(alpha = 0.30f),
                Color(0xFF157A9E).copy(alpha = 0.10f),
                Color(0xFF80F2FF).copy(alpha = 0.16f)
            ),
            center = Offset(WorldBounds.LAKE_CENTER_X, WorldBounds.LAKE_CENTER_Y),
            radius = WorldBounds.LAKE_RADIUS_X
        ),
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y
        ),
        size = Size(WorldBounds.LAKE_RADIUS_X * 2f, WorldBounds.LAKE_RADIUS_Y * 2f)
    )
    val foamPulse = 0.32f + 0.16f * sin(t * 2.2f)
    drawOval(
        color = Color(0xFFE0F7FA).copy(alpha = foamPulse),
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X + 6f,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y + 6f
        ),
        size = Size((WorldBounds.LAKE_RADIUS_X - 6f) * 2f, (WorldBounds.LAKE_RADIUS_Y - 6f) * 2f),
        style = Stroke(width = 4.5f)
    )
    // Drifting sunlit water caustics across the turquoise lake
    for (c in 0..4) {
        val cxC = WorldBounds.LAKE_CENTER_X - 115f + (c % 3) * 110f + sin(t * 0.9f + c * 1.5f) * 18f
        val cyC = WorldBounds.LAKE_CENTER_Y - 52f + (c / 3) * 105f + cos(t * 0.8f + c * 1.1f) * 10f
        val ca = 0.14f + 0.08f * sin(t * 1.9f + c * 1.7f)
        drawOval(
            color = Color(0xFFB2F5FF).copy(alpha = ca),
            topLeft = Offset(cxC - 34f, cyC - 11f),
            size = Size(68f, 22f),
            style = Stroke(width = 2.2f)
        )
    }
    // Shimmering sunlit 4-point diamond water sparkles
    for (i in 0..5) {
        val spAlpha = (0.20f + 0.65f * sin(t * 3.1f + i * 1.4f)).coerceIn(0f, 1f)
        val sx = WorldBounds.LAKE_CENTER_X - 110f + (i % 3) * 110f + sin(t + i) * 10f
        val sy = WorldBounds.LAKE_CENTER_Y - 65f + (i / 3) * 120f
        val gl = 5.5f + spAlpha * 3.5f
        drawLine(Color.White.copy(alpha = spAlpha * 0.78f), Offset(sx - gl, sy), Offset(sx + gl, sy), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = spAlpha * 0.78f), Offset(sx, sy - gl * 0.75f), Offset(sx, sy + gl * 0.75f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawCircle(Color.White.copy(alpha = spAlpha * 0.85f), radius = 2.2f, center = Offset(sx, sy))
    }

    // Animated water ripples & fish shadow
    val r1 = 22f + ((t * 20f) % 36f)
    val a1 = (1f - ((t * 20f) % 36f) / 36f) * 0.55f
    drawCircle(
        color = Color.White.copy(alpha = a1),
        radius = r1,
        center = Offset(1855f + ox, 1020f + oy),
        style = Stroke(3f)
    )
    val fishX = 1860f + ox + cos(t * 0.9f) * 75f
    val fishY = 1120f + oy + sin(t * 1.4f) * 40f
    drawOval(Color(0xFF104960).copy(alpha = 0.55f), Offset(fishX - 16f, fishY - 7f), Size(32f, 14f))

    // Floating Lily Pads & Cattails on the lake
    val lilyBob = sin(t * 1.8f) * 2.5f
    drawSprite(atlas.lakeLily, cx = 2040f + ox, bottomY = 1040f + oy + lilyBob, targetHeight = 82f)
    drawSprite(atlas.lakeLily, cx = 1790f + ox, bottomY = 1235f + oy - lilyBob, targetHeight = 74f, flipX = true)

    // Gently bobbing Wooden Rowboat with subtle water reflection ripple
    val boatBob = sin(t * 2.1f) * 3.5f
    val boatTilt = sin(t * 1.6f) * 2.4f
    drawOval(
        color = Color(0xFFE0F7FA).copy(alpha = 0.28f + 0.12f * sin(t * 2.4f)),
        topLeft = Offset(1910f + ox, 1146f + oy + boatBob * 0.5f),
        size = Size(90f, 34f),
        style = Stroke(width = 2.2f)
    )
    drawSprite(atlas.lakeBoat, cx = 1955f + ox, bottomY = 1175f + oy + boatBob, targetHeight = 86f, rotationDegrees = boatTilt)

    // Hand-Painted Wooden Fishing Dock extending onto the water + piling water shimmer
    drawOval(
        color = Color(0xFFE0F7FA).copy(alpha = 0.30f + 0.10f * sin(t * 2.2f)),
        topLeft = Offset(1642f + ox, 1020f + oy),
        size = Size(92f, 32f),
        style = Stroke(width = 2f)
    )
    drawSprite(atlas.lakeDock, cx = 1665f + ox, bottomY = 1048f + oy, targetHeight = 148f)
}

private fun DrawScope.drawEstateTerrain(houseLevel: Int, t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    val estW = EstateBounds.widthForHouseLevel(houseLevel)
    val estH = EstateBounds.heightForHouseLevel(houseLevel)
    val gateY = EstateBounds.exitGateY(houseLevel)

    // Expansive sunlit private meadow (expands with House Level Lv.1..12!)
    drawRect(
        brush = atlas.grassBrush,
        topLeft = Offset.Zero,
        size = Size(estW, estH)
    )
    // Gentle sunlit courtyard around the Player House (soft radial glow)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFBDF284).copy(alpha = 0.24f), Color(0xFF9BE06A).copy(alpha = 0.08f), Color.Transparent),
            center = Offset(1130f, 385f),
            radius = 300f
        ),
        topLeft = Offset(860f, 185f),
        size = Size(540f, 405f),
        cornerRadius = CornerRadius(56f, 56f)
    )
    // Cobblestone entrance walkway from South Exit Gate to House (with soft ground shadow & decorative flowerbeds)
    val roadBorder = Color(0xFF8C6E45)
    val roadLen = (gateY - 470f).coerceAtLeast(900f)
    drawRoundRect(Color(0xFF284227).copy(alpha = 0.26f), Offset(1050f, 466f), Size(100f, roadLen + 8f), CornerRadius(30f, 30f))
    drawRoundRect(roadBorder, Offset(1056f, 470f), Size(88f, roadLen), CornerRadius(26f, 26f))
    drawRoundRect(atlas.cobbleBrush, Offset(1064f, 476f), Size(72f, roadLen - 12f), CornerRadius(22f, 22f))
    val estSway = sin(t * 2.1f) * 2f
    for (fy in listOf(610f, 890f, 1170f)) {
        if (fy < gateY - 120f) {
            for (fx in listOf(1022f, 1178f)) {
                drawCircle(Color(0xFF2B6436), 11f, Offset(fx, fy))
                drawCircle(Color(0xFFFFD54F), 4f, Offset(fx - 4f + estSway, fy - 3f))
                drawCircle(Color(0xFFFF8A65), 3.6f, Offset(fx + 4f + estSway, fy + 2f))
            }
        }
    }

    // South Exit Gate Archway pad with warm pulsing golden welcome glow
    val gatePulse = 0.58f + 0.30f * sin(t * 2.8f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF2C14E).copy(alpha = 0.28f * gatePulse), Color.Transparent),
            center = Offset(EstateBounds.EXIT_GATE_X, gateY),
            radius = 155f
        ),
        topLeft = Offset(EstateBounds.EXIT_GATE_X - 155f, gateY - 72f),
        size = Size(310f, 144f)
    )
    drawRoundRect(
        color = Color(0xFF294D33).copy(alpha = 0.84f),
        topLeft = Offset(EstateBounds.EXIT_GATE_X - 115f, gateY - 38f),
        size = Size(230f, 76f),
        cornerRadius = CornerRadius(20f, 20f)
    )
    drawRoundRect(
        color = Color(0xFFF2C14E).copy(alpha = 0.72f + 0.28f * gatePulse),
        topLeft = Offset(EstateBounds.EXIT_GATE_X - 115f, gateY - 38f),
        size = Size(230f, 76f),
        cornerRadius = CornerRadius(20f, 20f),
        style = Stroke(width = 4f)
    )
    drawContext.canvas.nativeCanvas.drawText(
        "▼ GERBANG KELUAR (LEMBAH AGUNG) ▼",
        EstateBounds.EXIT_GATE_X,
        gateY + 9f,
        labelPaint
    )

    // Estate wooden/stone boundary fence
    drawRect(
        color = Color(0xFF6B4423),
        topLeft = Offset(24f, 24f),
        size = Size(estW - 48f, estH - 48f),
        style = Stroke(width = 18f)
    )
}

private fun DrawScope.drawPlacedPasturePenGround(pen: PlacedPasturePen, atlas: GameSpriteAtlas) {
    if (pen.penType == "pigeon") {
        // Pigeon dovecote has NO fence — just a subtle grassy/dirt clearing underneath
        drawOval(
            color = Color(0xFF7EC85A).copy(alpha = 0.24f),
            topLeft = Offset(pen.x - 76f, pen.y - 46f),
            size = Size(152f, 92f)
        )
        return
    }
    val halfW = EstateBounds.penHalfW(pen.penType)
    val halfH = EstateBounds.penHalfH(pen.penType)
    val left = pen.x - halfW
    val right = pen.x + halfW
    val top = pen.y - halfH
    val bottom = pen.y + halfH
    val w = halfW * 2f
    val h = halfH * 2f

    // Lush pasture floor
    drawRoundRect(
        color = Color(0xFF7EC85A).copy(alpha = 0.28f),
        topLeft = Offset(left + 6f, top + 6f),
        size = Size(w - 12f, h - 12f),
        cornerRadius = CornerRadius(20f, 20f)
    )
    // Clear dirt threshold at the bottom-center open entrance ("sela masuk")
    drawRoundRect(
        color = Color(0xFFC29B6B).copy(alpha = 0.62f),
        topLeft = Offset(pen.x - 42f, bottom - 22f),
        size = Size(84f, 40f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Back wooden fence along top edge
    val topSteps = if (w > 440f) 6 else 5
    val segStep = (w - 16f) / topSteps
    for (i in 0 until topSteps) {
        val fx = left + 8f + segStep * (i + 0.5f)
        drawSprite(atlas.fenceStraight, cx = fx, bottomY = top + 14f, targetHeight = 48f)
    }
    // Left & right side wooden rails + evenly spaced posts
    drawRect(Color(0xFF6E3F1C), Offset(left + 4f, top + 6f), Size(8f, h - 12f))
    drawRect(Color(0xFFA66B3B), Offset(left + 6f, top + 6f), Size(4f, h - 12f))
    drawRect(Color(0xFF6E3F1C), Offset(right - 12f, top + 6f), Size(8f, h - 12f))
    drawRect(Color(0xFFA66B3B), Offset(right - 10f, top + 6f), Size(4f, h - 12f))

    val sideSteps = if (h > 300f) 5 else 4
    val yStep = (h - 24f) / sideSteps
    for (i in 0..sideSteps) {
        val fy = top + 14f + yStep * i
        drawSprite(atlas.fencePost, cx = left + 8f, bottomY = fy, targetHeight = 46f)
        drawSprite(atlas.fencePost, cx = right - 8f, bottomY = fy, targetHeight = 46f)
    }
}

private fun DrawScope.drawPlacedFarmPlots(
    plots: List<FarmPlotState>,
    hasWindmill: Boolean,
    nowMs: Long,
    t: Float,
    timerPaint: Paint,
    atlas: GameSpriteAtlas
) {
    val speedMult = if (hasWindmill) 1.25f else 1.0f
    for (plot in plots) {
        val px = plot.x
        val py = plot.y
        val soilSprite = if (plot.watered) atlas.soilWet else atlas.soilDry
        drawSprite(soilSprite, cx = px, bottomY = py + 38f, targetHeight = 76f)

        if (plot.stage > 0) {
            val sway = sin(t * 3f + plot.plotIndex) * 2.5f
            val cropDef = GameCatalog.cropBySeedId[plot.cropId]
            val cropSprite = when (plot.cropId) {
                "wheat_seed" -> atlas.cropWheat
                "carrot_seed" -> atlas.cropCarrot
                "pumpkin_seed" -> atlas.cropPumpkin
                "tomato_seed" -> atlas.cropTomato
                else -> atlas.getItemBitmap(cropDef?.harvestItemId) ?: atlas.cropWheat
            }
            when (plot.stage) {
                1 -> {
                    for (dx in listOf(-14f, 0f, 14f)) {
                        drawCircle(Color(0xFF43A047), 6f, Offset(px + dx, py + 4f))
                        drawCircle(Color(0xFF76FF9A), 4f, Offset(px + dx, py + 1f))
                    }
                }
                2 -> {
                    drawSprite(cropSprite, px + sway * 0.5f, py + 22f, targetHeight = 46f, alpha = 0.92f)
                }
                3 -> {
                    drawSprite(cropSprite, px + sway, py + 24f, targetHeight = 68f)
                    val pulse = 0.55f + 0.45f * sin(t * 5f + plot.plotIndex)
                    drawCircle(Color(0xFFFFF3B0).copy(alpha = pulse), 5.5f, Offset(px + 22f, py - 26f))
                }
            }

            // Live Farm Growth Timer Badge directly on each planted plot!
            val timerLabel = if (plot.stage >= 3) {
                "SIAP!"
            } else if (cropDef != null) {
                val waterMult = if (plot.watered) 1.75f else 1.0f
                val effectiveSec = (cropDef.growthSeconds / (speedMult * waterMult)).coerceAtLeast(5f)
                val elapsedSec = ((nowMs - plot.plantedAtMs) / 1000f).coerceAtLeast(0f)
                val remSec = kotlin.math.ceil((effectiveSec - elapsedSec).toDouble()).toInt().coerceAtLeast(1)
                val mins = remSec / 60
                val secs = remSec % 60
                "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
            } else ""

            if (timerLabel.isNotEmpty()) {
                val pillW = if (plot.stage >= 3) 64f else 68f
                val pillTop = py + 20f
                drawRoundRect(
                    color = if (plot.stage >= 3) Color(0xFF1F6E3D).copy(alpha = 0.92f) else Color(0xFF2B1C10).copy(alpha = 0.86f),
                    topLeft = Offset(px - pillW / 2f, pillTop),
                    size = Size(pillW, 22f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                timerPaint.color = if (plot.stage >= 3) android.graphics.Color.parseColor("#FFFFE57F") else android.graphics.Color.parseColor("#FFFFF8E1")
                drawContext.canvas.nativeCanvas.drawText(timerLabel, px, pillTop + 17f, timerPaint)
                timerPaint.color = android.graphics.Color.parseColor("#FFF2C14E")
            }
        }
    }
}

private fun DrawScope.drawEstatePlacementGhost(
    target: NearbyTarget.PlaceEstateItem,
    houseLevel: Int,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    val estW = EstateBounds.widthForHouseLevel(houseLevel)
    val estH = EstateBounds.heightForHouseLevel(houseLevel)
    val tx = target.worldX
    val ty = target.worldY
    val pulse = 0.45f + 0.25f * sin(t * 6f)
    val tint = if (target.canPlace) Color(0xFF3CCB7F) else Color(0xFFFF5252)

    val structId = GameCatalog.structureIdFromItemId(target.itemId)
    if (structId != null) {
        val structDef = GameCatalog.structures.firstOrNull { it.id == structId }
        val halfW = 54f
        val halfH = 44f
        drawRoundRect(
            color = tint.copy(alpha = 0.24f),
            topLeft = Offset(tx - halfW, ty - halfH),
            size = Size(halfW * 2f, halfH * 2f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.85f),
            topLeft = Offset(tx - halfW, ty - halfH),
            size = Size(halfW * 2f, halfH * 2f),
            cornerRadius = CornerRadius(16f, 16f),
            style = Stroke(width = 5f)
        )
        val previewSprite = when (structId) {
            "windmill" -> atlas.structWindmill
            "forge" -> atlas.structForge
            "wood_workshop" -> atlas.structWoodWorkshop
            "stone_workshop" -> atlas.structStoneWorkshop
            "watchtower" -> atlas.structWatchtower
            else -> atlas.structMonument
        }
        val previewH = when (structId) {
            "forge" -> 162f
            "wood_workshop", "stone_workshop" -> 208f
            else -> 134f
        }
        drawSprite(previewSprite, cx = tx, bottomY = ty + 34f, targetHeight = previewH, alpha = pulse)
        drawContext.canvas.nativeCanvas.drawText(
            if (target.canPlace) "Tekan A: Taruh ${structDef?.name ?: "Bangunan"} di Sini" else "Area Terhalang!",
            tx, ty - halfH - 14f, labelPaint
        )
    } else if (GameCatalog.isPenItem(target.itemId)) {
        val penType = GameCatalog.penTypeFromItemId(target.itemId) ?: "chicken"
        val halfW = EstateBounds.penHalfW(penType)
        val halfH = EstateBounds.penHalfH(penType)
        val left = tx - halfW
        val top = ty - halfH

        // Neat snap-to-grid ("kotak-kotak") overlay identical to Tanah Pertanian for easy alignment!
        val cell = EstateBounds.FARM_GRID_SIZE
        val half = cell / 2f
        for (gx in -4..4) {
            for (gy in -3..3) {
                val cx = tx + gx * cell
                val cy = ty + gy * cell
                if (cx < 120f || cx > estW - 120f || cy < 140f || cy > estH - 190f) continue
                val distFade = (1f - (kotlin.math.abs(gx) * 0.13f + kotlin.math.abs(gy) * 0.15f)).coerceIn(0.18f, 0.72f)
                drawRoundRect(
                    color = Color(0xFFFFF8DC).copy(alpha = 0.12f * distFade),
                    topLeft = Offset(cx - half + 2f, cy - half + 2f),
                    size = Size(cell - 4f, cell - 4f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFFFFF8DC).copy(alpha = 0.48f * distFade),
                    topLeft = Offset(cx - half + 2f, cy - half + 2f),
                    size = Size(cell - 4f, cell - 4f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2f)
                )
            }
        }

        drawRoundRect(
            color = tint.copy(alpha = 0.24f),
            topLeft = Offset(left, top),
            size = Size(halfW * 2f, halfH * 2f),
            cornerRadius = CornerRadius(20f, 20f)
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.85f),
            topLeft = Offset(left, top),
            size = Size(halfW * 2f, halfH * 2f),
            cornerRadius = CornerRadius(20f, 20f),
            style = Stroke(width = 6f)
        )
        val previewX = when (penType) {
            "pigeon" -> tx
            "sheep" -> tx - halfW + 126f
            "cow" -> tx - halfW + 120f
            "rabbit" -> tx - halfW + 114f
            else -> tx - halfW + 98f
        }
        val previewY = when (penType) {
            "pigeon" -> ty + 40f
            "sheep" -> ty - halfH + 154f
            "cow" -> ty - halfH + 152f
            "rabbit" -> ty - halfH + 140f
            else -> ty - halfH + 116f
        }
        drawSprite(atlas.penBuildingFor(penType), cx = previewX, bottomY = previewY, targetHeight = 156f, alpha = pulse)
        drawContext.canvas.nativeCanvas.drawText(
            if (target.canPlace) "Tekan A: Taruh ${GameCatalog.penLabel(penType)} di Sini" else "Area Terhalang!",
            tx, top - 14f, labelPaint
        )
    } else {
        // Neat snap-to-grid overlay ("kotak-kotak") around the target cell when holding Tanah Pertanian
        val cell = EstateBounds.FARM_GRID_SIZE
        val half = cell / 2f
        for (gx in -3..3) {
            for (gy in -2..2) {
                if (gx == 0 && gy == 0) continue
                val cx = tx + gx * cell
                val cy = ty + gy * cell
                if (cx < 120f || cx > estW - 120f || cy < 140f || cy > estH - 190f) continue
                val distFade = (1f - (kotlin.math.abs(gx) * 0.16f + kotlin.math.abs(gy) * 0.18f)).coerceIn(0.22f, 0.78f)
                drawRoundRect(
                    color = Color(0xFFFFF8DC).copy(alpha = 0.14f * distFade),
                    topLeft = Offset(cx - half + 2f, cy - half + 2f),
                    size = Size(cell - 4f, cell - 4f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFFFFF8DC).copy(alpha = 0.55f * distFade),
                    topLeft = Offset(cx - half + 2f, cy - half + 2f),
                    size = Size(cell - 4f, cell - 4f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2.2f)
                )
            }
        }
        // Highlighted active snap cell
        drawRoundRect(
            color = tint.copy(alpha = 0.30f),
            topLeft = Offset(tx - half + 1f, ty - half + 1f),
            size = Size(cell - 2f, cell - 2f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.95f),
            topLeft = Offset(tx - half + 1f, ty - half + 1f),
            size = Size(cell - 2f, cell - 2f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 5f)
        )
        drawSprite(atlas.soilDry, cx = tx, bottomY = ty + 38f, targetHeight = 76f, alpha = pulse + 0.2f)
        drawContext.canvas.nativeCanvas.drawText(
            if (target.canPlace) "Tekan A: Taruh Tanah di Sini" else "Area Terhalang!",
            tx, ty - 48f, labelPaint
        )
    }
}

private fun DrawScope.drawMainWorldEstateGate(
    unlocked: Boolean,
    houseLevel: Int,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    val cx = WorldBounds.HOUSE_X
    val cy = WorldBounds.HOUSE_Y
    val lv = if (unlocked) houseLevel.coerceIn(1, 12) else 1
    val sprite = atlas.getHouseBitmap(lv)
    val height = (150f + (lv - 1) * 12f).coerceAtMost(282f)
    val bottomY = cy + 62f

    drawBuildingFoundation(cx, bottomY - height * 0.22f, width = height * 0.86f, height = 30f)
    drawSprite(sprite, cx = cx, bottomY = bottomY, targetHeight = height, alpha = if (unlocked) 1f else 0.85f)

    if (unlocked) {
        val pulse = 0.35f + 0.30f * sin(t * 3.5f)
        drawCircle(Color(0xFFF2C14E).copy(alpha = pulse), 22f, Offset(cx, bottomY - 12f))
    }

    val gateLabel = if (unlocked) "Gerbang Wilayahku (Lv.$lv) • Tekan A Masuk" else "Gerbang Wilayahku (Lv.10 • 10.000G)"
    drawContext.canvas.nativeCanvas.drawText(gateLabel, cx, bottomY + 28f, labelPaint)
}

private fun DrawScope.drawEstateHouse(level: Int, t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    val cx = EstateBounds.HOUSE_X
    val cy = EstateBounds.HOUSE_Y
    val lv = level.coerceIn(1, 12)
    val sprite = atlas.getHouseBitmap(lv)
    val height = (155f + (lv - 1) * 19f).coerceAtMost(365f)
    val bottomY = cy + 66f

    drawBuildingFoundation(cx, bottomY - height * 0.22f, width = height * 0.88f, height = 30f)
    drawSprite(sprite, cx = cx, bottomY = bottomY, targetHeight = height)

    if (lv >= 8) {
        val glow = 0.35f + 0.35f * sin(t * 3.5f)
        drawCircle(Color(0xFFFFF1A8).copy(alpha = glow), 20f, Offset(cx, cy - height * 0.65f))
    }

    val tierName = GameCatalog.houseTiers.firstOrNull { it.level == lv }?.name ?: "Rumah Lv.$lv"
    drawContext.canvas.nativeCanvas.drawText("$tierName (Lv.$lv)", cx, bottomY + 28f, labelPaint)
}

private fun DrawScope.drawEstateStructureSingle(
    id: String,
    name: String,
    x: Float,
    y: Float,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    val bottomY = y + 34f
    val isForge = id == "forge"
    val isWorkshop = id == "wood_workshop" || id == "stone_workshop"
    val targetH = when {
        isForge -> 162f
        isWorkshop -> 208f
        else -> 134f
    }
    drawBuildingFoundation(
        x,
        bottomY - if (isWorkshop) 12f else 18f,
        width = when {
            isWorkshop -> 236f
            isForge -> 116f
            else -> 92f
        },
        height = when {
            isWorkshop -> 22f
            isForge -> 26f
            else -> 24f
        }
    )
    val sprite = when (id) {
        "windmill" -> atlas.windmillFrames[(t * 8f).toInt() and 7]
        "forge" -> atlas.structForge
        "wood_workshop" -> {
            val frames = atlas.woodWorkshopFrames
            frames[((t * 4.5f).toInt() % frames.size + frames.size) % frames.size]
        }
        "stone_workshop" -> {
            val frames = atlas.stoneWorkshopFrames
            frames[((t * 4.5f).toInt() % frames.size + frames.size) % frames.size]
        }
        "watchtower" -> atlas.watchtowerFrames[(t * 7f).toInt() and 7]
        else -> atlas.structMonument
    }
    drawSprite(sprite, cx = x, bottomY = bottomY, targetHeight = targetH)
    if (isForge) {
        // Animated chimney smoke only — the forge building itself stays completely still
        val chimneyX = x + 16f
        val chimneyY = bottomY - targetH * 0.78f
        for (i in 0..3) {
            val phase = ((t * 0.55f + i * 0.25f) % 1f)
            val puffX = chimneyX + sin(t * 2.2f + i * 1.7f) * (6f + phase * 12f) + phase * 10f
            val puffY = chimneyY - phase * 58f
            val radius = 7f + phase * 14f
            val alpha = (1f - phase) * 0.48f
            drawCircle(
                color = Color(0xFFD9D6CE).copy(alpha = alpha),
                radius = radius,
                center = Offset(puffX, puffY)
            )
        }
    }
    if (id == "monument") {
        drawCircle(Color(0xFFE0C8FF).copy(alpha = 0.30f + 0.25f * sin(t * 4f)), 32f, Offset(x, y - 34f))
    }
    drawContext.canvas.nativeCanvas.drawText(name, x, bottomY + 22f, labelPaint)
}

private fun DrawScope.drawTradeStall(labelPaint: Paint, atlas: GameSpriteAtlas) {
    val tx = WorldBounds.TRADE_BOARD_X
    val ty = WorldBounds.TRADE_BOARD_Y
    val bottomY = ty + 42f
    drawBuildingFoundation(tx, bottomY - 28f, width = 136f, height = 30f)
    drawSprite(atlas.structMarket, cx = tx, bottomY = bottomY, targetHeight = 162f)
    drawContext.canvas.nativeCanvas.drawText("Pasar Trade", tx, bottomY + 24f, labelPaint)
}

private fun addWorldDecorProps(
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
    val ox = WorldBounds.OX
    val oy = WorldBounds.OY
    fun vis(x: Float, y: Float) = x in cullMinX..cullMaxX && y in cullMinY..cullMaxY

    // 1. Crystal Quarry Mine Entrance & Tool Crate (North-East of Village)
    if (vis(1760f + ox, 185f + oy)) {
        depthQueue.add((185f + oy) to {
            drawBuildingFoundation(1760f + ox, 170f + oy, width = 148f, height = 48f)
            drawSprite(atlas.mineEntrance, cx = 1760f + ox, bottomY = 185f + oy, targetHeight = 148f)
            val caveGlow = 0.45f + 0.30f * sin(t * 3.0f)
            drawOval(
                color = Color(0xFF64E3FF).copy(alpha = 0.24f * caveGlow),
                topLeft = Offset(1760f + ox - 36f, 185f + oy - 14f),
                size = Size(72f, 24f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                "Gua Tambang",
                1760f + ox,
                185f + oy - 154f,
                labelPaint
            )
        })
    }
    if (vis(1655f + ox, 228f + oy)) {
        depthQueue.add((228f + oy) to {
            drawGroundedShadow(1655f + ox, 224f + oy, 54f, 18f, alpha = 0.38f)
            drawSprite(atlas.mineCrate, cx = 1655f + ox, bottomY = 228f + oy, targetHeight = 64f)
        })
    }

    // 2. Expanded Grand Village Plaza — Spacious Interactive Kiosks & Centerpiece Well
    if (vis(1100f + ox, 900f + oy)) {
        depthQueue.add((908f + oy) to {
            drawGroundedShadow(1100f + ox, 902f + oy, 86f, 30f, alpha = 0.42f)
            drawSprite(atlas.propWell, cx = 1100f + ox, bottomY = 908f + oy, targetHeight = 104f)
        })
    }
    if (vis(WorldBounds.WEAPON_STALL_X, WorldBounds.WEAPON_STALL_Y)) {
        val wx = WorldBounds.WEAPON_STALL_X
        val wy = WorldBounds.WEAPON_STALL_Y + 38f
        depthQueue.add(wy to {
            drawBuildingFoundation(wx, wy - 28f, width = 136f, height = 30f)
            drawSprite(atlas.stallWeapon, cx = wx, bottomY = wy, targetHeight = 160f)
            drawContext.canvas.nativeCanvas.drawText("Bengkel Senjata", wx, wy + 24f, labelPaint)
        })
    }
    if (vis(WorldBounds.SEED_STALL_X, WorldBounds.SEED_STALL_Y)) {
        val sx = WorldBounds.SEED_STALL_X
        val sy = WorldBounds.SEED_STALL_Y + 38f
        depthQueue.add(sy to {
            drawBuildingFoundation(sx, sy - 28f, width = 136f, height = 30f)
            drawSprite(atlas.stallProduce, cx = sx, bottomY = sy, targetHeight = 158f)
            drawContext.canvas.nativeCanvas.drawText("Kios Benih ∞", sx, sy + 24f, labelPaint)
        })
    }
    if (vis(WorldBounds.MAGIC_STALL_X, WorldBounds.MAGIC_STALL_Y)) {
        val mx = WorldBounds.MAGIC_STALL_X
        val my = WorldBounds.MAGIC_STALL_Y + 38f
        depthQueue.add(my to {
            drawBuildingFoundation(mx, my - 28f, width = 136f, height = 30f)
            drawSprite(atlas.stallMagic, cx = mx, bottomY = my, targetHeight = 160f)
            drawContext.canvas.nativeCanvas.drawText("Kios Ramuan ∞", mx, my + 24f, labelPaint)
        })
    }
    // Craftsman Workshops on lush green grass South of Alun-Alun (large, solid, flush on grass!)
    if (vis(WorldBounds.WOOD_WORKSHOP_X, WorldBounds.WOOD_WORKSHOP_Y)) {
        val wx = WorldBounds.WOOD_WORKSHOP_X
        val wy = WorldBounds.WOOD_WORKSHOP_Y + 42f
        depthQueue.add(wy to {
            val frames = atlas.woodWorkshopFrames
            val frame = frames[((t * 4.5f).toInt() % frames.size + frames.size) % frames.size]
            drawBuildingFoundation(wx, wy - 12f, width = 236f, height = 22f)
            drawSprite(frame, cx = wx, bottomY = wy, targetHeight = 208f)
            drawContext.canvas.nativeCanvas.drawText("Pondok Tukang Kayu", wx, wy + 24f, labelPaint)
        })
    }
    if (vis(WorldBounds.STONE_WORKSHOP_X, WorldBounds.STONE_WORKSHOP_Y)) {
        val sx = WorldBounds.STONE_WORKSHOP_X
        val sy = WorldBounds.STONE_WORKSHOP_Y + 42f
        depthQueue.add(sy to {
            val frames = atlas.stoneWorkshopFrames
            val frame = frames[((t * 4.5f).toInt() % frames.size + frames.size) % frames.size]
            drawBuildingFoundation(sx, sy - 12f, width = 236f, height = 22f)
            drawSprite(frame, cx = sx, bottomY = sy, targetHeight = 208f)
            drawContext.canvas.nativeCanvas.drawText("Pondok Tukang Batu", sx, sy + 24f, labelPaint)
        })
    }
    if (vis(WorldBounds.QUEST_BOARD_X, WorldBounds.QUEST_BOARD_Y)) {
        val qx = WorldBounds.QUEST_BOARD_X
        val qy = WorldBounds.QUEST_BOARD_Y + 34f
        depthQueue.add(qy to {
            drawGroundedShadow(qx, qy - 4f, 88f, 28f, alpha = 0.38f)
            drawSprite(atlas.propNoticeBoard, cx = qx, bottomY = qy, targetHeight = 114f)
            drawContext.canvas.nativeCanvas.drawText("Papan Misi", qx, qy + 24f, labelPaint)
        })
    }
    if (vis(715f + ox, 1236f + oy)) {
        depthQueue.add((1236f + oy) to {
            drawGroundedShadow(715f + ox, 1228f + oy, 134f, 40f, alpha = 0.42f)
            drawSprite(atlas.propWagon, cx = 715f + ox, bottomY = 1236f + oy, targetHeight = 118f)
        })
    }
    if (vis(1245f + ox, 1246f + oy)) {
        depthQueue.add((1246f + oy) to {
            drawGroundedShadow(1245f + ox, 1240f + oy, 78f, 26f, alpha = 0.38f)
            drawSprite(atlas.propProduceCrates, cx = 1245f + ox, bottomY = 1246f + oy, targetHeight = 74f)
        })
    }

    // 3. Crossroads Wooden Signposts (including West & North expansion gateways!)
    val signposts = listOf(
        Offset(560f + ox, 755f + oy),
        Offset(1660f + ox, 745f + oy),
        Offset(1110f + ox, 1365f + oy),
        Offset(160f + ox, 748f + oy),
        Offset(748f + ox, 85f + oy)
    )
    for (p in signposts) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawGroundedShadow(p.x, p.y - 4f, 34f, 12f, alpha = 0.36f)
            drawSprite(atlas.propSignpost, cx = p.x, bottomY = p.y, targetHeight = 76f)
        })
    }

    // 5. Biome-Themed Street Lamps framing Alun-Alun, Workshops, Gate, Quarry & Pier
    //    (OFF during Siang & Sore, LIT with localized illumination during Malam!)
    val villageLamps = listOf(
        // Royal Iron Lamps around Alun-Alun & Estate Gate
        Triple(880f + ox, 405f + oy, 2), Triple(1165f + ox, 405f + oy, 2),
        Triple(620f + ox, 540f + oy, 2), Triple(905f + ox, 540f + oy, 2), Triple(1285f + ox, 540f + oy, 2),
        Triple(620f + ox, 1110f + oy, 2), Triple(1255f + ox, 1110f + oy, 2),
        Triple(1570f + ox, 635f + oy, 2), Triple(1560f + ox, 1215f + oy, 2),
        // Wood Lamps beside Pondok Tukang Kayu, Fishing Pier & Hutan Rimba (dekat desa)
        Triple(790f + ox, 1520f + oy, 0), Triple(1140f + ox, 1520f + oy, 0),
        Triple(1625f + ox, 965f + oy, 0),
        Triple(420f + ox, 360f + oy, 0), Triple(260f + ox, 620f + oy, 0),
        Triple(440f + ox, 820f + oy, 0), Triple(260f + ox, 1180f + oy, 0),
        Triple(540f + ox, 1380f + oy, 0),
        // Stone Lamp beside Pondok Tukang Batu
        Triple(1545f + ox, 1520f + oy, 1),
        // Crystal Lamps at Crystal Quarry & Sovereign Monument
        Triple(1680f + ox, 265f + oy, 3), Triple(615f + ox, 905f + oy, 3)
    )
    for ((lx, ly, style) in villageLamps) {
        if (!vis(lx, ly)) continue
        if (isNight) visibleLamps.add(LitLampLight(lx, ly, style))
        depthQueue.add(ly to {
            drawGroundedShadow(lx, ly - 4f, 34f, 11f, alpha = 0.28f)
            drawSprite(atlas.lampBitmap(style, lit = isNight), cx = lx, bottomY = ly, targetHeight = 92f)
        })
    }

    // 6. Decorative Berry Bushes & Village Treasure Chest
    val bushes = listOf(Offset(825f + ox, 455f + oy), Offset(1220f + ox, 460f + oy), Offset(745f + ox, 870f + oy))
    for (p in bushes) {
        if (!vis(p.x, p.y)) continue
        depthQueue.add(p.y to {
            drawGroundedShadow(p.x, p.y - 4f, 58f, 18f, alpha = 0.34f)
            drawSprite(atlas.propBerryBush, cx = p.x, bottomY = p.y, targetHeight = 56f)
        })
    }
    if (vis(1152f + ox, 445f + oy)) {
        depthQueue.add((445f + oy) to {
            drawGroundedShadow(1152f + ox, 442f + oy, 46f, 16f, alpha = 0.40f)
            drawSprite(atlas.propChestOpen, cx = 1152f + ox, bottomY = 445f + oy, targetHeight = 52f)
        })
    }
}

private fun DrawScope.drawSovereignMonument(t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    val rx = WorldBounds.RANK_MONUMENT_X
    val ry = WorldBounds.RANK_MONUMENT_Y
    val bottomY = ry + 36f
    drawBuildingFoundation(rx, bottomY - 14f, width = 94f, height = 34f)
    drawSprite(atlas.structMonument, cx = rx, bottomY = bottomY, targetHeight = 128f)
    val pulse = 0.25f + 0.2f * sin(t * 3f)
    drawCircle(Color(0xFFF2C14E).copy(alpha = pulse), 26f, Offset(rx, ry - 32f))
    drawContext.canvas.nativeCanvas.drawText("Tugu Penguasa", rx, bottomY + 24f, labelPaint)
}

private fun DrawScope.drawResourceNode(node: ResourceNode, t: Float, atlas: GameSpriteAtlas) {
    val hitActive = node.shakeTimer > 0f
    val shake = if (hitActive) sin(node.shakeTimer * 58f) * 7f else 0f
    val hitTilt = if (hitActive) sin(node.shakeTimer * 52f) * 9f else 0f
    val x = node.x + shake
    val y = node.y

    if (node.isTree) {
        val sway = sin(t * 1.8f + node.x * 0.01f) * 2.0f
        val variantIdx = node.treeVariantIndex.coerceIn(0, atlas.newBiomeTrees.lastIndex)
        val treeSprite = atlas.newBiomeTrees[variantIdx]
        val treeH = when (node.kind) {
            ResourceNodeKind.PINE_TREE -> 144f
            ResourceNodeKind.OAK_TREE -> 142f
            else -> 156f
        }
        // Soft grounded canopy shadow for rich 3D depth on terrain
        drawGroundedShadow(cx = x, footY = y + 22f, width = 88f, height = 26f, alpha = 0.34f)
        drawSprite(
            bitmap = treeSprite,
            cx = x,
            bottomY = y + 26f,
            targetHeight = treeH,
            hitFlash = hitActive && node.shakeTimer > 0.14f,
            rotationDegrees = sway + hitTilt,
            scaleX = if (hitActive) 1.05f else 1f,
            scaleY = if (hitActive) 0.94f else 1f
        )
        // Flying leaf & wood chip particles when chopped!
        if (hitActive) {
            val p = (1f - node.shakeTimer / 0.28f).coerceIn(0f, 1f)
            for (i in 0..5) {
                val ang = -PI.toFloat() * 0.85f + i * 0.42f
                val dist = 16f + p * 44f
                val chipColor = if (i % 2 == 0) Color(0xFF63D471) else Color(0xFFD9A066)
                drawCircle(
                    color = chipColor.copy(alpha = (1f - p) * 0.92f),
                    radius = 5.5f * (1f - p) + 1.5f,
                    center = Offset(node.x + cos(ang) * dist, y - 22f + sin(ang) * dist + p * p * 26f)
                )
            }
        }
    } else {
        val rockSprite = when (node.kind) {
            ResourceNodeKind.STONE_ROCK -> atlas.rockStone
            ResourceNodeKind.GOLD_VEIN -> atlas.rockGold
            ResourceNodeKind.CRYSTAL_VEIN -> if ((node.x.toInt() % 2) == 0) atlas.rockCrystal else atlas.rockCrystalCyan
            else -> atlas.rockOre
        }
        // Subtle radiant ground aura beneath Crystal Veins
        if (node.kind == ResourceNodeKind.CRYSTAL_VEIN) {
            val cryPulse = 0.18f + 0.10f * sin(t * 3.0f + node.x * 0.02f)
            val cryCol = if ((node.x.toInt() % 2) == 0) Color(0xFFB888FF) else Color(0xFF64E3FF)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(cryCol.copy(alpha = cryPulse), Color.Transparent),
                    center = Offset(x, y + 12f),
                    radius = 48f
                ),
                topLeft = Offset(x - 48f, y - 14f),
                size = Size(96f, 52f)
            )
        }
        // Soft grounded contact shadow beneath rock/ore node
        drawGroundedShadow(cx = x, footY = y + 18f, width = 66f, height = 20f, alpha = 0.38f)
        drawSprite(
            bitmap = rockSprite,
            cx = x,
            bottomY = y + 22f,
            targetHeight = 78f,
            hitFlash = hitActive && node.shakeTimer > 0.14f,
            rotationDegrees = hitTilt * 0.6f,
            scaleX = if (hitActive) 1.06f else 1f,
            scaleY = if (hitActive) 0.93f else 1f
        )
        if (hitActive) {
            val p = (1f - node.shakeTimer / 0.28f).coerceIn(0f, 1f)
            for (i in 0..5) {
                val ang = i * (PI.toFloat() / 3f) + 0.25f
                val dist = 14f + p * 38f
                val sparkCol = if (node.kind == ResourceNodeKind.CRYSTAL_VEIN) Color(0xFF80F2FF) else Color(0xFFFFE082)
                val sx = node.x + cos(ang) * dist
                val sy = y - 14f + sin(ang) * dist
                drawCircle(sparkCol.copy(alpha = (1f - p) * 0.42f), 8f * (1f - p) + 2f, Offset(sx, sy))
                drawCircle(Color.White.copy(alpha = (1f - p) * 0.95f), 4.0f * (1f - p) + 1.2f, Offset(sx, sy))
            }
        }
        if (node.kind == ResourceNodeKind.CRYSTAL_VEIN || node.kind == ResourceNodeKind.GOLD_VEIN) {
            val shimmer = (0.25f + 0.70f * sin(t * 4.5f + node.x)).coerceIn(0f, 1f)
            val gx = x + 12f
            val gy = y - 22f
            val gl = 5f + shimmer * 5f
            val tint = if (node.kind == ResourceNodeKind.CRYSTAL_VEIN) Color(0xFFB8F6FF) else Color(0xFFFFF1A8)
            drawLine(tint.copy(alpha = shimmer * 0.85f), Offset(gx - gl, gy), Offset(gx + gl, gy), strokeWidth = 2f, cap = StrokeCap.Round)
            drawLine(tint.copy(alpha = shimmer * 0.85f), Offset(gx, gy - gl), Offset(gx, gy + gl), strokeWidth = 2f, cap = StrokeCap.Round)
            drawCircle(Color.White.copy(alpha = shimmer), 2.8f, Offset(gx, gy))
        }
    }

    // Mini beveled HP bar when partially damaged
    if (node.hp < node.maxHp) {
        val ratio = (node.hp.toFloat() / node.maxHp.toFloat()).coerceIn(0f, 1f)
        drawRoundRect(Color(0xE0101D16), Offset(x - 25f, y - 73f), Size(50f, 9f), CornerRadius(4.5f, 4.5f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF2E9E60), Color(0xFF5CE698)), startX = x - 24f, endX = x + 24f),
            topLeft = Offset(x - 23.5f, y - 71.5f),
            size = Size(47f * ratio, 6f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(Color(0x80FFFFFF), Offset(x - 25f, y - 73f), Size(50f, 9f), CornerRadius(4.5f, 4.5f), style = Stroke(1f))
    }
}

private fun DrawScope.drawDepletedStump(node: ResourceNode) {
    if (node.isTree) {
        drawOval(Color(0xFF5D3A1F), Offset(node.x - 14f, node.y + 8f), Size(28f, 16f))
        drawOval(Color(0xFFC49463), Offset(node.x - 10f, node.y + 10f), Size(20f, 10f))
    } else {
        drawOval(Color(0xFF4B525A).copy(alpha = 0.65f), Offset(node.x - 16f, node.y + 8f), Size(32f, 14f))
    }
}

private fun DrawScope.drawLivestock(anim: AnimalWorldPos, ready: Boolean, t: Float, atlas: GameSpriteAtlas) {
    // Pigeon hiding inside its coop for 3 seconds — do not draw outside!
    if (anim.animalType == "pigeon" && anim.pigeonState == 3) return

    // Small bounded phase offset (0..43f) so Float precision is NEVER lost!
    val phaseOffset = (anim.animalId.hashCode() and 0xFF) * 0.17f
    val phase = t * 6.5f + phaseOffset
    val isFlyingPigeon = anim.animalType == "pigeon" && (anim.pigeonState == 1 || anim.pigeonState == 2)
    val sheet = atlas.getAnimalSheet(anim.animalType)
    // Only apply artificial sine hop to legacy sprites; 6-frame sheets already have smooth leg/hop cycles!
    val hop = if (sheet == null && anim.isMoving && !isFlyingPigeon) kotlin.math.abs(sin(phase)) * 3.5f else 0f
    val x = anim.x
    val y = anim.y - hop - anim.altitude

    val shadowScale = (1f - (anim.altitude / 90f)).coerceIn(0.45f, 1f)
    val shadowW = when (anim.animalType) {
        "cow" -> 50f
        "sheep", "sheep_black" -> 42f
        "pigeon" -> 24f * shadowScale
        "rabbit" -> 28f
        else -> 34f
    }
    drawGroundedShadow(anim.x, anim.y + 15f, shadowW, 11f * shadowScale, alpha = 0.30f * shadowScale)

    if (anim.animalType == "chicken") {
        val frameIdx = ((t * 7.5f + phaseOffset).toInt() and 0x7FFFFFFF) % 4
        val (sprite, flipX) = if (anim.isMoving) {
            when (anim.facingDir) {
                AnimalFacing.DOWN -> atlas.chickenDownFrames[frameIdx] to false
                AnimalFacing.UP -> atlas.chickenUpFrames[frameIdx] to false
                AnimalFacing.RIGHT -> atlas.chickenRightFrames[frameIdx] to false
                AnimalFacing.LEFT -> atlas.chickenRightFrames[frameIdx] to true
            }
        } else {
            val peckIdx = ((t * 3.2f + phaseOffset).toInt() and 0x7FFFFFFF) % 2
            atlas.chickenPeckFrames[peckIdx] to !anim.facingRight
        }
        val h = 44f
        drawSprite(bitmap = sprite, cx = x, bottomY = y + 20f, targetHeight = h, flipX = flipX)
        return
    }

    if (sheet != null) {
        val speedFps = when {
            isFlyingPigeon -> 10.5f
            anim.animalType == "rabbit" && anim.isMoving -> 9.5f
            anim.animalType == "cow" && anim.isMoving -> 6.5f
            anim.isMoving -> 7.5f
            else -> 4.5f
        }
        val frameIdx = ((t * speedFps + phaseOffset).toInt() and 0x7FFFFFFF) % 6
        val (sprite, flipX) = when {
            isFlyingPigeon && sheet.fly.isNotEmpty() -> sheet.fly[frameIdx] to !anim.facingRight
            anim.isMoving -> when (anim.facingDir) {
                AnimalFacing.DOWN -> sheet.down[frameIdx] to false
                AnimalFacing.UP -> sheet.up[frameIdx] to false
                AnimalFacing.LEFT -> sheet.left[frameIdx] to false
                AnimalFacing.RIGHT -> sheet.right[frameIdx] to false
            }
            else -> sheet.eat[frameIdx] to !anim.facingRight
        }
        val h = when (anim.animalType) {
            "cow" -> 74f
            "sheep", "sheep_black" -> 56f
            "rabbit" -> 42f
            "pigeon" -> if (isFlyingPigeon) 46f else 36f
            else -> 54f
        }
        drawSprite(bitmap = sprite, cx = x, bottomY = y + 20f, targetHeight = h, flipX = flipX)
        return
    }

    val tilt = sin(phase) * 4f
    val (sprite, h) = when (anim.animalType) {
        "sheep" -> atlas.animalSheep to 54f
        else -> atlas.animalStag to 72f
    }
    drawSprite(
        bitmap = sprite,
        cx = x,
        bottomY = y + 20f,
        targetHeight = h,
        flipX = !anim.facingRight,
        rotationDegrees = tilt,
        scaleY = 1f + sin(phase * 2f) * 0.04f
    )
}

private fun DrawScope.drawPenRoofBadges(
    pens: List<PlacedPasturePen>,
    animals: List<com.example.data.LivestockState>,
    nowMs: Long,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    val firstPenId = pens.firstOrNull()?.penId
    for (pen in pens) {
        val penAnimals = animals.filter { it.penId == pen.penId || (it.penId.isBlank() && pen.penId == firstPenId) }
        if (penAnimals.isEmpty()) continue

        val (rx, baseRy) = EstateBounds.penRoofBadgePos(pen)
        val readyAnimals = penAnimals.filter { nowMs >= it.readyAtMs }

        if (readyAnimals.isNotEmpty()) {
            val bob = sin(t * 4.8f + pen.x * 0.02f) * 4.5f
            val ry = baseRy + bob

            // Determine distinct product icons ready in this pen (e.g., white & black wool for sheep pen!)
            val readyProductIds = readyAnimals
                .mapNotNull { GameCatalog.animalByType[it.animalType]?.productItemId }
                .distinct()
                .take(2)
            val isDualIcon = readyProductIds.size >= 2
            val pillW = if (isDualIcon) 118f else 90f
            val pillH = 68f

            // Outer glow
            drawRoundRect(
                color = Color(0xFFF2C14E).copy(alpha = 0.28f),
                topLeft = Offset(rx - pillW / 2f - 4f, ry - pillH / 2f - 4f),
                size = Size(pillW + 8f, pillH + 8f),
                cornerRadius = CornerRadius(20f, 20f)
            )
            // Main clickable badge card
            drawRoundRect(
                color = Color(0xFF14281D).copy(alpha = 0.90f),
                topLeft = Offset(rx - pillW / 2f, ry - pillH / 2f),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(17f, 17f)
            )
            drawRoundRect(
                color = Color(0xFF3CCB7F),
                topLeft = Offset(rx - pillW / 2f, ry - pillH / 2f),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(17f, 17f),
                style = Stroke(width = 3f)
            )

            // Draw item icon(s) inside top part of badge
            if (isDualIcon) {
                val bmp1 = atlas.getItemBitmap(readyProductIds[0])
                val bmp2 = atlas.getItemBitmap(readyProductIds[1])
                if (bmp1 != null) drawSprite(bmp1, cx = rx - 22f, bottomY = ry + 6f, targetHeight = 36f)
                if (bmp2 != null) drawSprite(bmp2, cx = rx + 22f, bottomY = ry + 6f, targetHeight = 36f)
            } else {
                val bmp = atlas.getItemBitmap(readyProductIds.firstOrNull())
                if (bmp != null) drawSprite(bmp, cx = rx, bottomY = ry + 7f, targetHeight = 38f)
            }

            // "SIAP!" + total count text right below the item icon
            val savedColor = labelPaint.color
            val savedSize = labelPaint.textSize
            labelPaint.color = android.graphics.Color.parseColor("#FF76FF9A")
            labelPaint.textSize = 19f
            drawContext.canvas.nativeCanvas.drawText("SIAP ×${readyAnimals.size}", rx, ry + 26f, labelPaint)
            labelPaint.color = savedColor
            labelPaint.textSize = savedSize
        } else {
            // Still processing — show countdown timer right above the coop roof!
            val minReadyAt = penAnimals.minOf { it.readyAtMs }
            val remSec = kotlin.math.ceil((minReadyAt - nowMs) / 1000.0).toInt().coerceAtLeast(1)
            val mins = remSec / 60
            val secs = remSec % 60
            val timerLabel = "%02d:%02d".format(mins, secs)

            val primaryProdId = GameCatalog.animalByType[penAnimals.first().animalType]?.productItemId
            val bmp = atlas.getItemBitmap(primaryProdId)
            val pillW = 94f
            val pillH = 34f
            val ry = baseRy + 12f

            drawRoundRect(
                color = Color(0xFF0E1B14).copy(alpha = 0.80f),
                topLeft = Offset(rx - pillW / 2f, ry - pillH / 2f),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = Color(0xFFF2C14E).copy(alpha = 0.72f),
                topLeft = Offset(rx - pillW / 2f, ry - pillH / 2f),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(width = 2f)
            )
            if (bmp != null) {
                drawSprite(bmp, cx = rx - 28f, bottomY = ry + 11f, targetHeight = 22f, alpha = 0.88f)
            }
            val savedColor = labelPaint.color
            val savedSize = labelPaint.textSize
            labelPaint.color = android.graphics.Color.parseColor("#FFFFF3B0")
            labelPaint.textSize = 19f
            drawContext.canvas.nativeCanvas.drawText(timerLabel, rx + 12f, ry + 7f, labelPaint)
            labelPaint.color = savedColor
            labelPaint.textSize = savedSize
        }
    }
}

private fun DrawScope.drawVillagerNpc(npc: NpcDef, t: Float, labelPaint: Paint, subPaint: Paint, atlas: GameSpriteAtlas) {
    val breathe = sin(t * 2.6f + npc.worldX * 0.02f)
    val x = npc.worldX
    val y = npc.worldY

    drawGroundedShadow(x, npc.worldY + 18f, 44f, 15f, alpha = 0.42f)
    val (sprite, tint) = when (npc.id) {
        "elder_arya" -> atlas.npcElder to null
        "smith_raka" -> atlas.npcSmith to null
        "merchant_sari" -> atlas.npcMerchant to null
        "angler_laras" -> atlas.npcMerchant to Color(0xFF3BB8D8).copy(alpha = 0.18f)
        else -> atlas.npcSmith to Color(0xFFD84339).copy(alpha = 0.16f)
    }
    drawSprite(
        bitmap = sprite,
        cx = x,
        bottomY = y + 24f,
        targetHeight = 82f,
        tintOverlay = tint,
        scaleX = 1f - breathe * 0.02f,
        scaleY = 1f + breathe * 0.028f
    )

    drawContext.canvas.nativeCanvas.drawText(npc.name, x, npc.worldY + 46f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText(npc.role, x, npc.worldY - 62f, subPaint)
}

private fun DrawScope.drawSantaClausNpc(t: Float, labelPaint: Paint, subPaint: Paint, atlas: GameSpriteAtlas) {
    val x = ChristmasEvent.SANTA_X
    val y = ChristmasEvent.SANTA_Y
    val breathe = sin(t * 2.8f)
    val glowPulse = 0.20f + 0.12f * sin(t * 3.6f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD54F).copy(alpha = glowPulse), Color.Transparent),
            center = Offset(x, y + 8f),
            radius = 68f
        ),
        radius = 68f,
        center = Offset(x, y + 8f)
    )
    drawGroundedShadow(x, y + 20f, 54f, 18f, alpha = 0.45f)
    drawSprite(
        bitmap = atlas.npcSanta,
        cx = x,
        bottomY = y + 26f,
        targetHeight = 96f,
        scaleX = 1f - breathe * 0.02f,
        scaleY = 1f + breathe * 0.028f
    )
    drawContext.canvas.nativeCanvas.drawText("Sinterklas", x, y + 48f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText("🎁 Tukar Kado Natal", x, y - 76f, subPaint)
}

private fun DrawScope.drawChristmasTreeProp(prop: ChristmasPropCoord, t: Float, atlas: GameSpriteAtlas) {
    val frames = atlas.christmasTreeFrames
    if (frames.isEmpty()) return
    val x = prop.x
    val y = prop.y
    val seed = (prop.x * 0.013f + prop.y * 0.017f)
    val frameIdx = ((t * 5.6f + seed * 7f).toInt().let { ((it % frames.size) + frames.size) % frames.size })
    val targetH = 210f * prop.scale
    val twinkle = 0.24f + 0.16f * sin(t * 5.2f + seed)

    // Warm festive ground glow & star top twinkle
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE082).copy(alpha = twinkle * 0.85f), Color.Transparent),
            center = Offset(x, y + 10f),
            radius = 96f * prop.scale
        ),
        radius = 96f * prop.scale,
        center = Offset(x, y + 10f)
    )
    drawGroundedShadow(x, y + 22f, 118f * prop.scale, 34f * prop.scale, alpha = 0.46f)
    drawSprite(
        bitmap = frames[frameIdx],
        cx = x,
        bottomY = y + 34f,
        targetHeight = targetH
    )
    // Top star shimmer halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF59D).copy(alpha = twinkle * 1.4f), Color.Transparent),
            center = Offset(x, y + 34f - targetH * 0.90f),
            radius = 34f * prop.scale
        ),
        radius = 34f * prop.scale,
        center = Offset(x, y + 34f - targetH * 0.90f)
    )
}

private fun DrawScope.drawSnowmanProp(prop: ChristmasPropCoord, t: Float, atlas: GameSpriteAtlas) {
    val x = prop.x
    val y = prop.y
    val seed = prop.x * 0.02f + prop.y * 0.015f
    val sway = sin(t * 2.1f + seed) * 1.4f
    val lanternGlow = 0.26f + 0.12f * sin(t * 4.5f + seed)
    drawGroundedShadow(x, y + 18f, 52f * prop.scale, 17f * prop.scale, alpha = 0.42f)
    // Warm glow around the snowman's handheld lantern
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFCA28).copy(alpha = lanternGlow), Color.Transparent),
            center = Offset(x - 26f * prop.scale, y - 14f * prop.scale),
            radius = 32f * prop.scale
        ),
        radius = 32f * prop.scale,
        center = Offset(x - 26f * prop.scale, y - 14f * prop.scale)
    )
    drawSprite(
        bitmap = atlas.propSnowman,
        cx = x,
        bottomY = y + 24f,
        targetHeight = 92f * prop.scale,
        rotationDegrees = sway
    )
}

private fun DrawScope.drawTargetRing(target: NearbyTarget, t: Float) {
    val pulse = 1f + 0.10f * sin(t * 5.5f)
    val isHostile = target is NearbyTarget.Monster || target is NearbyTarget.RaidBoss
    val ringRadius = (if (target is NearbyTarget.RaidBoss) 118f else 42f) * pulse
    val outerColor = if (isHostile) Color(0xFFFF5252) else Color(0xFFF2C14E)
    val fillColor = if (isHostile) Color(0xFFFF5252) else Color(0xFF3CCB7F)
    val cx = target.worldX
    val cy = target.worldY + 8f

    // Soft radial ground glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(fillColor.copy(alpha = 0.28f), fillColor.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(cx, cy),
            radius = ringRadius * 1.15f
        ),
        radius = ringRadius * 1.15f,
        center = Offset(cx, cy)
    )
    // Crisp inner ring + subtle compass ticks
    drawCircle(
        color = outerColor.copy(alpha = 0.65f),
        radius = ringRadius * 0.84f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.2f)
    )
    // 4 rotating segmented RPG target brackets with crisp specular glint
    val rotDeg = (t * (if (isHostile) 72f else 46f)) % 360f
    for (seg in 0..3) {
        val startA = rotDeg + seg * 90f
        drawArc(
            color = outerColor.copy(alpha = 0.94f),
            startAngle = startA,
            sweepAngle = 52f,
            useCenter = false,
            topLeft = Offset(cx - ringRadius, cy - ringRadius),
            size = Size(ringRadius * 2f, ringRadius * 2f),
            style = Stroke(width = 4.6f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.55f),
            startAngle = startA + 8f,
            sweepAngle = 18f,
            useCenter = false,
            topLeft = Offset(cx - ringRadius, cy - ringRadius),
            size = Size(ringRadius * 2f, ringRadius * 2f),
            style = Stroke(width = 1.6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawTeleportVfx(
    x: Float,
    y: Float,
    timer: Float,
    duration: Float,
    tier: Int,
    atlas: GameSpriteAtlas
) {
    val frames = atlas.getTeleportFxFrames(tier)
    if (frames.isEmpty()) return
    val dur = duration.coerceAtLeast(0.1f)
    val progress = (1f - (timer / dur)).coerceIn(0f, 0.999f)
    val frameIdx = (progress * frames.size).toInt().coerceIn(0, frames.lastIndex)

    // Soft elemental ground aura peaking at the teleport flash
    val glowColor = when (tier) {
        3 -> Color(0xFFFFD54F)
        2 -> Color(0xFFCE7BFF)
        else -> Color(0xFF64E3FF)
    }
    val peakAlpha = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = 0.34f * peakAlpha), Color.Transparent),
            center = Offset(x, y + 18f),
            radius = 92f
        ),
        radius = 92f,
        center = Offset(x, y + 18f)
    )

    // Calibrated specifically to player character proportions (player height = 118f, feet at y + 24f)
    drawSprite(
        bitmap = frames[frameIdx],
        cx = x,
        bottomY = y + 48f,
        targetHeight = 196f,
        alpha = 0.96f
    )
}

private fun DrawScope.drawPlayerCharacter(
    state: GameWorldUiState,
    labelPaint: Paint,
    subPaint: Paint,
    atlas: GameSpriteAtlas
) {
    val baseX = state.playerX
    val baseY = state.playerY
    val absX = kotlin.math.abs(state.facingX)
    val absY = kotlin.math.abs(state.facingY)
    val facingLeft = state.facingX < -0.15f
    val facingUp = absY > absX && state.facingY < -0.15f
    val facingDown = absY >= absX && state.facingY >= -0.15f
    val isMage = state.useMageClass

    val swingActive = state.swingTimer > 0f
    val maxSwing = when (state.heroAction) {
        HeroActionKind.SKILL -> 0.44f
        HeroActionKind.SKILL2 -> 1.0f
        HeroActionKind.FISH_CATCH -> 0.65f
        HeroActionKind.MINE, HeroActionKind.CHOP, HeroActionKind.FARM_HOE -> 0.44f
        HeroActionKind.FARM_WATER -> 0.50f
        else -> 0.32f
    }
    val swingProgress = if (swingActive) (1f - (state.swingTimer / maxSwing).coerceIn(0f, 1f)) else 0f
    val swingPeak = if (swingActive) sin(swingProgress * PI.toFloat()) else 0f
    val lungeX = if (state.heroAction == HeroActionKind.SWORD) state.facingX * 9f * swingPeak else 0f
    val lungeY = if (state.heroAction == HeroActionKind.SWORD) state.facingY * 5f * swingPeak else 0f

    val isFemaleSword = state.save.appearance.isFemaleSword
    val isMageChar = state.save.appearance.isMage
    val isSixFrameHero = isFemaleSword || isMageChar
    val walkIdx = (kotlin.math.abs((state.walkPhase * 1.15f).toInt())) % 4
    val walkIdx6 = (kotlin.math.abs((state.walkPhase * 1.45f).toInt())) % 6
    val equippedTier = state.save.appearance.equippedTier
    val tierFrames = if (!isSixFrameHero) atlas.getTierCharacterFrames(equippedTier) else null
    val sixFrames = when {
        isMageChar -> atlas.getMageSprites(equippedTier)
        isFemaleSword -> atlas.getFemaleSwordSprites(equippedTier)
        else -> null
    }

    fun DirectionalSpriteSheet.forFacing(): List<ImageBitmap> = when {
        facingUp -> up
        facingDown -> down
        facingLeft -> left
        else -> right
    }

    val skill2Casting = state.skill2.active && state.skill2.elapsed < state.skill2.castDuration
    val currentHeroSprite = if (sixFrames != null) {
        when {
            skill2Casting -> {
                val castP = (state.skill2.elapsed / state.skill2.castDuration).coerceIn(0f, 0.999f)
                val castIdx = (castP * 6f).toInt().coerceIn(0, 5)
                sixFrames.skill.forFacing()[castIdx]
            }
            state.fishing.active -> {
                // Clean standing pose for ALL characters (no baked-in sprite fishing line or fish!)
                sixFrames.run.forFacing()[0]
            }
            swingActive -> {
                val actionIdx6 = (swingProgress * 6f).toInt().coerceIn(0, 5)
                when (state.heroAction) {
                    HeroActionKind.SKILL -> sixFrames.skill.forFacing()[actionIdx6]
                    HeroActionKind.MINE -> sixFrames.mine.forFacing()[actionIdx6]
                    HeroActionKind.CHOP -> sixFrames.chop.forFacing()[actionIdx6]
                    HeroActionKind.FARM_HOE -> sixFrames.hoe.forFacing()[actionIdx6]
                    HeroActionKind.FARM_WATER, HeroActionKind.FARM_HARVEST -> sixFrames.harvest.forFacing()[actionIdx6]
                    HeroActionKind.FISH_CATCH -> sixFrames.run.forFacing()[0]
                    else -> sixFrames.fight.forFacing()[actionIdx6]
                }
            }
            state.moving -> sixFrames.run.forFacing()[walkIdx6]
            else -> sixFrames.run.forFacing()[0]
        }
    } else {
        val tf = tierFrames!!
        when {
            skill2Casting -> {
                val castP = (state.skill2.elapsed / state.skill2.castDuration).coerceIn(0f, 0.999f)
                val castIdx = when {
                    castP < 0.20f -> 0
                    castP < 0.44f -> 1
                    castP < 0.74f -> 2
                    castP < 0.90f -> 3
                    else -> 4
                }
                atlas.getTierSkill2CharSheet(equippedTier).forFacing()[castIdx]
            }
            state.playerHitFlash > 0.08f -> {
                tf.hurt
            }
            state.fishing.active -> {
                // Use clean standing pose without baked-in sprite fishing line (avoids duplicate line!)
                when {
                    facingUp -> tf.up[0]
                    facingDown -> tf.down[0]
                    facingLeft -> tf.left[1]
                    else -> tf.right[1]
                }
            }
            swingActive -> {
                val actionIdx = (swingProgress * 4f).toInt().coerceIn(0, 3)
                when (state.heroAction) {
                    HeroActionKind.SKILL -> tf.spin
                    HeroActionKind.MINE -> atlas.getTierActionSheet(equippedTier, TierActionKind.MINE).forFacing()[actionIdx]
                    HeroActionKind.CHOP -> atlas.getTierActionSheet(equippedTier, TierActionKind.CHOP).forFacing()[actionIdx]
                    HeroActionKind.FARM_HOE, HeroActionKind.FARM_HARVEST -> atlas.getTierActionSheet(equippedTier, TierActionKind.HOE).forFacing()[actionIdx]
                    HeroActionKind.FARM_WATER -> atlas.getTierActionSheet(equippedTier, TierActionKind.WATER).forFacing()[actionIdx]
                    HeroActionKind.FISH_CATCH -> when {
                        facingUp -> tf.up[0]
                        facingDown -> tf.down[0]
                        facingLeft -> tf.left[1]
                        else -> tf.right[1]
                    }
                    else -> {
                        when {
                            facingDown -> tf.attackDown[actionIdx]
                            facingLeft -> tf.attackLeft[actionIdx]
                            else -> tf.attackRight[actionIdx]
                        }
                    }
                }
            }
            state.moving -> {
                when {
                    facingUp -> tf.up[walkIdx]
                    facingDown -> tf.down[walkIdx]
                    facingLeft -> tf.left[walkIdx]
                    else -> tf.right[walkIdx]
                }
            }
            else -> {
                when {
                    facingUp -> tf.up[0]
                    facingDown -> tf.down[0]
                    facingLeft -> tf.left[1]
                    else -> tf.right[1]
                }
            }
        }
    }

    // Rock-steady upright walk (zero wobbly tilt/bounce, crisp 4-frame leg stride only!)
    val cx = baseX + lungeX
    val cy = baseY + lungeY

    // Animated Footstep Dust Puffs behind feet while moving
    if (state.moving) {
        val dustScale = if (state.sprinting) 1.35f else 1.0f
        for (i in 0..2) {
            val puffPhase = ((state.walkPhase * 0.45f + i * 0.33f) % 1f)
            val trailDist = 14f + puffPhase * 26f * dustScale
            val px = baseX - state.facingX * trailDist + sin(state.worldTime * 9f + i * 2f) * 4f
            val py = baseY + 18f - state.facingY * trailDist - puffPhase * 7f
            val alpha = (1f - puffPhase) * 0.45f
            val radius = (4f + puffPhase * 6f) * dustScale
            drawCircle(Color(0xFFE8DFC8).copy(alpha = alpha), radius, Offset(px, py))
        }
    }

    // Grounded contact shadow right under feet
    drawGroundedShadow(cx, cy + 20f, 52f, 16f, alpha = 0.46f)

    // Unified custom Fishing Rod, Curved Line (Tali), Detailed Bobber (Kumbul) & Animated Fish (Ikan) for ALL characters!
    val isFishCatchLeap = swingActive && state.heroAction == HeroActionKind.FISH_CATCH && state.fishing.lastCaughtFishId != null
    if (state.fishing.active) {
        val f = state.fishing
        val t = state.worldTime
        val isBiting = !f.isWaitingForBite
        val bobDx = f.castX - cx
        val bobDy = f.castY - cy
        val castDist = kotlin.math.hypot(bobDx, bobDy).coerceAtLeast(1f)
        val castUx = bobDx / castDist
        val castUy = bobDy / castDist

        val (handX, handY) = when {
            facingUp -> (cx + 10f) to (cy - 22f)
            facingDown -> (cx - 10f) to (cy - 14f)
            facingLeft -> (cx - 14f) to (cy - 18f)
            else -> (cx + 14f) to (cy - 18f)
        }
        // Rod bends dynamically toward the water when fish strikes or player reels!
        val bendFlex = if (isBiting) (if (f.isReeling) 14f else 8f) + sin(t * 16f) * 3.5f else sin(t * 2.2f) * 1.4f
        val rodTipX = handX + castUx * 50f
        val rodTipY = handY + castUy * 16f - 44f + bendFlex

        // Bobber motion: calm bob while waiting, lively dance + splashes during strike!
        val strikeShakeX = if (isBiting) sin(t * 15f) * 7.5f + cos(t * 9.5f) * 4.5f else sin(t * 1.8f) * 1.5f
        val strikeShakeY = if (isBiting) cos(t * 13f) * 4.5f + (if (f.isReeling) -2.5f else 3.5f) else sin(t * 3.2f) * 2.6f
        val bobX = f.castX + strikeShakeX
        val bobY = f.castY + strikeShakeY

        // 1. Expanding Water Ripples around Bobber
        val ripSpeed = if (isBiting) 32f else 15f
        for (ring in 0..1) {
            val phase = ((t * ripSpeed + ring * 11f) % 22f)
            val ripR = 8f + phase
            val ripA = (1f - phase / 22f).coerceIn(0f, 1f) * (if (isBiting) 0.72f else 0.48f)
            drawOval(
                color = Color.White.copy(alpha = ripA),
                topLeft = Offset(bobX - ripR, bobY - ripR * 0.42f),
                size = Size(ripR * 2f, ripR * 0.84f),
                style = Stroke(width = if (isBiting) 2.2f else 1.6f)
            )
        }

        // 2. Underwater Fish (Circling shadow while waiting -> Thrashing colored fish during strike!)
        val fishAccent = when (f.targetFishId) {
            "aether_carp" -> Color(0xFFB888FF)
            "spark_eel" -> Color(0xFF69D4F5)
            "golden_koi" -> Color(0xFFF49C36)
            else -> Color(0xFF4FB3D9)
        }
        if (!isBiting) {
            val waitFrac = (1f - (f.waitRemainingSec / f.totalWaitSec.coerceAtLeast(1f))).coerceIn(0f, 1f)
            val orbitR = 32f - waitFrac * 18f
            val orbitA = t * (1.4f + waitFrac * 1.2f)
            val fx = f.castX + cos(orbitA) * orbitR
            val fy = f.castY + sin(orbitA) * orbitR * 0.55f
            val swimAngle = orbitA + 1.57f
            drawProceduralFish(
                center = Offset(fx, fy),
                angleRad = swimAngle,
                bodyColor = Color(0xFF0A3342).copy(alpha = 0.42f + waitFrac * 0.22f),
                finColor = Color(0xFF06202B).copy(alpha = 0.35f),
                sizeScale = 0.85f,
                tailWag = sin(t * 7f) * 0.35f
            )
        } else {
            val dartAngle = t * 5.8f
            val fx = bobX + cos(dartAngle) * 14f
            val fy = bobY + sin(dartAngle * 1.3f) * 7f + 4f
            val heading = atan2(cos(dartAngle * 1.3f) * 9f, -sin(dartAngle) * 14f)
            drawProceduralFish(
                center = Offset(fx, fy),
                angleRad = heading,
                bodyColor = fishAccent.copy(alpha = 0.92f),
                finColor = Color.White.copy(alpha = 0.85f),
                sizeScale = 1.05f,
                tailWag = sin(t * 22f) * 0.55f
            )
            // White splash droplets around thrashing fish
            for (s in 0..3) {
                val sa = t * 9f + s * 1.57f
                val sr = 10f + ((t * 24f + s * 5f) % 14f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = 2.4f,
                    center = Offset(bobX + cos(sa) * sr, bobY - kotlin.math.abs(sin(sa)) * sr * 0.7f)
                )
            }
        }

        // 3. Crafted Wooden Fishing Rod (curved bamboo rod + reel spool)
        val rodCtrlX = (handX + rodTipX) * 0.5f - castUy * (if (isBiting) 6f else 2f)
        val rodCtrlY = (handY + rodTipY) * 0.5f - (if (isBiting) 14f else 6f)
        val rodPath = Path().apply {
            moveTo(handX, handY)
            quadraticTo(rodCtrlX, rodCtrlY, rodTipX, rodTipY)
        }
        drawPath(rodPath, Color(0xFF3E2312), style = Stroke(width = 6.0f, cap = StrokeCap.Round))
        drawPath(rodPath, Color(0xFF9E6B3B), style = Stroke(width = 3.6f, cap = StrokeCap.Round))
        // Small metallic fishing reel near handle
        val reelX = handX + (rodTipX - handX) * 0.22f
        val reelY = handY + (rodTipY - handY) * 0.22f + 3f
        drawCircle(Color(0xFF2B2D30), 4.2f, Offset(reelX, reelY))
        drawCircle(Color(0xFFD9C382), 2.4f, Offset(reelX, reelY))

        // 4. Curved Fishing Line (Tali Pancing) from Rod Tip to Bobber
        val lineSag = if (isBiting) (if (f.isReeling) 4f else 12f) else 22f
        val lineMidX = (rodTipX + bobX) * 0.5f
        val lineMidY = (rodTipY + bobY) * 0.5f + lineSag
        val linePath = Path().apply {
            moveTo(rodTipX, rodTipY)
            quadraticTo(lineMidX, lineMidY, bobX, bobY - 5f)
        }
        val lineColor = when {
            isBiting && f.isInGreenZone -> Color(0xFFFFF5B8)
            isBiting -> Color(0xFFFFD0CC)
            else -> Color(0xFFEAF7FF).copy(alpha = 0.88f)
        }
        drawPath(linePath, Color(0xFF0A1E28).copy(alpha = 0.45f), style = Stroke(width = 3.2f))
        drawPath(linePath, lineColor, style = Stroke(width = 1.9f))

        // 5. Detailed Classic Red-and-White Bobber (Kumbul) with antenna tip
        drawOval(
            color = Color(0xFF082430).copy(alpha = 0.42f),
            topLeft = Offset(bobX - 7f, bobY + 1f),
            size = Size(14f, 6f)
        )
        // Thin antenna stem on top of bobber
        drawLine(Color(0xFF2B1810), Offset(bobX, bobY - 12f), Offset(bobX, bobY - 4f), strokeWidth = 2.0f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFEB3B), 2.2f, Offset(bobX, bobY - 12f))
        // Bobber dark outline + red upper dome + white lower belly
        drawCircle(Color(0xFF241111), 6.6f, Offset(bobX, bobY - 1.5f))
        drawCircle(Color(0xFFE63946), 5.3f, Offset(bobX, bobY - 2.6f))
        drawCircle(Color.White, 4.2f, Offset(bobX, bobY + 0.8f))
        drawCircle(Color.White.copy(alpha = 0.75f), 1.6f, Offset(bobX - 1.8f, bobY - 3.6f))
    } else if (isFishCatchLeap) {
        // Leaping caught fish arcing out of the water toward the hero!
        val p = swingProgress.coerceIn(0f, 1f)
        val startX = state.fishing.lastCastX
        val startY = state.fishing.lastCastY
        val endX = cx + state.facingX * 26f
        val endY = cy - 26f
        val fx = startX + (endX - startX) * p
        val fy = startY + (endY - startY) * p - sin(p * Math.PI.toFloat()) * 78f
        val fishColor = when (state.fishing.lastCaughtFishId) {
            "aether_carp" -> Color(0xFFB888FF)
            "spark_eel" -> Color(0xFF69D4F5)
            "golden_koi" -> Color(0xFFF49C36)
            else -> Color(0xFF4FB3D9)
        }
        val leapAngle = atan2(endY - startY - cos(p * Math.PI.toFloat()) * 110f, endX - startX)
        drawProceduralFish(
            center = Offset(fx, fy),
            angleRad = leapAngle,
            bodyColor = fishColor,
            finColor = Color.White,
            sizeScale = 1.25f,
            tailWag = sin(state.worldTime * 28f) * 0.5f
        )
    }

    // Cosmetic Prestige Aura underneath hero (radial glow + pulsing ring + orbiting light motes)
    val wt = state.worldTime
    when (state.save.appearance.auraId) {
        "aura_leaf" -> {
            val p = 0.24f + 0.10f * sin(wt * 3.2f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3CCB7F).copy(alpha = p), Color.Transparent),
                    center = Offset(cx, cy + 18f),
                    radius = 44f
                ),
                topLeft = Offset(cx - 44f, cy - 2f),
                size = Size(88f, 40f)
            )
            drawOval(Color(0xFF5CE698).copy(alpha = 0.45f), Offset(cx - 34f, cy + 6f), Size(68f, 24f), style = Stroke(2.4f))
            for (i in 0..2) {
                val a = wt * 2.2f + i * (2f * PI.toFloat() / 3f)
                val ox = cx + cos(a) * 32f
                val oy = cy + 12f + sin(a) * 11f
                drawCircle(Color(0xFF5CE698).copy(alpha = 0.78f), 2.8f, Offset(ox, oy))
            }
        }
        "aura_gold" -> {
            val p = 0.30f + 0.12f * sin(wt * 3.8f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE082).copy(alpha = p), Color(0xFFF2C14E).copy(alpha = p * 0.45f), Color.Transparent),
                    center = Offset(cx, cy + 18f),
                    radius = 50f
                ),
                topLeft = Offset(cx - 50f, cy - 4f),
                size = Size(100f, 44f)
            )
            drawOval(Color(0xFFF2C14E).copy(alpha = 0.62f), Offset(cx - 36f, cy + 5f), Size(72f, 26f), style = Stroke(3.2f))
            for (i in 0..3) {
                val a = wt * 2.6f + i * (PI.toFloat() / 2f)
                val ox = cx + cos(a) * 35f
                val oy = cy + 10f + sin(a) * 12f
                drawCircle(Color(0xFFF2C14E).copy(alpha = 0.35f), 6f, Offset(ox, oy))
                drawCircle(Color(0xFFFFF8DC).copy(alpha = 0.90f), 2.6f, Offset(ox, oy))
            }
        }
        "aura_aether" -> {
            val p = 0.34f + 0.12f * sin(wt * 4.0f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFA77BFF).copy(alpha = p), Color(0xFF69D4F5).copy(alpha = p * 0.42f), Color.Transparent),
                    center = Offset(cx, cy + 18f),
                    radius = 56f
                ),
                topLeft = Offset(cx - 56f, cy - 6f),
                size = Size(112f, 48f)
            )
            drawOval(Color(0xFFA77BFF).copy(alpha = 0.68f), Offset(cx - 38f, cy + 4f), Size(76f, 28f), style = Stroke(3.4f))
            for (i in 0..4) {
                val a = wt * 3.0f + i * (2f * PI.toFloat() / 5f)
                val ox = cx + cos(a) * 38f
                val oy = cy + 8f + sin(a) * 13f
                val c = if (i % 2 == 0) Color(0xFFC49BFF) else Color(0xFF69D4F5)
                drawCircle(c.copy(alpha = 0.36f), 7f, Offset(ox, oy))
                drawCircle(Color.White.copy(alpha = 0.90f), 2.6f, Offset(ox, oy))
            }
        }
    }

    // Equipped weapon / held item resolution (cached bitmaps, zero allocation per frame)
    val isCombatSwing = swingActive && (state.heroAction == HeroActionKind.SWORD || state.heroAction == HeroActionKind.SKILL)
    val isToolAction = swingActive && !isCombatSwing
    val heldId = state.heldItemId
    val heldBmp = if (heldId != null && state.save.countOf(heldId) > 0 && !state.fishing.active && !isToolAction) {
        atlas.getItemBitmap(heldId)
    } else null
    val eqWeaponId = state.equippedWeaponId
    val eqWeaponBmp = if (
        heldBmp == null && eqWeaponId != null && !state.fishing.active && !isToolAction && !skill2Casting &&
        state.save.countOf(eqWeaponId) > 0 &&
        (if (isMageChar) eqWeaponId.startsWith("staff_") else !isMage && eqWeaponId.startsWith("sword_"))
    ) atlas.getItemBitmap(eqWeaponId) else null

    // Facing up: weapon is behind the hero's body, so draw it before the sprite
    val weaponBehind = facingUp && !isCombatSwing
    if (eqWeaponBmp != null && weaponBehind) {
        drawEquippedWeapon(eqWeaponBmp, eqWeaponId!!, state, cx, cy, facingLeft, facingUp, facingDown, swingProgress, isCombatSwing)
    }

    // True 4-Directional & Context-Action Animated Hero Sprite with natural breathing & stride
    val idleBreath = if (!state.moving && !swingActive && !state.fishing.active) sin(state.worldTime * 2.8f) else 0f
    val walkBob = if (state.moving && !swingActive) kotlin.math.abs(sin(state.walkPhase * 1.15f)) * 2.0f else 0f
    val heroScaleX = when {
        swingActive -> 1f + swingPeak * 0.045f
        state.moving -> 1f - sin(state.walkPhase * 2.3f) * 0.012f
        else -> 1f - idleBreath * 0.010f
    }
    val heroScaleY = when {
        swingActive -> 1f - swingPeak * 0.030f
        state.moving -> 1f + sin(state.walkPhase * 2.3f) * 0.014f
        else -> 1f + idleBreath * 0.018f
    }
    val targetH = 118f
    drawSprite(
        bitmap = currentHeroSprite,
        cx = cx,
        bottomY = cy + 24f - walkBob,
        targetHeight = targetH,
        flipX = false,
        hitFlash = state.playerHitFlash > 0f,
        scaleX = heroScaleX,
        scaleY = heroScaleY
    )

    if (heldBmp != null) {
        val handX = when {
            facingLeft -> cx - 26f
            facingUp -> cx + 22f
            else -> cx + 26f
        }
        val handY = cy + 4f
        drawCircle(Color(0xFF14241A).copy(alpha = 0.55f), 19f, Offset(handX, handY - 14f))
        drawCircle(Color(0xFFF2C14E).copy(alpha = 0.80f), 19f, Offset(handX, handY - 14f), style = Stroke(2f))
        drawSprite(bitmap = heldBmp, cx = handX, bottomY = handY + 2f, targetHeight = 32f)
    } else if (eqWeaponBmp != null && !weaponBehind && !skill2Casting) {
        drawEquippedWeapon(eqWeaponBmp, eqWeaponId!!, state, cx, cy, facingLeft, facingUp, facingDown, swingProgress, isCombatSwing)
    }

    val selfChat = state.emoteBubbles[state.save.userId]?.text
    if (!selfChat.isNullOrBlank()) {
        drawEmoteSpeechBubble(cx, baseY - 98f, selfChat, labelPaint)
    } else {
        val activeTitle = state.save.activeDisplayTitle
        if (activeTitle.isNotBlank()) {
            drawContext.canvas.nativeCanvas.drawText(state.save.displayName, cx, baseY - 118f, labelPaint)
            val prevColor = subPaint.color
            subPaint.color = com.example.data.RetentionCatalog.resolveTitleColor(state.save).toInt()
            drawContext.canvas.nativeCanvas.drawText("«$activeTitle»", cx, baseY - 98f, subPaint)
            subPaint.color = prevColor
        } else {
            drawContext.canvas.nativeCanvas.drawText(state.save.displayName, cx, baseY - 102f, labelPaint)
        }
    }
}

private fun DrawScope.drawActionParticles(particles: List<com.example.game.WorldParticle>) {
    if (particles.isEmpty()) return
    for (pt in particles) {
        val progress = (pt.age / pt.lifetime).coerceIn(0f, 1f)
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val col = Color(pt.colorHex).copy(alpha = alpha)
        when (pt.shape) {
            1 -> {
                // Wood chip rectangle with warm sunlit edge highlight
                drawRoundRect(
                    color = col,
                    topLeft = Offset(pt.x - pt.size, pt.y - pt.size * 0.55f),
                    size = Size(pt.size * 2f, pt.size * 1.1f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawLine(
                    color = Color(0xFFFFF3D1).copy(alpha = alpha * 0.55f),
                    start = Offset(pt.x - pt.size * 0.75f, pt.y - pt.size * 0.35f),
                    end = Offset(pt.x + pt.size * 0.75f, pt.y - pt.size * 0.35f),
                    strokeWidth = 1.2f,
                    cap = StrokeCap.Round
                )
            }
            2 -> {
                // Radiant diamond spark (ore / critical hit) with soft outer bloom & white core
                val s = pt.size * (1.28f - progress * 0.4f)
                drawCircle(col.copy(alpha = alpha * 0.36f), s * 1.35f, Offset(pt.x, pt.y))
                val path = Path().apply {
                    moveTo(pt.x, pt.y - s)
                    lineTo(pt.x + s * 0.8f, pt.y)
                    lineTo(pt.x, pt.y + s)
                    lineTo(pt.x - s * 0.8f, pt.y)
                    close()
                }
                drawPath(path, col)
                drawCircle(Color.White.copy(alpha = alpha * 0.85f), s * 0.28f, Offset(pt.x, pt.y))
            }
            3 -> {
                // Glossy water droplet with crisp specular glint
                drawOval(
                    color = col,
                    topLeft = Offset(pt.x - pt.size * 0.7f, pt.y - pt.size),
                    size = Size(pt.size * 1.4f, pt.size * 2.0f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 0.72f),
                    radius = pt.size * 0.28f,
                    center = Offset(pt.x - pt.size * 0.2f, pt.y - pt.size * 0.32f)
                )
            }
            else -> {
                val r = pt.size * (1f - progress * 0.35f)
                drawCircle(col.copy(alpha = alpha * 0.30f), radius = r * 1.65f, center = Offset(pt.x, pt.y))
                drawCircle(col, radius = r, center = Offset(pt.x, pt.y))
            }
        }
    }
}

private val nightLayerPaint = androidx.compose.ui.graphics.Paint()

private fun DrawScope.drawDayNightAndWeatherOverlay(
    phase: Float,
    isRaining: Boolean,
    t: Float,
    viewW: Float,
    viewH: Float,
    camX: Float,
    camY: Float,
    zoom: Float,
    litLamps: List<LitLampLight>
) {
    // 11-Minute Cycle (660s):
    // 0.0000..0.4545 = Siang (5 min) | 0.4545..0.5455 = Sore (1 min) | 0.5455..1.0000 = Malam (5 min)
    val (sunsetTint, nightFactor) = when {
        phase < 0.4545f -> Color.Transparent to 0f
        phase < 0.5455f -> {
            val f = (phase - 0.4545f) / 0.0910f
            val peak = sin(f * PI.toFloat())
            Color(0xFFE07420).copy(alpha = peak * 0.16f) to 0f
        }
        else -> {
            val nf = (phase - 0.5455f) / 0.4545f
            val ramp = when {
                nf < 0.06f -> (nf / 0.06f).coerceIn(0f, 1f)
                nf > 0.94f -> ((1f - nf) / 0.06f).coerceIn(0f, 1f)
                else -> 1f
            }
            Color.Transparent to ramp
        }
    }

    if (sunsetTint.alpha > 0.005f) {
        // Directional Golden Hour sunset wash + warm diagonal sunbeams from upper-right
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFB74D).copy(alpha = sunsetTint.alpha * 1.18f),
                    sunsetTint,
                    Color(0xFF7B3F6B).copy(alpha = sunsetTint.alpha * 0.65f)
                ),
                start = Offset(viewW, 0f),
                end = Offset(0f, viewH)
            ),
            topLeft = Offset.Zero,
            size = Size(viewW, viewH)
        )
        for (ray in 0..2) {
            val rx = viewW * (0.58f + ray * 0.16f)
            val rayAlpha = sunsetTint.alpha * (0.28f + 0.08f * sin(t * 0.8f + ray))
            val rayPath = Path().apply {
                moveTo(rx, 0f)
                lineTo(rx + viewW * 0.10f, 0f)
                lineTo(rx - viewW * 0.18f, viewH)
                lineTo(rx - viewW * 0.30f, viewH)
                close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFD180).copy(alpha = rayAlpha), Color.Transparent),
                    startY = 0f,
                    endY = viewH * 0.85f
                )
            )
        }
    } else if (nightFactor <= 0.02f && !isRaining) {
        // Vibrant daytime golden sunlit wash + gentle diagonal god-rays + drifting sunlit pollen motes
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF5CC).copy(alpha = 0.11f),
                    Color(0xFFFFE082).copy(alpha = 0.03f),
                    Color.Transparent
                ),
                center = Offset(viewW * 0.18f, viewH * 0.12f),
                radius = viewW * 0.72f
            ),
            topLeft = Offset.Zero,
            size = Size(viewW, viewH)
        )
        for (ray in 0..2) {
            val rx = viewW * (0.04f + ray * 0.22f)
            val rayAlpha = 0.035f + 0.014f * sin(t * 0.65f + ray * 1.4f)
            val rayPath = Path().apply {
                moveTo(rx, 0f)
                lineTo(rx + viewW * 0.11f, 0f)
                lineTo(rx + viewW * 0.34f, viewH)
                lineTo(rx + viewW * 0.20f, viewH)
                close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFAE0).copy(alpha = rayAlpha), Color.Transparent),
                    startY = 0f,
                    endY = viewH * 0.82f
                )
            )
        }
        for (i in 0..11) {
            val px = ((i * 197f + t * (14f + (i % 3) * 6f)) % (viewW + 40f)) - 20f
            val py = ((i * 113f + sin(t * 1.1f + i) * 22f) % viewH + viewH) % viewH
            val shimmer = (0.28f + 0.52f * sin(t * 2.6f + i * 1.4f)).coerceIn(0f, 1f)
            drawCircle(
                color = Color(0xFFFFF8DC).copy(alpha = shimmer * 0.36f),
                radius = 1.8f + shimmer * 1.4f,
                center = Offset(px, py)
            )
        }
    }

    // Crisp, NON-FOGGY Night Darkness using saveLayer + BlendMode.DstOut light cutouts!
    // Every lamp cuts away darkness both around the lantern AND in a warm pool on the ground BELOW it.
    if (nightFactor > 0.02f) {
        val flicker = 0.96f + 0.04f * sin(t * 4.2f)
        val groundRx = 142f * zoom * flicker
        val groundRy = 92f * zoom * flicker
        val beamRadius = 96f * zoom * flicker
        val bulbGlowRadius = 32f * zoom * flicker
        val playerCutoutRadius = minOf(viewW, viewH) * 0.19f

        drawContext.canvas.saveLayer(Rect(0f, 0f, viewW, viewH), nightLayerPaint)

        // 1. Deep, crisp, clear midnight darkness (zero milky/foggy haze!)
        drawRect(
            color = Color(0xFF020612).copy(alpha = nightFactor * 0.58f),
            topLeft = Offset.Zero,
            size = Size(viewW, viewH)
        )

        // 2. Cut out localized pools of true clear light around & BELOW every visible street lamp
        for (i in litLamps.indices) {
            val lamp = litLamps[i]
            val sx = (lamp.worldX - camX) * zoom
            val bulbY = (lamp.worldY - 60f - camY) * zoom
            val groundY = (lamp.worldY + 14f - camY) * zoom
            if (sx < -groundRx || sx > viewW + groundRx || groundY < -groundRy * 2f || bulbY > viewH + groundRy) continue

            // a) Ground pool directly BELOW the lamp (illuminates road, grass & players underneath!)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.94f * nightFactor),
                        Color.Black.copy(alpha = 0.50f * nightFactor),
                        Color.Transparent
                    ),
                    center = Offset(sx, groundY),
                    radius = groundRx
                ),
                topLeft = Offset(sx - groundRx, groundY - groundRy),
                size = Size(groundRx * 2f, groundRy * 2f),
                blendMode = BlendMode.DstOut
            )

            // b) Downward light cone + lantern halo connecting bulb down to the ground pool
            val midY = (bulbY + groundY) * 0.5f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.90f * nightFactor),
                        Color.Black.copy(alpha = 0.42f * nightFactor),
                        Color.Transparent
                    ),
                    center = Offset(sx, midY),
                    radius = beamRadius
                ),
                radius = beamRadius,
                center = Offset(sx, midY),
                blendMode = BlendMode.DstOut
            )
        }

        // 3. Subtle personal clarity cutout around player (no foggy yellow circle!)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.52f * nightFactor),
                    Color.Black.copy(alpha = 0.22f * nightFactor),
                    Color.Transparent
                ),
                center = Offset(viewW * 0.5f, viewH * 0.5f),
                radius = playerCutoutRadius
            ),
            radius = playerCutoutRadius,
            center = Offset(viewW * 0.5f, viewH * 0.5f),
            blendMode = BlendMode.DstOut
        )

        drawContext.canvas.restore()

        // 4. Delicate warm amber / crystal cyan tint strictly on the lit ground pool & bulb (zero fog!)
        for (i in litLamps.indices) {
            val lamp = litLamps[i]
            val sx = (lamp.worldX - camX) * zoom
            val bulbY = (lamp.worldY - 60f - camY) * zoom
            val groundY = (lamp.worldY + 14f - camY) * zoom
            if (sx < -groundRx || sx > viewW + groundRx || groundY < -groundRy * 2f || bulbY > viewH + groundRy) continue

            val isCrystal = lamp.style == 3
            val warmCol = if (isCrystal) Color(0xFF6CE8FF) else Color(0xFFFFC95C)

            // Soft warm tint on ground below the lamp
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        warmCol.copy(alpha = 0.14f * nightFactor),
                        Color.Transparent
                    ),
                    center = Offset(sx, groundY),
                    radius = groundRx * 0.85f
                ),
                topLeft = Offset(sx - groundRx * 0.85f, groundY - groundRy * 0.85f),
                size = Size(groundRx * 1.7f, groundRy * 1.7f)
            )
            // Crisp lantern bulb glow + warm bright core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.32f * nightFactor),
                        warmCol.copy(alpha = 0.28f * nightFactor),
                        Color.Transparent
                    ),
                    center = Offset(sx, bulbY),
                    radius = bulbGlowRadius * 1.18f
                ),
                radius = bulbGlowRadius * 1.18f,
                center = Offset(sx, bulbY)
            )
        }

        // Crisp drifting night fireflies with soft luminous halos
        for (i in 0..17) {
            val fx = ((i * 173f + t * (18f + (i % 4) * 7f)) % (viewW + 40f)) - 20f
            val fy = ((i * 97f + sin(t * 1.4f + i) * 28f) % viewH + viewH) % viewH
            val pulse = (0.35f + 0.65f * sin(t * 3.8f + i * 1.7f)).coerceIn(0f, 1f)
            val r = 2.6f + pulse * 1.8f
            drawCircle(
                color = Color(0xFFDCE775).copy(alpha = pulse * nightFactor * 0.24f),
                radius = r * 2.9f,
                center = Offset(fx, fy)
            )
            drawCircle(
                color = Color(0xFFF4FF81).copy(alpha = pulse * nightFactor * 0.85f),
                radius = r,
                center = Offset(fx, fy)
            )
        }
    }

    // Dual-depth Rain streaks & subtle cool mist when raining
    if (isRaining) {
        drawRect(
            color = Color(0xFF1A3A4A).copy(alpha = 0.12f),
            topLeft = Offset.Zero,
            size = Size(viewW, viewH)
        )
        val farDropColor = Color(0xFFB3E5FC).copy(alpha = 0.22f)
        val nearDropColor = Color(0xFFE1F5FE).copy(alpha = 0.48f)
        for (i in 0..52) {
            val isNear = i % 3 == 0
            val speed = (if (isNear) 540f else 390f) + (i % 5) * 55f
            val rx = ((i * 89f - t * speed * 0.25f) % (viewW + 60f) + viewW + 60f) % (viewW + 60f) - 30f
            val ry = ((i * 53f + t * speed) % (viewH + 60f)) - 30f
            drawLine(
                color = if (isNear) nearDropColor else farDropColor,
                start = Offset(rx, ry),
                end = Offset(rx - (if (isNear) 6.5f else 4.2f), ry + (if (isNear) 23f else 15f)),
                strokeWidth = if (isNear) 1.9f else 1.2f,
                cap = StrokeCap.Round
            )
        }
        // Subtle animated rain splash ripples on the ground
        for (i in 0..13) {
            val phaseRipple = (t * 1.8f + i * 0.37f) % 1f
            val sx = ((i * 163f + 47f) % (viewW - 40f)) + 20f
            val sy = ((i * 109f + 61f) % (viewH - 40f)) + 20f
            val r = 3f + phaseRipple * 12f
            drawOval(
                color = Color(0xFFE1F5FE).copy(alpha = (1f - phaseRipple) * 0.36f),
                topLeft = Offset(sx - r, sy - r * 0.45f),
                size = Size(r * 2f, r * 0.9f),
                style = Stroke(width = 1.2f)
            )
        }
    }

    // Subtle RPG cinematic edge vignette (keeps center crystal clear, adds depth to all outdoor maps)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                Color.Transparent,
                Color(0xFF0A1410).copy(alpha = 0.14f)
            ),
            center = Offset(viewW * 0.5f, viewH * 0.5f),
            radius = maxOf(viewW, viewH) * 0.72f
        ),
        topLeft = Offset.Zero,
        size = Size(viewW, viewH)
    )
}

private fun DrawScope.drawMageProjectiles(
    projectiles: List<com.example.game.MageProjectile>,
    atlas: GameSpriteAtlas
) {
    for (p in projectiles) {
        val frames = if (p.isSkill1) {
            atlas.getMageSkill1VfxFrames(p.tier)
        } else {
            atlas.getMageBasicVfxFrames(p.tier)
        }
        if (frames.size < 5) continue

        val dx = p.targetX - p.startX
        val dy = p.targetY - p.startY
        val angleDeg = (kotlin.math.atan2(dy, dx) * 180f / PI.toFloat())
        val baseSize = if (p.isSkill1) 118f else 78f

        val glowCol = when (p.tier) {
            2 -> Color(0xFF4CE896)
            3 -> Color(0xFFFF6B4A)
            4 -> Color(0xFFFFDF6B)
            5 -> Color(0xFFD07BFF)
            else -> Color(0xFF5CE1FF)
        }

        when {
            p.elapsed < 0.055f -> {
                // Frame 0: Glowing cast orb / rune burst at Mage's hand
                val scale = 0.72f + (p.elapsed / 0.055f) * 0.35f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowCol.copy(alpha = 0.38f), Color.Transparent),
                        center = Offset(p.startX, p.startY),
                        radius = baseSize * 0.52f
                    ),
                    radius = baseSize * 0.52f,
                    center = Offset(p.startX, p.startY)
                )
                drawSprite(
                    bitmap = frames[0],
                    cx = p.startX,
                    bottomY = p.startY + (baseSize * scale) * 0.5f,
                    targetHeight = baseSize * scale,
                    alpha = 0.96f
                )
            }
            p.elapsed < p.flightDuration -> {
                // Frames 1 -> 2 -> 3: Ultra-smooth flying comet / expanding arcane wave with luminous bloom
                val t = ((p.elapsed - 0.055f) / (p.flightDuration - 0.055f).coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                val eased = 1f - (1f - t) * (1f - t) * 0.35f
                val cx = p.startX + dx * eased
                val cy = p.startY + dy * eased
                val fIdx = 1 + (t * 3f).toInt().coerceIn(0, 2)
                val flySize = baseSize * (0.92f + t * 0.24f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowCol.copy(alpha = 0.32f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = flySize * 0.62f
                    ),
                    radius = flySize * 0.62f,
                    center = Offset(cx, cy)
                )
                withTransform({
                    rotate(degrees = angleDeg, pivot = Offset(cx, cy))
                }) {
                    drawSprite(
                        bitmap = frames[fIdx],
                        cx = cx,
                        bottomY = cy + flySize * 0.5f,
                        targetHeight = flySize,
                        alpha = 0.98f
                    )
                }
            }
            else -> {
                // Frame 4: Radiant starburst impact explosion + crisp shockwave ring on target
                val impT = ((p.elapsed - p.flightDuration) / p.impactDuration.coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                val impSize = baseSize * (1.05f + impT * 0.42f)
                val impAlpha = (1f - impT * 0.85f).coerceIn(0f, 1f)
                val ringR = baseSize * (0.28f + impT * 0.55f)
                drawCircle(
                    color = glowCol.copy(alpha = (1f - impT) * 0.65f),
                    radius = ringR,
                    center = Offset(p.targetX, p.targetY),
                    style = Stroke(width = 4f * (1f - impT) + 1.2f)
                )
                withTransform({
                    if (p.isSkill1) rotate(degrees = angleDeg, pivot = Offset(p.targetX, p.targetY))
                }) {
                    drawSprite(
                        bitmap = frames[4],
                        cx = p.targetX,
                        bottomY = p.targetY + impSize * 0.5f,
                        targetHeight = impSize,
                        alpha = impAlpha
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSkill2SkyStrikeVfx(
    s2: com.example.game.ActiveSkill2State,
    feetY: Float,
    isBossTarget: Boolean,
    atlas: GameSpriteAtlas
) {
    val frames = atlas.getTierSkill2VfxFrames(s2.tier)
    if (frames.size < 12) return
    val e = s2.elapsed
    val tx = s2.targetX

    // Exact 12-frame sequence (Row 0 left->right = 0..5, Row 1 left->right = 6..11):
    // 0.40..1.00s (before 1.0s cast ends): Frames 0..4 (rune circle under soles -> portal -> sky bolt descending)
    // 1.00s (cast finishes -> IMPACT!): Frame 5 (massive peak strike)
    // 1.00..1.66s: Frames 5..11 (impact blast -> vortex -> residual arcs -> shattering runes -> fade)
    val frameIdx = when {
        e < 1.00f -> {
            val preP = ((e - 0.40f) / 0.60f).coerceIn(0f, 0.999f)
            (preP * 5f).toInt().coerceIn(0, 4)
        }
        else -> {
            val postP = ((e - 1.00f) / 0.66f).coerceIn(0f, 0.999f)
            5 + (postP * 7f).toInt().coerceIn(0, 6)
        }
    }

    val glowCol = when (s2.tier) {
        2 -> Color(0xFF4CE896)
        3 -> Color(0xFFFF6B4A)
        4 -> Color(0xFFFFDF6B)
        5 -> Color(0xFFD07BFF)
        else -> Color(0xFF5CE1FF)
    }

    val vfxHeight = if (isBossTarget) 390f else 310f
    // Rune circle center sits at 80.6% from top (19.4% above sprite bottom) -> anchor exact center at feetY!
    val spriteBottomY = feetY + vfxHeight * 0.194f

    // Electric ground flash + expanding impact shockwave ring + rising rune sparks during peak strike
    if (frameIdx in 4..9) {
        val flashA = if (frameIdx == 5 || frameIdx == 6) 0.46f else if (frameIdx <= 7) 0.24f else 0.12f
        val flashRx = if (isBossTarget) 164f else 128f
        val flashRy = if (isBossTarget) 78f else 60f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = flashA * 0.55f), glowCol.copy(alpha = flashA), Color.Transparent),
                center = Offset(tx, feetY),
                radius = flashRx
            ),
            topLeft = Offset(tx - flashRx, feetY - flashRy),
            size = Size(flashRx * 2f, flashRy * 2f)
        )
        if (frameIdx in 5..9) {
            val shockP = ((e - 1.00f) / 0.50f).coerceIn(0f, 1f)
            val sRx = (if (isBossTarget) 76f else 56f) + shockP * (if (isBossTarget) 128f else 98f)
            val sRy = sRx * 0.44f
            drawOval(
                color = glowCol.copy(alpha = (1f - shockP) * 0.80f),
                topLeft = Offset(tx - sRx, feetY - sRy),
                size = Size(sRx * 2f, sRy * 2f),
                style = Stroke(width = 5f * (1f - shockP) + 1.5f)
            )
            for (k in 0..5) {
                val ang = k * (PI.toFloat() / 3f) + 0.35f
                val sx = tx + cos(ang) * (sRx * 0.65f)
                val sy = feetY + sin(ang) * (sRy * 0.65f) - shockP * 88f
                drawCircle(Color.White.copy(alpha = (1f - shockP) * 0.90f), 3.4f * (1f - shockP) + 1f, Offset(sx, sy))
            }
        }
    }

    drawSprite(
        bitmap = frames[frameIdx],
        cx = tx,
        bottomY = spriteBottomY,
        targetHeight = vfxHeight,
        alpha = 1f
    )
}

private fun DrawScope.drawAmbientAtmosphere(t: Float) {
    // Gentle warm two-layer luminous fireflies / sunlit pollen drifting across valley
    for (i in 0..13) {
        val fx = ((i * 217f + t * (14f + (i % 3) * 5f)) % WorldBounds.WIDTH)
        val fy = 160f + (i * 113f % 1080f) + sin(t * 2f + i) * 18f
        val alpha = (0.28f + 0.40f * sin(t * 3.2f + i * 1.3f)).coerceIn(0.08f, 0.85f)
        drawCircle(Color(0xFFFFE066).copy(alpha = alpha * 0.32f), 9.5f, Offset(fx, fy))
        drawCircle(Color(0xFFFFF8CC).copy(alpha = alpha), 3.4f, Offset(fx, fy))
    }
}

private fun DrawScope.drawEquippedWeapon(
    bmp: androidx.compose.ui.graphics.ImageBitmap,
    weaponId: String,
    state: GameWorldUiState,
    cx: Float,
    cy: Float,
    facingLeft: Boolean,
    facingUp: Boolean,
    facingDown: Boolean,
    swingProgress: Float,
    isCombatSwing: Boolean
) {
    // Mirror for left side; down-facing hero holds weapon in screen-left hand
    val mirrored = facingLeft || facingDown
    val side = if (mirrored) -1f else 1f
    val isFemale = state.save.appearance.isFemaleSword
    val isStaff = weaponId.startsWith("staff_") || state.save.appearance.isMage
    val castThrust = if (isCombatSwing) sin(swingProgress * PI.toFloat()) else 0f
    val slashAngle = if (isStaff) {
        val baseStaffRot = side * if (facingLeft || !facingUp && !facingDown) -26f else -28f
        baseStaffRot + side * castThrust * 26f
    } else if (isCombatSwing) {
        side * (112f - swingProgress * 162f)
    } else if (isFemale) {
        side * when {
            facingUp -> 18f
            facingDown -> 14f
            else -> 10f
        }
    } else {
        side * if (facingUp) 18f else 14f
    }
    val swingReach = if (isCombatSwing) side * (if (isStaff) 6f * castThrust else 4f) else 0f
    val weapX = cx + swingReach + if (isStaff) {
        side * if (facingUp || facingDown) 36f else 34f
    } else if (isFemale) {
        side * when {
            facingUp -> 18f
            facingDown -> 22f
            else -> 22f
        }
    } else {
        side * when {
            facingUp -> 17f
            else -> 19f
        }
    }
    val weapY = cy + if (isStaff) {
        (if (facingUp || facingDown) 14f else 12f) - castThrust * 7f
    } else if (isFemale) {
        when {
            facingUp -> -8f
            facingDown -> -8f
            else -> -11f
        }
    } else {
        if (facingUp) -6f else -4f
    }

    val weaponFx = GameCatalog.weaponEffectById[weaponId]
    if (isCombatSwing && isStaff && weaponFx != null) {
        val staffCol = Color(weaponFx.effectType.fxColorHex)
        val castA = (castThrust * 0.65f).coerceIn(0f, 0.72f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = castA * 0.75f), staffCol.copy(alpha = castA), Color.Transparent),
                center = Offset(weapX, weapY - 46f),
                radius = 30f + castThrust * 14f
            ),
            radius = 30f + castThrust * 14f,
            center = Offset(weapX, weapY - 46f)
        )
    }
    if (isCombatSwing && !isStaff && weaponFx != null) {
        val fxColor = Color(weaponFx.effectType.fxColorHex)
        val qualityScale = when (weaponFx.quality) {
            com.example.data.WeaponQuality.BIASA -> 0.85f
            com.example.data.WeaponQuality.LANGKA -> 1.0f
            com.example.data.WeaponQuality.EPIK -> 1.18f
            com.example.data.WeaponQuality.LEGENDARIS -> 1.35f
            com.example.data.WeaponQuality.MITOLOGI -> 1.55f
        }
        val arcR = 46f * qualityScale
        val arcAlpha = (1f - swingProgress * 0.7f).coerceIn(0.15f, 0.95f)
        // Arc centred on the real facing direction (works for up/down too)
        val fx = if (state.facingX == 0f && state.facingY == 0f) 1f else state.facingX
        val baseAngle = (kotlin.math.atan2(state.facingY, fx) * 180f / PI.toFloat())
        val sweep = 115f * swingProgress.coerceIn(0.25f, 1f)
        // Wide soft elemental bloom crescent
        drawArc(
            color = fxColor.copy(alpha = arcAlpha * 0.38f),
            startAngle = baseAngle - 60f,
            sweepAngle = sweep + 6f,
            useCenter = false,
            topLeft = Offset(cx - arcR - 2f, cy - arcR - 2f),
            size = Size((arcR + 2f) * 2f, (arcR + 2f) * 2f),
            style = Stroke(width = 14f * qualityScale, cap = StrokeCap.Round)
        )
        // Vibrant main slash trail
        drawArc(
            color = fxColor.copy(alpha = arcAlpha),
            startAngle = baseAngle - 57f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - arcR, cy - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = 6.8f * qualityScale, cap = StrokeCap.Round)
        )
        // Razor-sharp white-gold inner edge
        drawArc(
            color = Color.White.copy(alpha = arcAlpha * 0.85f),
            startAngle = baseAngle - 53f,
            sweepAngle = sweep * 0.86f,
            useCenter = false,
            topLeft = Offset(cx - arcR + 1.5f, cy - arcR + 1.5f),
            size = Size((arcR - 1.5f) * 2f, (arcR - 1.5f) * 2f),
            style = Stroke(width = 2.4f * qualityScale, cap = StrokeCap.Round)
        )
        val sparkCount = when (weaponFx.quality) {
            com.example.data.WeaponQuality.BIASA -> 3
            com.example.data.WeaponQuality.LANGKA -> 4
            com.example.data.WeaponQuality.EPIK -> 6
            else -> 8
        }
        val dist = (26f + swingProgress * 38f) * qualityScale
        val sparkAlpha = (1f - swingProgress) * 0.92f
        val sparkR = (4.5f * qualityScale) * (1f - swingProgress * 0.5f)
        for (i in 0 until sparkCount) {
            val a = ((baseAngle - 50f + i * (100f / sparkCount)) * PI.toFloat() / 180f)
            val sx = cx + cos(a) * dist
            val sy = cy + sin(a) * dist
            drawCircle(fxColor.copy(alpha = sparkAlpha * 0.45f), sparkR * 1.8f, Offset(sx, sy))
            drawCircle(Color.White.copy(alpha = sparkAlpha), sparkR * 0.72f, Offset(sx, sy))
        }
    }
    val swordHeight = if (isStaff) {
        68f + castThrust * 4f
    } else if (isFemale) {
        if (isCombatSwing) 52f else 44f
    } else {
        if (isCombatSwing) 56f else 48f
    }
    drawSprite(
        bitmap = bmp,
        cx = weapX,
        bottomY = weapY,
        targetHeight = swordHeight,
        flipX = mirrored,
        rotationDegrees = slashAngle,
        hitFlash = state.playerHitFlash > 0f
    )
}

/** Monster loot: icon pops out of the defeated monster with a bounce, glows with an RPG loot beam, then fades. */
private fun DrawScope.drawLootDrop(pop: com.example.game.FloatingPopup, atlas: GameSpriteAtlas, paint: Paint) {
    val bmp = atlas.getItemBitmap(pop.iconItemId) ?: return
    val life = com.example.game.FloatingPopup.LOOT_POPUP_LIFETIME
    val age = pop.ageSeconds
    val p = (age / life).coerceIn(0f, 1f)
    // 0..0.45s: arc out sideways with a hop; afterwards rest with a gentle bob
    val hopT = (age / 0.45f).coerceIn(0f, 1f)
    val side = if (pop.id % 2L == 0L) 1f else -1f
    val x = pop.worldX + side * 26f * hopT
    val hop = sin(hopT * PI.toFloat()) * 46f
    val bob = if (hopT >= 1f) sin(age * 6f) * 3f else 0f
    val y = pop.worldY - hop + bob
    val fade = if (p > 0.75f) (1f - (p - 0.75f) / 0.25f) else 1f
    val pulse = 0.75f + 0.25f * sin(age * 9f)
    val lootCol = Color(pop.colorHex)
    // Soft vertical RPG loot pillar of light once landed
    if (hopT > 0.65f) {
        val beamFade = ((hopT - 0.65f) / 0.35f) * fade
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, lootCol.copy(alpha = 0.32f * beamFade * pulse), lootCol.copy(alpha = 0.08f * beamFade)),
                startY = pop.worldY - 108f,
                endY = pop.worldY + 14f
            ),
            topLeft = Offset(x - 14f, pop.worldY - 108f),
            size = Size(28f, 122f)
        )
    }
    drawOval(Color.Black.copy(alpha = 0.30f * fade), Offset(x - 16f, pop.worldY + 10f), Size(32f, 10f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lootCol.copy(alpha = 0.46f * fade * pulse), Color.Transparent),
            center = Offset(x, y - 16f),
            radius = 30f
        ),
        radius = 30f,
        center = Offset(x, y - 16f)
    )
    drawSprite(bitmap = bmp, cx = x, bottomY = y + 4f, targetHeight = 40f, alpha = fade)
    // Crisp 4-point loot sparkle glint
    val gl = 5f + pulse * 4f
    val gx = x + 10f
    val gy = y - 28f
    drawLine(Color.White.copy(alpha = 0.85f * fade * pulse), Offset(gx - gl, gy), Offset(gx + gl, gy), strokeWidth = 1.6f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.85f * fade * pulse), Offset(gx, gy - gl), Offset(gx, gy + gl), strokeWidth = 1.6f, cap = StrokeCap.Round)
    paint.color = pop.colorHex.toInt()
    paint.alpha = (fade * 255).toInt().coerceIn(0, 255)
    drawContext.canvas.nativeCanvas.drawText(pop.text, x, y - 46f - p * 18f, paint)
}

private class AmbientBird(
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var altitude: Float = 0f,
    var isFlying: Boolean = false,
    var facingRight: Boolean = true,
    var flyTimer: Float = 0f,
    var hopTimer: Float = 0f,
    val seed: Float = 0f
)

private fun createAmbientBirds(): List<AmbientBird> {
    val ox = WorldBounds.OX
    val oy = WorldBounds.OY
    val spots = listOf(
        // Village & Meadow
        Offset(1050f + ox, 780f + oy),
        Offset(1460f + ox, 860f + oy),
        Offset(1290f + ox, 1140f + oy),
        Offset(880f + ox, 1020f + oy),
        // Sakura & Western Woods
        Offset(1950f, 3150f),
        Offset(2480f, 3420f),
        Offset(1420f, 2240f),
        Offset(2860f, 1620f),
        // North Highlands & Windmill Hills
        Offset(3750f, 1850f),
        Offset(4620f, 1680f),
        Offset(5480f, 1320f),
        Offset(6420f, 2140f),
        // Flower Fields & South Plains
        Offset(1080f + ox, 2120f + oy),
        Offset(1820f + ox, 2460f + oy),
        Offset(3420f, 5280f),
        Offset(4860f, 5620f),
        // Eastern Emerald River & Crystal Highlands
        Offset(7420f, 3180f),
        Offset(8260f, 3680f),
        Offset(9140f, 2480f),
        Offset(10240f, 3120f),
        // Savanna, Tundra & Frontier
        Offset(6120f, 7420f),
        Offset(4240f, 7960f),
        Offset(2240f, 7680f),
        Offset(8680f, 6240f),
        Offset(10980f, 1860f),
        Offset(12140f, 2860f)
    )
    return spots.mapIndexed { idx, p ->
        AmbientBird(
            x = p.x,
            y = p.y,
            facingRight = (idx % 2 == 0),
            hopTimer = (idx % 5) * 0.7f + 0.8f,
            seed = idx * 1.37f
        )
    }
}

private fun updateAmbientBirds(
    birds: List<AmbientBird>,
    playerX: Float,
    playerY: Float,
    dt: Float
) {
    if (dt <= 0f) return
    for (i in birds.indices) {
        val b = birds[i]
        val dx = b.x - playerX
        val dy = b.y - playerY
        val distSq = dx * dx + dy * dy

        if (!b.isFlying) {
            // If bird is on the ground and player approaches, fly away!
            if (distSq < 175f * 175f) {
                val dist = kotlin.math.sqrt(distSq).coerceAtLeast(1f)
                val angleOffset = ((i % 5) - 2) * 0.22f
                val baseAngle = kotlin.math.atan2(dy.toDouble(), dx.toDouble()) + angleOffset
                val speed = 165f + (i % 4) * 14f
                b.vx = (kotlin.math.cos(baseAngle) * speed).toFloat()
                b.vy = (kotlin.math.sin(baseAngle) * speed).toFloat()
                b.facingRight = b.vx >= 0f
                b.isFlying = true
                b.flyTimer = 3.2f + (i % 3) * 0.65f
                b.altitude = 4f
            } else {
                // Calm ground behavior: gentle idle & occasional short hop
                b.hopTimer -= dt
                if (b.hopTimer <= 0f) {
                    b.hopTimer = 2.4f + ((i * 7) % 5) * 0.6f
                    val hopDir = if ((i + b.x.toInt()) % 2 == 0) 1f else -1f
                    b.facingRight = hopDir > 0f
                    val nx = (b.x + hopDir * 14f).coerceIn(220f, 13500f)
                    if (!WorldLayout.isBlockedByLake(nx, b.y)) {
                        b.x = nx
                    }
                }
            }
        } else {
            b.x = (b.x + b.vx * dt).coerceIn(220f, 13500f)
            b.y = (b.y + b.vy * dt).coerceIn(220f, 8850f)
            b.flyTimer -= dt
            if (b.flyTimer > 1.1f) {
                b.altitude = (b.altitude + 75f * dt).coerceAtMost(62f)
            } else {
                // Only descend to land if not over water and not right next to player
                val overWater = WorldLayout.isBlockedByLake(b.x, b.y)
                if (overWater || distSq < 190f * 190f) {
                    b.flyTimer = 0.9f
                    b.altitude = (b.altitude + 30f * dt).coerceAtMost(62f)
                } else {
                    b.altitude = (b.altitude - 62f * dt).coerceAtLeast(0f)
                    if (b.flyTimer <= 0f && b.altitude <= 0.5f) {
                        b.isFlying = false
                        b.altitude = 0f
                        b.vx = 0f
                        b.vy = 0f
                        b.hopTimer = 2.0f
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawAmbientBird(
    b: AmbientBird,
    t: Float,
    atlas: GameSpriteAtlas
) {
    val shadowScale = (1f - b.altitude / 110f).coerceIn(0.45f, 1f)
    drawGroundedShadow(
        cx = b.x,
        footY = b.y + 8f,
        width = 24f * shadowScale,
        height = 9f * shadowScale,
        alpha = 0.34f * shadowScale
    )
    val frame = if (b.isFlying) {
        atlas.birdFlyFrames[((t * 11f + b.seed).toInt()) and 3]
    } else if (b.hopTimer < 0.45f) {
        atlas.birdHopFrames[((t * 8f + b.seed).toInt()) and 3]
    } else {
        atlas.birdIdleFrames[((t * 3.2f + b.seed).toInt()) and 3]
    }
    drawSprite(
        bitmap = frame,
        cx = b.x,
        bottomY = b.y + 10f - b.altitude,
        targetHeight = 36f,
        flipX = !b.facingRight
    )
}

private fun DrawScope.drawProceduralFish(
    center: Offset,
    angleRad: Float,
    bodyColor: Color,
    finColor: Color,
    sizeScale: Float = 1f,
    tailWag: Float = 0f
) {
    val c = cos(angleRad)
    val s = sin(angleRad)
    fun pt(lx: Float, ly: Float): Offset =
        Offset(center.x + (lx * c - ly * s) * sizeScale, center.y + (lx * s + ly * c) * sizeScale)

    // Wagging forked tail fin
    val wagY = tailWag * 5.5f
    val tail = Path().apply {
        val base = pt(-9f, 0f)
        val topTip = pt(-18f, -6.5f + wagY)
        val midNotch = pt(-14.5f, wagY * 0.5f)
        val botTip = pt(-18f, 6.5f + wagY)
        moveTo(base.x, base.y)
        lineTo(topTip.x, topTip.y)
        lineTo(midNotch.x, midNotch.y)
        lineTo(botTip.x, botTip.y)
        close()
    }
    drawPath(tail, finColor)

    // Dorsal & pectoral fins
    val dorsal = Path().apply {
        val a = pt(-4f, -4.5f)
        val b = pt(2f, -9.5f)
        val d = pt(5f, -4f)
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(d.x, d.y)
        close()
    }
    drawPath(dorsal, finColor)

    // Streamlined fish body
    val body = Path().apply {
        val nose = pt(12f, 0f)
        val topMid = pt(2f, -6.2f)
        val tailRoot = pt(-10f, 0f)
        val botMid = pt(2f, 6.2f)
        moveTo(nose.x, nose.y)
        quadraticTo(topMid.x, topMid.y, tailRoot.x, tailRoot.y)
        quadraticTo(botMid.x, botMid.y, nose.x, nose.y)
        close()
    }
    drawPath(body, Color(0xFF0A1D26).copy(alpha = 0.65f), style = Stroke(width = 2.4f * sizeScale))
    drawPath(body, bodyColor)

    // Bright eye near nose
    val eye = pt(6.5f, -1.6f)
    drawCircle(Color.White.copy(alpha = 0.92f), 2.1f * sizeScale, eye)
    drawCircle(Color(0xFF0A1418), 1.1f * sizeScale, eye)
}
