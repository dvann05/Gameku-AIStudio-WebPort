package com.example.ui.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.data.CharacterAppearance
import com.example.data.CosmeticCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawHeroCharacter(
    cx: Float,
    cy: Float,
    appearance: CharacterAppearance,
    facingX: Float,
    facingY: Float,
    walkPhase: Float,
    moving: Boolean,
    swingTimer: Float,
    worldTime: Float,
    scale: Float = 1f,
    showShadow: Boolean = true
) {
    val skinColor = CosmeticCatalog.skinById[appearance.skinId]?.color ?: Color(0xFFF6D4AE)
    val hairColor = CosmeticCatalog.hairColorById[appearance.hairColor]?.color ?: Color(0xFF231D1A)
    val outfitDef = CosmeticCatalog.byId[appearance.outfitId]
    val outfitPrimary = outfitDef?.primaryColor ?: Color(0xFF216E49)
    val outfitAccent = outfitDef?.accentColor ?: Color(0xFFF2C14E)
    val capeDef = CosmeticCatalog.byId[appearance.capeId]
    val stride = if (moving) sin(walkPhase) * 4.5f else 0f
    val breathe = sin(worldTime * 3f) * 1.1f

    withTransform({
        translate(left = cx, top = cy)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        // 1. Two-Stage Grounded Shadow (ambient penumbra + crisp contact core)
        if (showShadow) {
            drawOval(Color(0xFF0D1E13).copy(alpha = 0.24f), Offset(-24f, 13f), Size(50f, 18f))
            drawOval(Color(0xFF08140C).copy(alpha = 0.44f), Offset(-18f, 15f), Size(36f, 12f))
        }

        // 2. Back Aura Halo (Ground ring & glow)
        when (appearance.auraId) {
            "aura_leaf" -> {
                drawOval(
                    color = Color(0xFF3CCB7F).copy(alpha = 0.25f + 0.12f * sin(worldTime * 3.5f)),
                    topLeft = Offset(-32f, 4f),
                    size = Size(64f, 24f)
                )
            }
            "aura_gold" -> {
                drawOval(
                    color = Color(0xFFF2C14E).copy(alpha = 0.34f + 0.15f * sin(worldTime * 4f)),
                    topLeft = Offset(-35f, 3f),
                    size = Size(70f, 26f),
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFE588).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(0f, -6f),
                        radius = 48f
                    ),
                    radius = 48f,
                    center = Offset(0f, -6f)
                )
            }
            "aura_aether" -> {
                drawOval(
                    color = Color(0xFFA77BFF).copy(alpha = 0.42f),
                    topLeft = Offset(-38f, 2f),
                    size = Size(76f, 28f),
                    style = Stroke(width = 3.2f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFA77BFF).copy(alpha = 0.32f), Color(0xFF69D4F5).copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(0f, -8f),
                        radius = 54f
                    ),
                    radius = 54f,
                    center = Offset(0f, -8f)
                )
            }
        }

        // 3. Animated Cape behind body
        if (appearance.capeId != "cape_none" && capeDef != null) {
            val flutter = sin(worldTime * 4.5f + walkPhase * 0.6f) * (if (moving) 5.5f else 2.5f)
            val capePath = Path().apply {
                moveTo(-15f, -10f + breathe)
                lineTo(15f, -10f + breathe)
                lineTo(22f + flutter, 19f)
                lineTo(0f + flutter * 0.6f, 23f)
                lineTo(-22f + flutter, 19f)
                close()
            }
            drawPath(capePath, capeDef.primaryColor)
            drawPath(capePath, capeDef.accentColor.copy(alpha = 0.85f), style = Stroke(width = 2.4f))
            if (appearance.capeId == "cape_aether") {
                drawCircle(Color(0xFFFFF5B8), 2.2f, Offset(-8f + flutter * 0.4f, 10f))
                drawCircle(Color(0xFF69D4F5), 2f, Offset(9f + flutter * 0.5f, 14f))
            }
        }

        // 4. Long Hair back layer (for "panjang" and "gelombang" styles)
        if (appearance.hairStyle == "panjang" || appearance.hairStyle == "gelombang") {
            drawRoundRect(
                color = hairColor,
                topLeft = Offset(-15.5f, -26f + breathe),
                size = Size(31f, 26f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        } else if (appearance.hairStyle == "kuncir") {
            val tailSway = sin(worldTime * 3.8f + walkPhase) * 3f
            drawOval(
                color = hairColor,
                topLeft = Offset(10f + tailSway * 0.4f, -26f + breathe),
                size = Size(11f, 18f)
            )
        }

        // 5. Boots
        val bootColor = when (appearance.outfitId) {
            "knight_plate", "sovereign_gold" -> Color(0xFF3E4854)
            else -> Color(0xFF422817)
        }
        drawCircle(bootColor, 6.5f, Offset(-8f, 14f + stride))
        drawCircle(bootColor, 6.5f, Offset(8f, 14f - stride))

        // 6. Outfit Torso & Classy Tailoring
        drawRoundRect(
            color = outfitPrimary,
            topLeft = Offset(-16.5f, -12f + breathe),
            size = Size(33f, 30f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        when (appearance.outfitId) {
            "farmer_linen" -> {
                // Cream shirt + suspenders
                drawRoundRect(outfitAccent, Offset(-13f, -11f + breathe), Size(26f, 14f), CornerRadius(6f, 6f))
                drawLine(Color(0xFF6E4323), Offset(-7f, -11f + breathe), Offset(-7f, 12f + breathe), 3f)
                drawLine(Color(0xFF6E4323), Offset(7f, -11f + breathe), Offset(7f, 12f + breathe), 3f)
            }
            "merchant_silk" -> {
                // Silk V-collar + gold trim & gem clasp
                drawLine(outfitAccent, Offset(-12f, -10f + breathe), Offset(0f, 6f + breathe), 3.2f)
                drawLine(outfitAccent, Offset(12f, -10f + breathe), Offset(0f, 6f + breathe), 3.2f)
                drawRect(outfitAccent, Offset(-16f, 8f + breathe), Size(32f, 4f))
                drawCircle(Color(0xFF3BB8D8), 3.5f, Offset(0f, 6f + breathe))
            }
            "knight_plate" -> {
                // Steel pauldrons + breastplate highlight + crest
                drawCircle(Color(0xFFB5C4D1), 8f, Offset(-16f, -7f + breathe))
                drawCircle(Color(0xFFB5C4D1), 8f, Offset(16f, -7f + breathe))
                drawCircle(Color.White.copy(alpha = 0.45f), 2.5f, Offset(-18f, -9.5f + breathe))
                drawCircle(Color.White.copy(alpha = 0.45f), 2.5f, Offset(14f, -9.5f + breathe))
                drawRoundRect(Color(0xFFA2B3C2), Offset(-11f, -9f + breathe), Size(22f, 18f), CornerRadius(6f, 6f))
                drawLine(Color.White.copy(alpha = 0.5f), Offset(-8f, -6f + breathe), Offset(6f, -6f + breathe), strokeWidth = 2f, cap = StrokeCap.Round)
                drawCircle(outfitAccent, 4.5f, Offset(0f, 0f + breathe))
            }
            "duke_velvet" -> {
                // White ermine fur collar + gold buttons
                drawRoundRect(Color(0xFFF7F2E4), Offset(-16f, -13f + breathe), Size(32f, 8f), CornerRadius(5f, 5f))
                drawLine(outfitAccent, Offset(0f, -5f + breathe), Offset(0f, 16f + breathe), 3.5f)
                drawCircle(outfitAccent, 3f, Offset(-6f, 2f + breathe))
                drawCircle(outfitAccent, 3f, Offset(6f, 2f + breathe))
            }
            "sovereign_gold" -> {
                // Obsidian-gold imperial coat with shoulder mantles and ruby crest
                drawCircle(outfitAccent, 8.5f, Offset(-17f, -7f + breathe))
                drawCircle(outfitAccent, 8.5f, Offset(17f, -7f + breathe))
                drawCircle(Color(0xFFFFF6C2).copy(alpha = 0.6f), 2.8f, Offset(-19f, -9.5f + breathe))
                drawCircle(Color(0xFFFFF6C2).copy(alpha = 0.6f), 2.8f, Offset(15f, -9.5f + breathe))
                drawRoundRect(outfitAccent, Offset(-14f, -12f + breathe), Size(28f, 6f), CornerRadius(4f, 4f))
                drawLine(outfitAccent, Offset(-11f, -6f + breathe), Offset(0f, 14f + breathe), 3.5f)
                drawLine(outfitAccent, Offset(11f, -6f + breathe), Offset(0f, 14f + breathe), 3.5f)
                drawCircle(Color(0xFFE84855), 4.5f, Offset(0f, 2f + breathe))
                drawCircle(Color(0xFFFFF4B8), 2f, Offset(0f, 2f + breathe))
            }
            else -> {
                // Starter Emerald Tunic with golden adventurer sash
                drawLine(outfitAccent, Offset(-12f, -8f + breathe), Offset(12f, 12f + breathe), 4.2f)
            }
        }

        // 7. Hands
        drawCircle(skinColor, 4.5f, Offset(-17f, 4f + breathe - stride * 0.5f))
        drawCircle(skinColor, 4.5f, Offset(17f, 4f + breathe + stride * 0.5f))

        // 8. Head & Facial Expression
        val headY = -23f + breathe
        drawCircle(skinColor, 13.5f, Offset(0f, headY))

        val eyeOffsetX = facingX * 4f
        val eyeOffsetY = facingY * 2.2f
        drawCircle(Color(0xFF1F2B24), 2.3f, Offset(-4.5f + eyeOffsetX, headY + eyeOffsetY))
        drawCircle(Color(0xFF1F2B24), 2.3f, Offset(4.5f + eyeOffsetX, headY + eyeOffsetY))
        // Subtle eye glint
        drawCircle(Color.White.copy(alpha = 0.85f), 0.9f, Offset(-5.2f + eyeOffsetX, headY - 0.8f + eyeOffsetY))
        drawCircle(Color.White.copy(alpha = 0.85f), 0.9f, Offset(3.8f + eyeOffsetX, headY - 0.8f + eyeOffsetY))

        // 9. Hair Crown / Fringe (rendered unless full helmet covers it)
        if (appearance.hatId != "helm_steel") {
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(-14f, headY - 14.5f),
                size = Size(28f, 18f)
            )
            if (appearance.hairStyle == "gelombang") {
                drawCircle(hairColor, 5.5f, Offset(-11f, headY - 6f))
                drawCircle(hairColor, 5.5f, Offset(11f, headY - 6f))
            }
        }

        // 10. Headgear
        when (appearance.hatId) {
            "hat_none" -> Unit
            "hat_explorer" -> {
                drawOval(Color(0xFF7D4B28), Offset(-19f, headY - 14f), Size(38f, 11f))
                drawArc(Color(0xFF5D3418), 180f, 180f, true, Offset(-12f, headY - 22f), Size(24f, 17f))
                drawRect(Color(0xFFF2C14E), Offset(-11f, headY - 12f), Size(22f, 3f))
            }
            "hat_straw" -> {
                drawOval(Color(0xFFE7C568), Offset(-22f, headY - 13f), Size(44f, 12f))
                drawArc(Color(0xFFD9B24C), 180f, 180f, true, Offset(-12f, headY - 21f), Size(24f, 16f))
                drawRect(Color(0xFFD94E4E), Offset(-12f, headY - 11.5f), Size(24f, 3.5f))
            }
            "hood_ranger" -> {
                val hood = Path().apply {
                    moveTo(-16f, headY + 2f)
                    lineTo(-14f, headY - 16f)
                    lineTo(0f, headY - 24f)
                    lineTo(14f, headY - 16f)
                    lineTo(16f, headY + 2f)
                    lineTo(11f, headY - 8f)
                    lineTo(-11f, headY - 8f)
                    close()
                }
                drawPath(hood, Color(0xFF1B5E3F))
                drawPath(hood, Color(0xFFF2C14E), style = Stroke(width = 2f))
            }
            "helm_steel" -> {
                drawArc(Color(0xFF9AA8B6), 175f, 190f, true, Offset(-15.5f, headY - 16f), Size(31f, 24f))
                drawRect(Color(0xFF47535E), Offset(-10f, headY - 5f), Size(20f, 4.5f))
                // Turquoise plume
                val plume = Path().apply {
                    moveTo(-3f, headY - 15f)
                    lineTo(0f, headY - 28f)
                    lineTo(10f, headY - 22f)
                    lineTo(3f, headY - 15f)
                    close()
                }
                drawPath(plume, Color(0xFF3BB8D8))
            }
            "tiara_crystal" -> {
                val tiara = Path().apply {
                    moveTo(-12f, headY - 10f)
                    lineTo(-7f, headY - 19f)
                    lineTo(0f, headY - 25f)
                    lineTo(7f, headY - 19f)
                    lineTo(12f, headY - 10f)
                    close()
                }
                drawPath(tiara, Color(0xFFD9E3ED))
                drawCircle(Color(0xFFB888FF), 4.5f, Offset(0f, headY - 17f))
                drawCircle(Color.White, 1.8f, Offset(-1f, headY - 18f))
            }
            "crown_sovereign" -> {
                val crown = Path().apply {
                    moveTo(-13f, headY - 10f)
                    lineTo(-12f, headY - 23f)
                    lineTo(-5f, headY - 16f)
                    lineTo(0f, headY - 27f)
                    lineTo(5f, headY - 16f)
                    lineTo(12f, headY - 23f)
                    lineTo(13f, headY - 10f)
                    close()
                }
                drawPath(crown, Color(0xFFFFD65C))
                drawPath(crown, Color(0xFFB8841B), style = Stroke(width = 1.6f))
                drawCircle(Color(0xFFE84855), 3.2f, Offset(0f, headY - 14.5f))
                drawCircle(Color(0xFF3BB8D8), 2.3f, Offset(-7f, headY - 13.5f))
                drawCircle(Color(0xFF3BB8D8), 2.3f, Offset(7f, headY - 13.5f))
            }
        }

        // 11. Front Orbiting Prestige Aura Particles with Soft Glow Halos
        when (appearance.auraId) {
            "aura_leaf" -> {
                for (i in 0..3) {
                    val a = worldTime * 2.4f + i * (PI.toFloat() / 2f)
                    val ox = cos(a) * 28f
                    val oy = -8f + sin(a) * 14f
                    drawCircle(Color(0xFF3CCB7F).copy(alpha = 0.34f), 7.5f, Offset(ox, oy))
                    drawCircle(Color(0xFF5CE698), 3.5f, Offset(ox, oy))
                    drawCircle(Color(0xFFE6FFF0).copy(alpha = 0.85f), 1.4f, Offset(ox - 0.8f, oy - 0.8f))
                }
            }
            "aura_gold" -> {
                for (i in 0..4) {
                    val a = worldTime * 2.8f + i * (2f * PI.toFloat() / 5f)
                    val ox = cos(a) * 32f
                    val oy = -10f + sin(a) * 16f
                    drawCircle(Color(0xFFF2C14E).copy(alpha = 0.36f), 8.2f, Offset(ox, oy))
                    drawCircle(Color(0xFFFFF4B8), 3.6f, Offset(ox, oy))
                    drawCircle(Color.White.copy(alpha = 0.9f), 1.5f, Offset(ox, oy))
                }
            }
            "aura_aether" -> {
                for (i in 0..5) {
                    val a = worldTime * 3.1f + i * (PI.toFloat() / 3f)
                    val ox = cos(a) * 35f
                    val oy = -12f + sin(a) * 19f
                    val c = if (i % 2 == 0) Color(0xFFC49BFF) else Color(0xFF69D4F5)
                    drawCircle(c.copy(alpha = 0.34f), 9.2f, Offset(ox, oy))
                    drawCircle(c, 4.2f, Offset(ox, oy))
                    drawCircle(Color.White.copy(alpha = 0.88f), 1.6f, Offset(ox, oy))
                }
            }
        }

        // 12. Double-Layered Tool Swing Arc FX (wide golden bloom + crisp core)
        if (swingTimer > 0f) {
            val ratio = (swingTimer / 0.28f).coerceIn(0f, 1f)
            val angleDeg = kotlin.math.atan2(facingY, facingX) * 180f / PI.toFloat()
            drawArc(
                color = Color(0xFFFFD54F).copy(alpha = ratio * 0.40f),
                startAngle = angleDeg - 54f,
                sweepAngle = 108f,
                useCenter = false,
                topLeft = Offset(-46f, -46f),
                size = Size(92f, 92f),
                style = Stroke(width = 14f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFFFFF8DC).copy(alpha = ratio * 0.95f),
                startAngle = angleDeg - 50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(-44f, -44f),
                size = Size(88f, 88f),
                style = Stroke(width = 6.5f, cap = StrokeCap.Round)
            )
        }
    }
}
