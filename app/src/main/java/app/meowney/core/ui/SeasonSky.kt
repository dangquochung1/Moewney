package app.meowney.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/** The clock value for still pictures (widgets, quiet pages): particles already spread out. */
const val STILL_SKY = 8_000L

/**
 * A soft painted sky for [season] behind a page: gradient, sun glow (or moon and stars at
 * [night]), drifting clouds and, when [animate] or [ground], the season's petals, seeds,
 * leaves or snow. [ground] adds the season's landscape along the bottom (the notebook).
 * [walked] slides the clouds as the cat walks, like the old pixel parallax.
 */
@Composable
fun SeasonBackdrop(
    modifier: Modifier = Modifier,
    season: ThemeSeason = SeasonLook.season,
    night: Boolean = false,
    animate: Boolean = false,
    ground: Boolean = false,
    walked: () -> Float = { 0f },
) {
    val clock = remember { mutableLongStateOf(STILL_SKY) }
    if (animate) {
        LaunchedEffect(Unit) {
            val start = withFrameMillis { it } - STILL_SKY
            while (true) {
                withFrameMillis { clock.longValue = it - start }
                // soft things drift slowly: ~30 fps is plenty
                delay(33)
            }
        }
    }
    Canvas(modifier.fillMaxSize()) {
        val t = clock.longValue
        drawSeasonSky(season, night, t, walked(), particles = animate || ground)
        if (ground) drawSeasonGround(season, night)
    }
}

/** A repeatable random number in [0, 1) for item [i], channel [k]: the same sky every time. */
private fun rnd(i: Int, k: Int): Float {
    var x = (i + 1) * 73856093 xor (k + 7) * 19349663
    x = x xor (x ushr 13)
    x *= 0x5bd1e995
    x = x xor (x ushr 15)
    return (x ushr 8 and 0xFFFF) / 65536f
}

private fun wrap(v: Float, m: Float): Float = ((v % m) + m) % m

/**
 * The sky itself, for Compose and for the widget bitmaps alike. [t] is a clock in ms (still
 * art passes [STILL_SKY]); [walked] is how far the cat walked, in its scene pixels.
 */
fun DrawScope.drawSeasonSky(season: ThemeSeason, night: Boolean, t: Long, walked: Float = 0f, particles: Boolean = true) {
    val p = SeasonPalette.of(season)
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return
    val u = minOf(w, h) / 100f
    drawRect(Brush.verticalGradient(if (night) listOf(p.nightTop, p.nightBottom) else listOf(p.skyTop, p.skyBottom)))
    val glow = Offset(w * 0.80f, minOf(h * 0.16f, u * 24f))
    if (night) {
        stars(w, h, u, t)
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent), glow, u * 24f), u * 24f, glow)
        moon(glow, u * 6.5f)
    } else {
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0f)), glow, u * 32f), u * 32f, glow)
        drawCircle(Color(0xFFFFFDF2), u * 6f, glow)
    }
    clouds(p, night, w, h, u, t, walked)
    if (particles) particles(season, p, night, w, h, u, t)
}

private fun DrawScope.stars(w: Float, h: Float, u: Float, t: Long) {
    for (i in 0 until 36) {
        val c = Offset(rnd(i, 1) * w, rnd(i, 2) * h * 0.65f)
        val twinkle = 0.5f + 0.5f * sin(t / 900f + i * 1.7f)
        val r = u * (0.25f + 0.4f * rnd(i, 3))
        drawCircle(Color.White.copy(alpha = (0.35f + 0.55f * twinkle).coerceIn(0f, 1f)), r, c)
        if (rnd(i, 4) > 0.82f) {
            val s = r * 3.2f
            val a = Color.White.copy(alpha = 0.55f * twinkle)
            drawLine(a, Offset(c.x - s, c.y), Offset(c.x + s, c.y), strokeWidth = r * 0.45f, cap = StrokeCap.Round)
            drawLine(a, Offset(c.x, c.y - s), Offset(c.x, c.y + s), strokeWidth = r * 0.45f, cap = StrokeCap.Round)
        }
    }
}

/** A crescent moon of radius [r]. */
private fun DrawScope.moon(c: Offset, r: Float) {
    val disc = Path().apply { addOval(Rect(c, r)) }
    val bite = Path().apply { addOval(Rect(Offset(c.x + r * 0.55f, c.y - r * 0.35f), r * 0.92f)) }
    drawPath(Path.combine(PathOperation.Difference, disc, bite), Color(0xFFFFF3C4))
}

/** Puffs of a cloud as (dx, dy, radius), in cloud widths from its centre. */
private val PUFFS = floatArrayOf(
    -0.30f, 0.02f, 0.19f,
    -0.10f, -0.10f, 0.26f,
    0.14f, -0.06f, 0.23f,
    0.32f, 0.04f, 0.16f,
)

private fun DrawScope.cloudShape(cx: Float, cy: Float, cw: Float, color: Color) {
    var k = 0
    while (k < PUFFS.size) {
        drawCircle(color, PUFFS[k + 2] * cw, Offset(cx + PUFFS[k] * cw, cy + PUFFS[k + 1] * cw))
        k += 3
    }
    drawRoundRect(color, Offset(cx - cw * 0.46f, cy - cw * 0.04f), Size(cw * 0.92f, cw * 0.2f), CornerRadius(cw * 0.1f))
}

private fun DrawScope.clouds(p: SeasonPalette, night: Boolean, w: Float, h: Float, u: Float, t: Long, walked: Float) {
    val fill = if (night) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.96f)
    val shade = if (night) Color.White.copy(alpha = 0.05f) else p.cloudShade
    val s = t / 1000f
    for (i in 0 until 4) {
        val cw = u * (30f + 18f * rnd(i, 5))
        val span = w + cw * 2
        val speed = u * (0.5f + 0.7f * rnd(i, 7))
        val x = wrap(rnd(i, 8) * span + s * speed - walked * u * (0.5f + 0.5f * rnd(i, 9)), span) - cw
        val y = minOf(h * (0.10f + 0.32f * rnd(i, 6)), u * (14f + 50f * rnd(i, 6)))
        cloudShape(x, y + cw * 0.06f, cw, shade)
        cloudShape(x, y, cw, fill)
    }
}

private fun DrawScope.particles(season: ThemeSeason, p: SeasonPalette, night: Boolean, w: Float, h: Float, u: Float, t: Long) {
    val s = t / 1000f
    val fade = if (night) 0.6f else 1f
    for (i in 0 until 14) {
        val color = p.particles[i % p.particles.size].copy(alpha = fade)
        val speed = u * (3f + 4f * rnd(i, 11))
        val sway = u * (2f + 3f * rnd(i, 12))
        val phase = rnd(i, 13) * 6.28f
        val baseX = rnd(i, 14) * w
        val grain = rnd(i, 16)
        if (season == ThemeSeason.SUMMER) {
            // dandelion seeds float up and to the right
            val y = wrap(rnd(i, 15) * h - s * speed * 0.6f, h + u * 12) - u * 6
            val x = wrap(baseX + s * u * 2f + sin(s * 0.8f + phase) * sway, w)
            seed(Offset(x, y), u * (1.3f + 0.8f * grain), color)
        } else {
            val y = wrap(rnd(i, 15) * h + s * speed, h + u * 12) - u * 6
            val drift = if (season == ThemeSeason.WINTER) 0.5f else 2f
            val x = wrap(baseX - s * u * drift + sin(s * 0.9f + phase) * sway, w)
            val angle = (s * 60f * (0.5f + rnd(i, 17)) + phase * 57f) % 360f
            when (season) {
                ThemeSeason.SPRING -> petal(Offset(x, y), u * (1.3f + 0.7f * grain), angle, color)
                ThemeSeason.AUTUMN -> leaf(Offset(x, y), u * (1.7f + 0.8f * grain), angle, color)
                else -> if (i % 4 == 0) bubble(Offset(x, y), u * (1.6f + 1.2f * grain), fade) else snow(Offset(x, y), u * (0.5f + 0.6f * grain), fade)
            }
        }
    }
}

/** A sakura petal: an oval with a lighter heart. */
private fun DrawScope.petal(c: Offset, r: Float, angle: Float, color: Color) = rotate(angle, c) {
    drawOval(color, Offset(c.x - r, c.y - r * 0.6f), Size(r * 2f, r * 1.2f))
    drawOval(Color.White.copy(alpha = 0.45f * color.alpha), Offset(c.x - r * 0.5f, c.y - r * 0.25f), Size(r, r * 0.5f))
}

/** A dandelion seed: a tuft of fine hairs on a stalk. */
private fun DrawScope.seed(c: Offset, r: Float, color: Color) {
    val stalk = Offset(c.x, c.y + r * 1.7f)
    drawLine(color.copy(alpha = 0.8f * color.alpha), c, stalk, strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    for (k in 0 until 7) {
        val a = Math.toRadians((-160.0 + k * 23.0)).toFloat()
        drawLine(color, c, Offset(c.x + cos(a) * r * 1.3f, c.y + sin(a) * r * 1.3f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    }
    drawCircle(Color(0xFFD9CFAE).copy(alpha = color.alpha), r * 0.3f, stalk)
}

/** A small maple leaf: five points round a centre, with a stem. */
private fun DrawScope.leaf(c: Offset, r: Float, angle: Float, color: Color) = rotate(angle, c) {
    val path = Path()
    for (k in 0 until 10) {
        val a = Math.toRadians(-90.0 + k * 36.0).toFloat()
        val rr = if (k % 2 == 0) r else r * 0.48f
        val pt = Offset(c.x + cos(a) * rr, c.y + sin(a) * rr)
        if (k == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    path.close()
    drawPath(path, color)
    drawLine(color, c, Offset(c.x, c.y + r * 1.1f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
}

private fun DrawScope.snow(c: Offset, r: Float, alpha: Float) {
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f * alpha), Color.Transparent), c, r * 2.4f), r * 2.4f, c)
    drawCircle(Color.White.copy(alpha = 0.95f * alpha), r, c)
}

/** A soap bubble: a clear ring with a shine. */
private fun DrawScope.bubble(c: Offset, r: Float, alpha: Float) {
    drawCircle(Color.White.copy(alpha = 0.18f * alpha), r, c)
    drawCircle(Color.White.copy(alpha = 0.75f * alpha), r, c, style = Stroke(r * 0.12f))
    drawCircle(Color.White.copy(alpha = 0.9f * alpha), r * 0.22f, Offset(c.x - r * 0.42f, c.y - r * 0.42f))
}

// ------------------------------------------------------------------ ground

/** The season's landscape along the bottom of a page (about a quarter of its height). */
fun DrawScope.drawSeasonGround(season: ThemeSeason, night: Boolean = false) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return
    val u = minOf(w, h) / 100f
    val top = h - minOf(h * 0.26f, u * 62f)
    val dim = if (night) 0.82f else 1f
    fun c(argb: Long) = Color(argb).let { if (night) Color(it.red * dim, it.green * dim, it.blue * dim, it.alpha) else it }
    when (season) {
        ThemeSeason.SPRING -> {
            hills(top, c(0xFFE2F1D8), c(0xFFCBE7BC))
            blossomTree(w * 0.05f, top + (h - top) * 0.55f, u * 46f, c(0xFF9C6B5A), listOf(c(0xFFF9C9D8), c(0xFFF4A9C2), c(0xFFFBE1EA), c(0xFFF7BCCF)), 3)
            blossomTree(w * 0.95f, top + (h - top) * 0.5f, u * 50f, c(0xFF9C6B5A), listOf(c(0xFFF4A9C2), c(0xFFF9C9D8), c(0xFFFBE1EA), c(0xFFF7BCCF)), 17)
            scatter(top, u, listOf(c(0xFFF7B3C9), c(0xFFFFFFFF)), 40, 0.5f)
        }
        ThemeSeason.SUMMER -> {
            hills(top, c(0xFFBDE29A), c(0xFF93CD66))
            scatter(top, u, listOf(c(0xFFFFD54A), c(0xFFFFE680), c(0xFFFFFFFF)), 70, 0.7f)
            for (k in 0 until 5) {
                val x = w * (0.08f + 0.21f * k + 0.04f * rnd(k, 34))
                sunflower(Offset(x, h - u * (5f + 4f * rnd(k, 35))), u * (3.4f + 1.4f * rnd(k, 36)), c(0xFFFFC928), c(0xFF9C6B30))
            }
        }
        ThemeSeason.AUTUMN -> {
            hills(top, c(0xFFF3DCAA), c(0xFFE6BE7A))
            blossomTree(w * 0.05f, top + (h - top) * 0.55f, u * 46f, c(0xFF8A5A44), listOf(c(0xFFF08A3C), c(0xFFE2553A), c(0xFFF6B04B), c(0xFFF39C4A)), 5, fruit = c(0xFFF26B1F))
            blossomTree(w * 0.95f, top + (h - top) * 0.5f, u * 50f, c(0xFF8A5A44), listOf(c(0xFFE2553A), c(0xFFF6B04B), c(0xFFF08A3C), c(0xFFF39C4A)), 23, fruit = c(0xFFF26B1F))
            scatter(top, u, listOf(c(0xFFE8743B), c(0xFFF2A541), c(0xFFC94F3D)), 36, 0.6f)
        }
        ThemeSeason.WINTER -> {
            hills(top, c(0xFFFFFFFF), c(0xFFE6F0F9))
            pine(w * 0.07f, top + (h - top) * 0.6f, u * 36f, c(0xFF6E9E9A))
            pine(w * 0.17f, top + (h - top) * 0.72f, u * 24f, c(0xFF7FAEA9))
            pine(w * 0.92f, top + (h - top) * 0.55f, u * 40f, c(0xFF6E9E9A))
            scatter(top, u, listOf(c(0xFFFFFFFF), c(0xFFDCEAF6)), 30, 0.5f)
        }
    }
}

private fun DrawScope.hills(top: Float, back: Color, front: Color) {
    val w = size.width
    val h = size.height
    val g = h - top
    drawPath(
        Path().apply {
            moveTo(0f, top + g * 0.28f)
            cubicTo(w * 0.25f, top - g * 0.12f, w * 0.55f, top + g * 0.38f, w, top + g * 0.02f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        back,
    )
    drawPath(
        Path().apply {
            moveTo(0f, top + g * 0.58f)
            cubicTo(w * 0.35f, top + g * 0.26f, w * 0.7f, top + g * 0.78f, w, top + g * 0.46f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        front,
    )
}

/** Little dots of colour over the front hill: flowers, fallen petals or leaves, snow lumps. */
private fun DrawScope.scatter(top: Float, u: Float, colors: List<Color>, count: Int, sizeU: Float) {
    val w = size.width
    val h = size.height
    for (k in 0 until count) {
        val x = rnd(k, 31) * w
        val y = top + (h - top) * (0.5f + 0.5f * rnd(k, 32))
        drawCircle(colors[k % colors.size], u * sizeU * (0.7f + 0.6f * rnd(k, 33)), Offset(x, y))
    }
}

/** A round-crowned tree (sakura in spring, maple with persimmons in autumn) standing at ([x], [base]). */
private fun DrawScope.blossomTree(x: Float, base: Float, s: Float, trunk: Color, crown: List<Color>, seed: Int, fruit: Color? = null) {
    val lean = if (x < size.width / 2) 1f else -1f
    drawRoundRect(trunk, Offset(x - s * 0.06f, base - s * 0.6f), Size(s * 0.12f, s * 0.6f), CornerRadius(s * 0.05f))
    drawLine(trunk, Offset(x, base - s * 0.38f), Offset(x + lean * s * 0.22f, base - s * 0.62f), strokeWidth = s * 0.06f, cap = StrokeCap.Round)
    for (k in 0 until 12) {
        val a = rnd(seed + k, 21) * 6.28f
        val d = s * 0.3f * rnd(seed + k, 22)
        val c = Offset(x + lean * s * 0.08f + cos(a) * d * 1.3f, base - s * 0.78f + sin(a) * d * 0.8f)
        drawCircle(crown[k % crown.size], s * (0.15f + 0.08f * rnd(seed + k, 23)), c)
    }
    if (fruit != null) {
        for (k in 0 until 6) {
            val a = rnd(seed + k, 24) * 6.28f
            val d = s * 0.34f * rnd(seed + k, 25)
            val c = Offset(x + lean * s * 0.08f + cos(a) * d * 1.2f, base - s * 0.74f + sin(a) * d * 0.7f)
            drawCircle(fruit, s * 0.045f, c)
            drawCircle(Color.White.copy(alpha = 0.5f), s * 0.014f, Offset(c.x - s * 0.015f, c.y - s * 0.015f))
        }
    }
}

/** A snowy pine: three tiers with white caps. */
private fun DrawScope.pine(x: Float, base: Float, s: Float, green: Color) {
    drawRect(Color(0xFF8A6A55), Offset(x - s * 0.05f, base - s * 0.22f), Size(s * 0.1f, s * 0.22f))
    for (k in 0 until 3) {
        val ty = base - s * (0.18f + k * 0.24f)
        val half = s * (0.34f - k * 0.08f)
        drawPath(Path().apply { moveTo(x, ty - s * 0.32f); lineTo(x + half, ty); lineTo(x - half, ty); close() }, green)
        drawPath(Path().apply { moveTo(x, ty - s * 0.32f); lineTo(x + half * 0.42f, ty - s * 0.19f); lineTo(x - half * 0.42f, ty - s * 0.19f); close() }, Color.White)
    }
}

private fun DrawScope.sunflower(c: Offset, r: Float, petals: Color, heart: Color) {
    for (k in 0 until 10) {
        rotate(k * 36f, c) { drawOval(petals, Offset(c.x - r * 0.26f, c.y - r), Size(r * 0.52f, r * 0.9f)) }
    }
    drawCircle(heart, r * 0.38f, c)
    drawCircle(Color.White.copy(alpha = 0.25f), r * 0.12f, Offset(c.x - r * 0.12f, c.y - r * 0.12f))
}
