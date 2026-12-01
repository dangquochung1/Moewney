package app.meowney.feature.notes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.meowney.core.notes.Mood
import app.meowney.core.ui.ThemeSeason
import kotlin.math.cos
import kotlin.math.sin

/**
 * A mood as a little face in the season's dress, drawn smooth so it stays crisp at any size:
 * spring a sakura blossom, summer a sunflower / daisy / dandelion, autumn a persimmon with a
 * maple leaf, winter a soap bubble. Happier days are brighter, sadder ones duller.
 * No mood is a pale grey circle.
 */
@Composable
fun MoodFace(mood: Mood?, season: ThemeSeason, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    Canvas(modifier.size(size)) {
        drawMoodFace(season, mood?.level, center, this.size.minDimension / 2f * 0.9f)
    }
}

/** The main colour of a mood's face in [season] (bars and dots next to it use it). */
fun moodColor(level: Int?, season: ThemeSeason): Color = when (level) {
    null -> EMPTY
    else -> body(season, level.coerceIn(1, 5))
}

private val EMPTY = Color(0xFFE4E8EE)
private val INK = Color(0xFF4A2F33)
private val TEAR = Color(0xFF6EC1F2)
private val BLUSH = Color(0xFFFF8FA8)

private fun body(season: ThemeSeason, level: Int): Color = when (season) {
    ThemeSeason.SPRING -> listOf(0xFFB9636F, 0xFFEE93AE, 0xFFF6B5C8, 0xFFFAD0DD, 0xFFFFF0F4)
    ThemeSeason.SUMMER -> listOf(0xFFE3E2DA, 0xFFF3F2EC, 0xFFFFD54A, 0xFFFFD447, 0xFFFFC628)
    ThemeSeason.AUTUMN -> listOf(0xFFA2633F, 0xFFD9955A, 0xFFF5BC59, 0xFFF79E45, 0xFFFF8F33)
    ThemeSeason.WINTER -> listOf(0xFFB9D8EE, 0xFFC9E3F6, 0xFFD6ECFA, 0xFFDDF0FC, 0xFFE6F5FF)
}[level - 1].let { Color(it) }

/** Draws the face of mood [level] (1 = crying … 5 = laughing, null = none) centred on [c], radius [r]. */
fun DrawScope.drawMoodFace(season: ThemeSeason, level: Int?, c: Offset, r: Float) {
    if (level == null) {
        drawCircle(EMPTY, r, c)
        return
    }
    val l = level.coerceIn(1, 5)
    when (season) {
        ThemeSeason.SPRING -> blossom(c, r, l)
        ThemeSeason.SUMMER -> summerFlower(c, r, l)
        ThemeSeason.AUTUMN -> persimmon(c, r, l)
        ThemeSeason.WINTER -> bubble(c, r, l)
    }
    face(c, r, l, blush = season != ThemeSeason.WINTER || l >= 4)
}

// ------------------------------------------------------------------ bodies

private fun DrawScope.blossom(c: Offset, r: Float, l: Int) {
    val fill = body(ThemeSeason.SPRING, l)
    val edge = lerp(fill, Color(0xFFD9708F), 0.35f)
    // five round petals round a big face
    for (k in 0 until 5) {
        val a = Math.toRadians(-90.0 + k * 72.0)
        val p = Offset(c.x + cos(a).toFloat() * r * 0.52f, c.y + sin(a).toFloat() * r * 0.52f)
        drawCircle(edge, r * 0.5f, p)
        drawCircle(fill, r * 0.44f, p)
    }
    drawCircle(fill, r * 0.66f, c)
    when (l) {
        5 -> flowerPin(Offset(c.x - r * 0.62f, c.y - r * 0.66f), r * 0.3f, Color(0xFFF7A8C4))
        4 -> leaf(Offset(c.x + r * 0.62f, c.y - r * 0.7f), r * 0.32f, 35f, Color(0xFF8CCB6B))
        1 -> twig(Offset(c.x - r * 0.5f, c.y - r * 0.78f), r)
    }
}

private fun DrawScope.summerFlower(c: Offset, r: Float, l: Int) {
    when (l) {
        5 -> {
            // a sunflower with two leaves
            leaf(Offset(c.x - r * 0.62f, c.y + r * 0.78f), r * 0.36f, -40f, Color(0xFF6DBE45))
            leaf(Offset(c.x + r * 0.62f, c.y + r * 0.78f), r * 0.36f, 40f, Color(0xFF6DBE45))
            for (k in 0 until 12) rotate(k * 30f, c) {
                drawOval(Color(0xFFFFB81C), Offset(c.x - r * 0.16f, c.y - r), Size(r * 0.32f, r * 0.5f))
            }
            drawCircle(body(ThemeSeason.SUMMER, 5), r * 0.72f, c)
        }
        4 -> {
            // a yellow puff with a white tuft
            puff(c, r, body(ThemeSeason.SUMMER, 4), lerp(body(ThemeSeason.SUMMER, 4), Color(0xFFE0A800), 0.3f))
            drawCircle(Color.White, r * 0.2f, Offset(c.x + r * 0.55f, c.y - r * 0.62f))
            drawCircle(Color.White, r * 0.16f, Offset(c.x + r * 0.78f, c.y - r * 0.42f))
            drawCircle(Color.White, r * 0.14f, Offset(c.x + r * 0.36f, c.y - r * 0.8f))
        }
        3 -> {
            // a daisy: white petals round a yellow face
            for (k in 0 until 10) rotate(k * 36f, c) {
                drawOval(Color(0xFFE9E9E3), Offset(c.x - r * 0.21f, c.y - r * 1.0f), Size(r * 0.42f, r * 0.58f))
                drawOval(Color.White, Offset(c.x - r * 0.18f, c.y - r * 0.97f), Size(r * 0.36f, r * 0.52f))
            }
            drawCircle(body(ThemeSeason.SUMMER, 3), r * 0.62f, c)
        }
        else -> {
            // a dandelion clock; the saddest one has lost a puff of seeds
            puff(c, r, body(ThemeSeason.SUMMER, l), Color(0xFFD6D5CC))
            for (k in 0 until 16) {
                val a = Math.toRadians(k * 22.5).toFloat()
                drawLine(Color.White, Offset(c.x + cos(a) * r * 0.78f, c.y + sin(a) * r * 0.78f), Offset(c.x + cos(a) * r * 0.98f, c.y + sin(a) * r * 0.98f), strokeWidth = r * 0.04f, cap = StrokeCap.Round)
            }
            if (l == 1) {
                drawCircle(Color(0xFFF7FAFC), r * 0.34f, Offset(c.x + r * 0.72f, c.y - r * 0.62f))
                for (k in 0 until 3) {
                    val s = Offset(c.x + r * (1.0f + k * 0.16f), c.y - r * (0.95f + k * 0.12f))
                    drawLine(Color(0xFFBDBCB2), s, Offset(s.x - r * 0.12f, s.y + r * 0.12f), strokeWidth = r * 0.03f)
                    drawCircle(Color(0xFFE6E5DE), r * 0.05f, s)
                }
            }
        }
    }
}

private fun DrawScope.persimmon(c: Offset, r: Float, l: Int) {
    val fill = body(ThemeSeason.AUTUMN, l)
    val shade = lerp(fill, Color(0xFF7A3A1C), 0.25f)
    val oval = Size(r * 2f, r * 1.84f)
    drawOval(shade, Offset(c.x - r, c.y - r * 0.86f), oval)
    drawOval(fill, Offset(c.x - r * 0.96f, c.y - r * 0.9f), Size(r * 1.92f, r * 1.76f))
    drawOval(Color.White.copy(alpha = 0.3f), Offset(c.x - r * 0.62f, c.y - r * 0.68f), Size(r * 0.5f, r * 0.3f))
    // the calyx: four little leaves on top (brown and drooping when sad)
    val calyx = if (l <= 2) Color(0xFF8A6A3C) else Color(0xFF5E9E45)
    val top = Offset(c.x, c.y - r * 0.86f)
    for (k in 0 until 4) {
        val ang = -60f + k * 40f + if (l <= 2) 15f else 0f
        leaf(Offset(top.x + (k - 1.5f) * r * 0.16f, top.y), r * 0.24f, ang, calyx)
    }
    drawCircle(Color(0xFF6B4A2B), r * 0.07f, top)
    when (l) {
        5 -> mapleLeaf(Offset(c.x - r * 0.72f, c.y - r * 0.6f), r * 0.36f, -20f, Color(0xFFE2453A))
        1 -> {
            // a crack
            val crack = Path().apply {
                moveTo(c.x + r * 0.55f, c.y - r * 0.55f)
                lineTo(c.x + r * 0.42f, c.y - r * 0.38f)
                lineTo(c.x + r * 0.55f, c.y - r * 0.26f)
                lineTo(c.x + r * 0.44f, c.y - r * 0.1f)
            }
            drawPath(crack, Color(0xFF5A3420), style = Stroke(r * 0.05f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.bubble(c: Offset, r: Float, l: Int) {
    val tint = body(ThemeSeason.WINTER, l)
    if (l == 1) {
        // burst: a splash with droplets flying off
        val splash = Path()
        for (k in 0 until 16) {
            val a = Math.toRadians(-90.0 + k * 22.5)
            val rr = if (k % 2 == 0) r * 1.02f else r * 0.78f
            val p = Offset(c.x + cos(a).toFloat() * rr, c.y + sin(a).toFloat() * rr)
            if (k == 0) splash.moveTo(p.x, p.y) else splash.lineTo(p.x, p.y)
        }
        splash.close()
        drawPath(splash, tint)
        drawPath(splash, Color.White.copy(alpha = 0.8f), style = Stroke(r * 0.05f))
        for ((dx, dy) in listOf(-1.1f to -0.7f, 1.12f to -0.5f, 1.0f to 0.85f)) drawCircle(tint, r * 0.09f, Offset(c.x + dx * r, c.y + dy * r))
        return
    }
    if (l == 2) {
        // huddled with two small bubbles
        smallBubble(Offset(c.x - r * 0.86f, c.y + r * 0.5f), r * 0.32f, tint)
        smallBubble(Offset(c.x + r * 0.88f, c.y + r * 0.42f), r * 0.26f, tint)
    }
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.95f), tint), Offset(c.x - r * 0.25f, c.y - r * 0.3f), r * 1.3f), r, c)
    // a film of colours round the rim
    drawArc(Color(0x66FFB3D1), 200f, 70f, false, Offset(c.x - r * 0.9f, c.y - r * 0.9f), Size(r * 1.8f, r * 1.8f), style = Stroke(r * 0.08f))
    drawArc(Color(0x66A6E3FF), 20f, 80f, false, Offset(c.x - r * 0.9f, c.y - r * 0.9f), Size(r * 1.8f, r * 1.8f), style = Stroke(r * 0.08f))
    drawCircle(Color.White.copy(alpha = 0.9f), r, c, style = Stroke(r * 0.07f))
    drawOval(Color.White, Offset(c.x - r * 0.62f, c.y - r * 0.68f), Size(r * 0.34f, r * 0.22f))
    drawCircle(Color.White, r * 0.06f, Offset(c.x - r * 0.2f, c.y - r * 0.72f))
    if (l >= 4) smallBubble(Offset(c.x + r * 0.86f, c.y - r * 0.74f), r * 0.2f, tint)
    if (l == 5) smallBubble(Offset(c.x + r * 1.0f, c.y - r * 0.28f), r * 0.13f, tint)
}

private fun DrawScope.smallBubble(c: Offset, r: Float, tint: Color) {
    drawCircle(Brush.radialGradient(listOf(Color.White, tint), Offset(c.x - r * 0.3f, c.y - r * 0.3f), r * 1.4f), r, c)
    drawCircle(Color.White.copy(alpha = 0.9f), r, c, style = Stroke(r * 0.14f))
    drawCircle(Color.White, r * 0.2f, Offset(c.x - r * 0.35f, c.y - r * 0.35f))
}

/** A round, scalloped puff (a dandelion clock or a pom-pom). */
private fun DrawScope.puff(c: Offset, r: Float, fill: Color, shade: Color) {
    for (k in 0 until 12) {
        val a = Math.toRadians(k * 30.0)
        val p = Offset(c.x + cos(a).toFloat() * r * 0.78f, c.y + sin(a).toFloat() * r * 0.78f)
        drawCircle(shade, r * 0.24f, p)
    }
    for (k in 0 until 12) {
        val a = Math.toRadians(k * 30.0)
        val p = Offset(c.x + cos(a).toFloat() * r * 0.74f, c.y + sin(a).toFloat() * r * 0.74f)
        drawCircle(fill, r * 0.22f, p)
    }
    drawCircle(fill, r * 0.8f, c)
}

// ------------------------------------------------------------------ little extras

private fun DrawScope.leaf(c: Offset, r: Float, angle: Float, color: Color) = rotate(angle, c) {
    drawOval(color, Offset(c.x - r * 0.42f, c.y - r), Size(r * 0.84f, r * 1.6f))
    drawLine(lerp(color, Color.Black, 0.2f), Offset(c.x, c.y - r * 0.85f), Offset(c.x, c.y + r * 0.5f), strokeWidth = r * 0.08f)
}

private fun DrawScope.flowerPin(c: Offset, r: Float, color: Color) {
    for (k in 0 until 5) {
        val a = Math.toRadians(-90.0 + k * 72.0)
        drawCircle(color, r * 0.5f, Offset(c.x + cos(a).toFloat() * r * 0.5f, c.y + sin(a).toFloat() * r * 0.5f))
    }
    drawCircle(Color(0xFFFFD86B), r * 0.32f, c)
}

private fun DrawScope.mapleLeaf(c: Offset, r: Float, angle: Float, color: Color) = rotate(angle, c) {
    val path = Path()
    for (k in 0 until 10) {
        val a = Math.toRadians(-90.0 + k * 36.0)
        val rr = if (k % 2 == 0) r else r * 0.5f
        val p = Offset(c.x + cos(a).toFloat() * rr, c.y + sin(a).toFloat() * rr)
        if (k == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
    }
    path.close()
    drawPath(path, color)
    drawLine(lerp(color, Color.Black, 0.25f), c, Offset(c.x, c.y + r * 1.1f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
}

private fun DrawScope.twig(c: Offset, r: Float) {
    val brown = Color(0xFF7A5541)
    drawLine(brown, c, Offset(c.x + r * 0.22f, c.y - r * 0.24f), strokeWidth = r * 0.07f, cap = StrokeCap.Round)
    drawLine(brown, Offset(c.x + r * 0.1f, c.y - r * 0.1f), Offset(c.x - r * 0.08f, c.y - r * 0.2f), strokeWidth = r * 0.05f, cap = StrokeCap.Round)
}

// ------------------------------------------------------------------ the face

private fun DrawScope.face(c: Offset, r: Float, l: Int, blush: Boolean) {
    val eyeY = c.y - r * 0.06f
    val dx = r * 0.3f
    val w = r * 0.075f
    if (blush) {
        val a = if (l >= 4) 0.55f else 0.3f
        drawOval(BLUSH.copy(alpha = a), Offset(c.x - dx - r * 0.24f, eyeY + r * 0.12f), Size(r * 0.26f, r * 0.15f))
        drawOval(BLUSH.copy(alpha = a), Offset(c.x + dx - r * 0.02f, eyeY + r * 0.12f), Size(r * 0.26f, r * 0.15f))
    }
    when (l) {
        5 -> for (s in listOf(-1f, 1f)) {
            // happy closed eyes: ^ ^
            val e = Offset(c.x + s * dx, eyeY + r * 0.02f)
            drawArc(INK, 200f, 140f, false, Offset(e.x - r * 0.12f, e.y - r * 0.08f), Size(r * 0.24f, r * 0.2f), style = Stroke(w, cap = StrokeCap.Round))
        }
        1 -> for (s in listOf(-1f, 1f)) {
            // squeezed shut, with tears
            val e = Offset(c.x + s * dx, eyeY)
            drawLine(INK, Offset(e.x - s * r * 0.11f, e.y - r * 0.07f), Offset(e.x + s * r * 0.06f, e.y), strokeWidth = w, cap = StrokeCap.Round)
            drawLine(INK, Offset(e.x + s * r * 0.06f, e.y), Offset(e.x - s * r * 0.11f, e.y + r * 0.07f), strokeWidth = w, cap = StrokeCap.Round)
            tear(Offset(e.x + s * r * 0.02f, e.y + r * 0.2f), r * 0.1f)
        }
        else -> for (s in listOf(-1f, 1f)) {
            val e = Offset(c.x + s * dx, eyeY)
            drawOval(INK, Offset(e.x - r * 0.065f, e.y - r * 0.09f), Size(r * 0.13f, r * 0.18f))
            drawCircle(Color.White, r * 0.03f, Offset(e.x - r * 0.02f, e.y - r * 0.04f))
            if (l == 2) {
                // worried brows
                drawLine(INK, Offset(e.x - s * r * 0.12f, e.y - r * 0.15f), Offset(e.x + s * r * 0.06f, e.y - r * 0.22f), strokeWidth = w * 0.7f, cap = StrokeCap.Round)
            }
        }
    }
    val my = c.y + r * 0.26f
    when (l) {
        5 -> {
            // a big open laugh
            val mouth = Path().apply {
                moveTo(c.x - r * 0.22f, my - r * 0.06f)
                lineTo(c.x + r * 0.22f, my - r * 0.06f)
                arcTo(Rect(Offset(c.x - r * 0.22f, my - r * 0.28f), Size(r * 0.44f, r * 0.44f)), 0f, 180f, false)
                close()
            }
            drawPath(mouth, INK)
            drawOval(Color(0xFFF27C8F), Offset(c.x - r * 0.1f, my + r * 0.04f), Size(r * 0.2f, r * 0.1f))
        }
        4 -> drawArc(INK, 20f, 140f, false, Offset(c.x - r * 0.18f, my - r * 0.2f), Size(r * 0.36f, r * 0.26f), style = Stroke(w, cap = StrokeCap.Round))
        3 -> drawLine(INK, Offset(c.x - r * 0.13f, my), Offset(c.x + r * 0.13f, my), strokeWidth = w, cap = StrokeCap.Round)
        2 -> drawArc(INK, 200f, 140f, false, Offset(c.x - r * 0.16f, my - r * 0.02f), Size(r * 0.32f, r * 0.22f), style = Stroke(w, cap = StrokeCap.Round))
        else -> {
            // crying: a wobbly open mouth
            val mouth = Path().apply {
                moveTo(c.x - r * 0.2f, my + r * 0.12f)
                arcTo(Rect(Offset(c.x - r * 0.2f, my - r * 0.1f), Size(r * 0.4f, r * 0.42f)), 180f, 180f, false)
                quadraticTo(c.x + r * 0.1f, my + r * 0.06f, c.x, my + r * 0.12f)
                quadraticTo(c.x - r * 0.1f, my + r * 0.06f, c.x - r * 0.2f, my + r * 0.12f)
                close()
            }
            drawPath(mouth, INK)
        }
    }
}

private fun DrawScope.tear(c: Offset, r: Float) {
    val drop = Path().apply {
        moveTo(c.x, c.y - r * 1.4f)
        quadraticTo(c.x + r, c.y - r * 0.2f, c.x + r * 0.7f, c.y + r * 0.4f)
        arcTo(Rect(c, r * 0.75f), 30f, 120f, false)
        quadraticTo(c.x - r, c.y - r * 0.2f, c.x, c.y - r * 1.4f)
        close()
    }
    drawPath(drop, TEAR)
    drawCircle(Color.White.copy(alpha = 0.7f), r * 0.22f, Offset(c.x - r * 0.25f, c.y))
}

private fun lerp(a: Color, b: Color, t: Float) = Color(
    a.red + (b.red - a.red) * t,
    a.green + (b.green - a.green) * t,
    a.blue + (b.blue - a.blue) * t,
    a.alpha,
)
