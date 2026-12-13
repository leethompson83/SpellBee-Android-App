package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BoardTheme
import com.example.data.StickerCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StickerBadge(
    stickerId: String,
    size: Dp = 64.dp,
    locked: Boolean = false,
    modifier: Modifier = Modifier
) {
    val definition = StickerCatalog.byId(stickerId)
    val bgTint = if (locked) Color(0xFFE2E8F0) else (definition?.badgeColor ?: Color(0xFFFEF3C7))

    // Die-cut glossy white sticker rim with subtle elevation
    Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = if (locked) 0.dp else 5.dp,
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)

                // Soft pastel sticker backing circle
                drawCircle(
                    color = bgTint,
                    radius = radius,
                    center = center
                )

                if (!locked) {
                    // Subtle glossy highlight arc at top
                    drawCircle(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                            startY = 0f,
                            endY = this.size.height * 0.55f
                        ),
                        radius = radius * 0.92f,
                        center = center
                    )
                    drawStickerArt(stickerId)
                } else {
                    // Subtle silhouette star for locked state
                    drawFivePointStar(
                        center = center,
                        outerRadius = radius * 0.52f,
                        innerRadius = radius * 0.24f,
                        color = Color(0xFF94A3B8).copy(alpha = 0.45f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStickerArt(stickerId: String) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = size.minDimension / 2f

    when (stickerId) {
        "golden_bee" -> {
            // Wings
            drawOval(
                color = Color(0xFFBAE6FD),
                topLeft = Offset(cx - r * 0.48f, cy - r * 0.58f),
                size = Size(r * 0.48f, r * 0.42f)
            )
            drawOval(
                color = Color(0xFFE0F2FE),
                topLeft = Offset(cx + r * 0.02f, cy - r * 0.58f),
                size = Size(r * 0.48f, r * 0.42f)
            )
            // Body
            drawOval(
                color = Color(0xFFFBBF24),
                topLeft = Offset(cx - r * 0.58f, cy - r * 0.30f),
                size = Size(r * 1.16f, r * 0.78f)
            )
            // Stripes
            drawLine(
                color = Color(0xFF451A03),
                start = Offset(cx - r * 0.14f, cy - r * 0.26f),
                end = Offset(cx - r * 0.14f, cy + r * 0.44f),
                strokeWidth = r * 0.16f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF451A03),
                start = Offset(cx + r * 0.16f, cy - r * 0.24f),
                end = Offset(cx + r * 0.16f, cy + r * 0.42f),
                strokeWidth = r * 0.15f,
                cap = StrokeCap.Round
            )
            // Face
            drawCircle(color = Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx - r * 0.36f, cy + r * 0.02f))
            drawCircle(color = Color(0xFFFB7185), radius = r * 0.08f, center = Offset(cx - r * 0.38f, cy + r * 0.18f))
            // Antenna
            drawLine(
                color = Color(0xFF451A03),
                start = Offset(cx - r * 0.35f, cy - r * 0.28f),
                end = Offset(cx - r * 0.50f, cy - r * 0.52f),
                strokeWidth = r * 0.06f,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFF451A03), radius = r * 0.06f, center = Offset(cx - r * 0.50f, cy - r * 0.52f))
        }

        "shooting_star" -> {
            // Comet tail arcs
            drawLine(
                color = Color(0xFF38BDF8),
                start = Offset(cx - r * 0.62f, cy + r * 0.38f),
                end = Offset(cx + r * 0.05f, cy - r * 0.05f),
                strokeWidth = r * 0.18f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFDE047),
                start = Offset(cx - r * 0.52f, cy + r * 0.18f),
                end = Offset(cx + r * 0.10f, cy - r * 0.12f),
                strokeWidth = r * 0.12f,
                cap = StrokeCap.Round
            )
            drawFivePointStar(
                center = Offset(cx + r * 0.16f, cy - r * 0.10f),
                outerRadius = r * 0.52f,
                innerRadius = r * 0.24f,
                color = Color(0xFFF59E0B)
            )
            drawFivePointStar(
                center = Offset(cx + r * 0.16f, cy - r * 0.10f),
                outerRadius = r * 0.38f,
                innerRadius = r * 0.17f,
                color = Color(0xFFFDE047)
            )
        }

        "rainbow_arc" -> {
            val colors = listOf(
                Color(0xFFEF4444),
                Color(0xFFF97316),
                Color(0xFFFACC15),
                Color(0xFF22C55E),
                Color(0xFF3B82F6)
            )
            colors.forEachIndexed { idx, color ->
                val inset = r * (0.16f + idx * 0.11f)
                val arcSize = Size(w - inset * 2f, h - inset * 2f)
                drawArc(
                    color = color,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(inset, inset + r * 0.18f),
                    size = arcSize,
                    style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
                )
            }
            // Fluffy white clouds at ends
            drawCircle(color = Color.White, radius = r * 0.22f, center = Offset(cx - r * 0.45f, cy + r * 0.26f))
            drawCircle(color = Color.White, radius = r * 0.18f, center = Offset(cx - r * 0.28f, cy + r * 0.30f))
            drawCircle(color = Color.White, radius = r * 0.22f, center = Offset(cx + r * 0.45f, cy + r * 0.26f))
            drawCircle(color = Color.White, radius = r * 0.18f, center = Offset(cx + r * 0.28f, cy + r * 0.30f))
        }

        "space_rocket" -> {
            rotate(degrees = -28f, pivot = Offset(cx, cy)) {
                // Flame
                val flame = Path().apply {
                    moveTo(cx - r * 0.16f, cy + r * 0.36f)
                    lineTo(cx, cy + r * 0.72f)
                    lineTo(cx + r * 0.16f, cy + r * 0.36f)
                    close()
                }
                drawPath(flame, color = Color(0xFFF97316))
                // Fins
                val leftFin = Path().apply {
                    moveTo(cx - r * 0.24f, cy + r * 0.08f)
                    lineTo(cx - r * 0.48f, cy + r * 0.42f)
                    lineTo(cx - r * 0.20f, cy + r * 0.36f)
                    close()
                }
                val rightFin = Path().apply {
                    moveTo(cx + r * 0.24f, cy + r * 0.08f)
                    lineTo(cx + r * 0.48f, cy + r * 0.42f)
                    lineTo(cx + r * 0.20f, cy + r * 0.36f)
                    close()
                }
                drawPath(leftFin, color = Color(0xFFEF4444))
                drawPath(rightFin, color = Color(0xFFEF4444))
                // Body
                drawOval(
                    color = Color.White,
                    topLeft = Offset(cx - r * 0.26f, cy - r * 0.56f),
                    size = Size(r * 0.52f, r * 0.98f)
                )
                // Nose cone
                val nose = Path().apply {
                    moveTo(cx, cy - r * 0.64f)
                    lineTo(cx - r * 0.20f, cy - r * 0.30f)
                    lineTo(cx + r * 0.20f, cy - r * 0.30f)
                    close()
                }
                drawPath(nose, color = Color(0xFFEF4444))
                // Window
                drawCircle(color = Color(0xFF2563EB), radius = r * 0.15f, center = Offset(cx, cy - r * 0.06f))
                drawCircle(color = Color(0xFF93C5FD), radius = r * 0.10f, center = Offset(cx, cy - r * 0.06f))
            }
        }

        "royal_crown" -> {
            val crownPath = Path().apply {
                moveTo(cx - r * 0.55f, cy + r * 0.32f)
                lineTo(cx - r * 0.60f, cy - r * 0.24f)
                lineTo(cx - r * 0.24f, cy + r * 0.04f)
                lineTo(cx, cy - r * 0.44f)
                lineTo(cx + r * 0.24f, cy + r * 0.04f)
                lineTo(cx + r * 0.60f, cy - r * 0.24f)
                lineTo(cx + r * 0.55f, cy + r * 0.32f)
                close()
            }
            drawPath(crownPath, color = Color(0xFFF59E0B))
            drawPath(
                crownPath,
                color = Color(0xFFD97706),
                style = Stroke(width = r * 0.06f, join = StrokeJoin.Round)
            )
            // Jewels
            drawCircle(color = Color(0xFFEF4444), radius = r * 0.09f, center = Offset(cx, cy + r * 0.10f))
            drawCircle(color = Color(0xFF3B82F6), radius = r * 0.07f, center = Offset(cx - r * 0.30f, cy + r * 0.14f))
            drawCircle(color = Color(0xFF10B981), radius = r * 0.07f, center = Offset(cx + r * 0.30f, cy + r * 0.14f))
            // Tip pearls
            drawCircle(color = Color(0xFFFDE047), radius = r * 0.09f, center = Offset(cx, cy - r * 0.46f))
            drawCircle(color = Color(0xFFFDE047), radius = r * 0.08f, center = Offset(cx - r * 0.60f, cy - r * 0.26f))
            drawCircle(color = Color(0xFFFDE047), radius = r * 0.08f, center = Offset(cx + r * 0.60f, cy - r * 0.26f))
        }

        "party_cupcake" -> {
            // Wrapper base
            val wrapper = Path().apply {
                moveTo(cx - r * 0.42f, cy + r * 0.04f)
                lineTo(cx - r * 0.30f, cy + r * 0.54f)
                lineTo(cx + r * 0.30f, cy + r * 0.54f)
                lineTo(cx + r * 0.42f, cy + r * 0.04f)
                close()
            }
            drawPath(wrapper, color = Color(0xFF38BDF8))
            // Frosting swirl
            drawCircle(color = Color(0xFFF472B6), radius = r * 0.34f, center = Offset(cx, cy - r * 0.10f))
            drawCircle(color = Color(0xFFF9A8D4), radius = r * 0.22f, center = Offset(cx - r * 0.26f, cy + r * 0.02f))
            drawCircle(color = Color(0xFFF9A8D4), radius = r * 0.22f, center = Offset(cx + r * 0.26f, cy + r * 0.02f))
            drawCircle(color = Color(0xFFFBCFE8), radius = r * 0.20f, center = Offset(cx, cy - r * 0.28f))
            // Cherry on top
            drawCircle(color = Color(0xFFEF4444), radius = r * 0.13f, center = Offset(cx, cy - r * 0.48f))
            // Sprinkles
            drawCircle(color = Color(0xFFFACC15), radius = r * 0.05f, center = Offset(cx - r * 0.16f, cy - r * 0.14f))
            drawCircle(color = Color(0xFF34D399), radius = r * 0.05f, center = Offset(cx + r * 0.18f, cy - r * 0.08f))
            drawCircle(color = Color.White, radius = r * 0.05f, center = Offset(cx, cy + r * 0.02f))
        }

        "saturn_planet" -> {
            // Planet body
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1))
                ),
                radius = r * 0.42f,
                center = Offset(cx, cy)
            )
            // Tilted glowing ring
            rotate(degrees = -22f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(cx - r * 0.72f, cy - r * 0.16f),
                    size = Size(r * 1.44f, r * 0.32f),
                    style = Stroke(width = r * 0.13f)
                )
            }
            // Mini sparkle
            drawCircle(color = Color(0xFFFDE047), radius = r * 0.07f, center = Offset(cx + r * 0.44f, cy - r * 0.44f))
        }

        "friendly_dino" -> {
            // Spikes
            drawCircle(color = Color(0xFFF59E0B), radius = r * 0.10f, center = Offset(cx - r * 0.16f, cy - r * 0.44f))
            drawCircle(color = Color(0xFFF59E0B), radius = r * 0.10f, center = Offset(cx - r * 0.34f, cy - r * 0.24f))
            drawCircle(color = Color(0xFFF59E0B), radius = r * 0.10f, center = Offset(cx - r * 0.40f, cy + r * 0.02f))
            // Dino body & head
            drawOval(
                color = Color(0xFF10B981),
                topLeft = Offset(cx - r * 0.44f, cy - r * 0.04f),
                size = Size(r * 0.72f, r * 0.56f)
            )
            drawRoundRect(
                color = Color(0xFF10B981),
                topLeft = Offset(cx - r * 0.12f, cy - r * 0.50f),
                size = Size(r * 0.62f, r * 0.44f),
                cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
            )
            // Belly
            drawOval(
                color = Color(0xFFA7F3D0),
                topLeft = Offset(cx - r * 0.14f, cy + r * 0.06f),
                size = Size(r * 0.34f, r * 0.36f)
            )
            // Eye & smile
            drawCircle(color = Color(0xFF064E3B), radius = r * 0.07f, center = Offset(cx + r * 0.26f, cy - r * 0.32f))
            drawCircle(color = Color(0xFFFB7185), radius = r * 0.07f, center = Offset(cx + r * 0.34f, cy - r * 0.18f))
        }

        "magic_wand" -> {
            drawLine(
                color = Color(0xFF7C3AED),
                start = Offset(cx - r * 0.48f, cy + r * 0.48f),
                end = Offset(cx + r * 0.14f, cy - r * 0.14f),
                strokeWidth = r * 0.14f,
                cap = StrokeCap.Round
            )
            drawFivePointStar(
                center = Offset(cx + r * 0.20f, cy - r * 0.20f),
                outerRadius = r * 0.42f,
                innerRadius = r * 0.20f,
                color = Color(0xFFFACC15)
            )
            // Sparkles
            drawCircle(color = Color(0xFFEC4899), radius = r * 0.07f, center = Offset(cx - r * 0.32f, cy - r * 0.26f))
            drawCircle(color = Color(0xFF38BDF8), radius = r * 0.06f, center = Offset(cx + r * 0.46f, cy + r * 0.22f))
        }

        "butterfly" -> {
            // Upper wings
            drawOval(
                color = Color(0xFFF97316),
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.48f),
                size = Size(r * 0.56f, r * 0.48f)
            )
            drawOval(
                color = Color(0xFFF97316),
                topLeft = Offset(cx + r * 0.06f, cy - r * 0.48f),
                size = Size(r * 0.56f, r * 0.48f)
            )
            // Lower wings
            drawOval(
                color = Color(0xFFFBBF24),
                topLeft = Offset(cx - r * 0.50f, cy + r * 0.02f),
                size = Size(r * 0.44f, r * 0.42f)
            )
            drawOval(
                color = Color(0xFFFBBF24),
                topLeft = Offset(cx + r * 0.06f, cy + r * 0.02f),
                size = Size(r * 0.44f, r * 0.42f)
            )
            // Wing spots
            drawCircle(color = Color(0xFFFEF08A), radius = r * 0.11f, center = Offset(cx - r * 0.34f, cy - r * 0.24f))
            drawCircle(color = Color(0xFFFEF08A), radius = r * 0.11f, center = Offset(cx + r * 0.34f, cy - r * 0.24f))
            // Body
            drawRoundRect(
                color = Color(0xFF451A03),
                topLeft = Offset(cx - r * 0.09f, cy - r * 0.34f),
                size = Size(r * 0.18f, r * 0.72f),
                cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
            )
        }

        "trophy_cup" -> {
            // Handles
            drawCircle(
                color = Color(0xFFD97706),
                radius = r * 0.22f,
                center = Offset(cx - r * 0.36f, cy - r * 0.12f),
                style = Stroke(width = r * 0.09f)
            )
            drawCircle(
                color = Color(0xFFD97706),
                radius = r * 0.22f,
                center = Offset(cx + r * 0.36f, cy - r * 0.12f),
                style = Stroke(width = r * 0.09f)
            )
            // Cup body
            val cup = Path().apply {
                moveTo(cx - r * 0.36f, cy - r * 0.44f)
                lineTo(cx + r * 0.36f, cy - r * 0.44f)
                lineTo(cx + r * 0.24f, cy + r * 0.14f)
                lineTo(cx - r * 0.24f, cy + r * 0.14f)
                close()
            }
            drawPath(cup, color = Color(0xFFF59E0B))
            // Stem & Base
            drawRect(
                color = Color(0xFFD97706),
                topLeft = Offset(cx - r * 0.08f, cy + r * 0.14f),
                size = Size(r * 0.16f, r * 0.24f)
            )
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(cx - r * 0.30f, cy + r * 0.36f),
                size = Size(r * 0.60f, r * 0.18f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
            drawFivePointStar(
                center = Offset(cx, cy - r * 0.16f),
                outerRadius = r * 0.18f,
                innerRadius = r * 0.08f,
                color = Color(0xFFFEF08A)
            )
        }

        else -> {
            // super_lightning
            val bolt = Path().apply {
                moveTo(cx + r * 0.08f, cy - r * 0.60f)
                lineTo(cx - r * 0.36f, cy + r * 0.06f)
                lineTo(cx + r * 0.02f, cy + r * 0.06f)
                lineTo(cx - r * 0.12f, cy + r * 0.60f)
                lineTo(cx + r * 0.38f, cy - r * 0.08f)
                lineTo(cx + r * 0.02f, cy - r * 0.08f)
                close()
            }
            drawPath(bolt, color = Color(0xFFFACC15))
            drawPath(
                bolt,
                color = Color(0xFFEA580C),
                style = Stroke(width = r * 0.07f, join = StrokeJoin.Round)
            )
        }
    }
}

private fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    val angleStep = PI / 5.0
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * angleStep - PI / 2.0
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

@Composable
fun BoardBackdropCanvas(
    theme: BoardTheme,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (theme) {
            BoardTheme.SUNNY_MEADOW -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF60A5FA), Color(0xFFBAE6FD), Color(0xFFFEF9C3))
                    )
                )
                // Sun
                drawCircle(
                    color = Color(0xFFFDE047),
                    radius = w * 0.09f,
                    center = Offset(w * 0.84f, h * 0.18f)
                )
                // Soft clouds
                drawCloud(Offset(w * 0.22f, h * 0.22f), w * 0.08f)
                drawCloud(Offset(w * 0.56f, h * 0.16f), w * 0.065f)
                // Rolling hills
                drawOval(
                    color = Color(0xFF4ADE80),
                    topLeft = Offset(-w * 0.18f, h * 0.62f),
                    size = Size(w * 0.85f, h * 0.60f)
                )
                drawOval(
                    color = Color(0xFF22C55E),
                    topLeft = Offset(w * 0.35f, h * 0.58f),
                    size = Size(w * 0.85f, h * 0.65f)
                )
            }

            BoardTheme.STARRY_SPACE -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF312E81))
                    )
                )
                // Glowing nebula blobs
                drawCircle(
                    color = Color(0xFF7C3AED).copy(alpha = 0.28f),
                    radius = w * 0.30f,
                    center = Offset(w * 0.22f, h * 0.32f)
                )
                drawCircle(
                    color = Color(0xFFEC4899).copy(alpha = 0.22f),
                    radius = w * 0.26f,
                    center = Offset(w * 0.78f, h * 0.72f)
                )
                // Crescent moon
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = w * 0.08f,
                    center = Offset(w * 0.82f, h * 0.20f)
                )
                drawCircle(
                    color = Color(0xFF15183D),
                    radius = w * 0.07f,
                    center = Offset(w * 0.85f, h * 0.17f)
                )
                // Twinkling stars
                val starOffsets = listOf(
                    Offset(0.12f, 0.18f), Offset(0.32f, 0.14f), Offset(0.54f, 0.22f),
                    Offset(0.18f, 0.68f), Offset(0.42f, 0.76f), Offset(0.68f, 0.52f),
                    Offset(0.88f, 0.64f), Offset(0.28f, 0.44f), Offset(0.62f, 0.84f)
                )
                starOffsets.forEachIndexed { idx, frac ->
                    drawCircle(
                        color = if (idx % 2 == 0) Color.White else Color(0xFFFDE047),
                        radius = if (idx % 3 == 0) 4.5f else 3f,
                        center = Offset(w * frac.x, h * frac.y)
                    )
                }
            }

            BoardTheme.CANDY_CLOUDS -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFBCFE8), Color(0xFFFDE68A), Color(0xFFDDD6FE))
                    )
                )
                drawCloud(Offset(w * 0.20f, h * 0.28f), w * 0.10f)
                drawCloud(Offset(w * 0.76f, h * 0.24f), w * 0.09f)
                drawCloud(Offset(w * 0.48f, h * 0.76f), w * 0.13f)
                drawCloud(Offset(w * 0.15f, h * 0.82f), w * 0.10f)
                drawCloud(Offset(w * 0.85f, h * 0.80f), w * 0.11f)
            }

            BoardTheme.OCEAN_REEF -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF38BDF8), Color(0xFF06B6D4), Color(0xFF0284C7))
                    )
                )
                // Sandy ocean floor
                drawOval(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(-w * 0.10f, h * 0.78f),
                    size = Size(w * 1.20f, h * 0.45f)
                )
                // Rising bubbles
                val bubbles = listOf(
                    Triple(0.16f, 0.65f, 12f),
                    Triple(0.20f, 0.45f, 8f),
                    Triple(0.15f, 0.28f, 6f),
                    Triple(0.80f, 0.60f, 14f),
                    Triple(0.84f, 0.36f, 9f),
                    Triple(0.52f, 0.24f, 7f)
                )
                bubbles.forEach { (fx, fy, rad) ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.42f),
                        radius = rad,
                        center = Offset(w * fx, h * fy),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCloud(center: Offset, radius: Float) {
    val cloudColor = Color.White.copy(alpha = 0.88f)
    drawCircle(cloudColor, radius = radius, center = center)
    drawCircle(cloudColor, radius = radius * 0.82f, center = Offset(center.x - radius * 0.85f, center.y + radius * 0.20f))
    drawCircle(cloudColor, radius = radius * 0.78f, center = Offset(center.x + radius * 0.85f, center.y + radius * 0.22f))
}
