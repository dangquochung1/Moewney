package app.meowney.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.meowney.core.sprite.drawSprite
import kotlin.math.cos
import kotlin.math.sin

/** The five places of the bottom bar: four parts of the app round the cat (home) in the middle. */
enum class MainTab(val label: String) {
    Money("Tiền"),
    Habits("Thói quen"),
    Home("Mèo"),
    Calendar("Lịch"),
    Notes("Sổ tay"),
}

/** Height of the white bar above the system navigation: tab pages end at its top edge. */
val BarBody = 64.dp

/** How far the cat button rises above the bar (half the button). */
val BarRaise = 30.dp

/** Room after a tab's last item, so it can scroll out from under the raised cat button. */
val BarClearance = 32.dp

/** The bar's height on the current screen (0 when it is hidden); [PixelScreen] keeps clear of it. */
val LocalBarSpace = compositionLocalOf { 0.dp }

private val CatSize = 60.dp
private val CradleGap = 6.dp

/**
 * The bar at the bottom of home and the four main pages: a white bar with a soft cradle in the
 * middle, where the cat button sits raised above it ([catColor]: the cat Sen picked, null
 * while loading). [badges] put a small red mark ("3", "!") on a tab.
 *
 * Only the white bar and the cat circle take touches: beside the raised circle a tap goes
 * through to the page behind.
 */
@Composable
fun BottomBar(current: MainTab, badges: Map<MainTab, String>, catColor: Int?, onSelect: (MainTab) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .padding(top = BarRaise)
                .fillMaxWidth()
                .drawBehind { drawBar() }
                // taps on the white parts stay on the bar, they never reach the page behind it
                .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(BarBody),
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                for (tab in MainTab.entries) {
                    if (tab == MainTab.Home) {
                        Spacer(Modifier.width(CatSize + CradleGap * 2 + 16.dp))
                    } else {
                        TabItem(tab, tab == current, badges[tab]) { onSelect(tab) }
                    }
                }
            }
        }
        CatButton(catColor, selected = current == MainTab.Home, onClick = { onSelect(MainTab.Home) }, Modifier.align(Alignment.TopCenter))
    }
}

/** The white bar with rounded top corners and a cradle round the cat button, with a soft shadow. */
private fun DrawScope.drawBar() {
    val w = size.width
    val h = size.height
    val corner = 24.dp.toPx()
    val r = (CatSize / 2 + CradleGap).toPx()
    val fillet = 14.dp.toPx()
    val cx = w / 2f
    // where the rounded shoulder of the cradle meets its circle
    val phi = 28f
    val rad = Math.toRadians(phi.toDouble())
    val px = (r * cos(rad)).toFloat()
    val py = (r * sin(rad)).toFloat()
    val path = Path().apply {
        moveTo(0f, h)
        lineTo(0f, corner)
        quadraticTo(0f, 0f, corner, 0f)
        lineTo(cx - r - fillet, 0f)
        quadraticTo(cx - r, 0f, cx - px, py)
        arcTo(Rect(Offset(cx, 0f), r), 180f - phi, -(180f - 2 * phi), false)
        quadraticTo(cx + r, 0f, cx + r + fillet, 0f)
        lineTo(w - corner, 0f)
        quadraticTo(w, 0f, w, corner)
        lineTo(w, h)
        close()
    }
    // the gap between the cradle and the cat circle shows the page colour, not the words of a
    // card scrolled behind it
    clipRect(top = 0f) { drawCircle(Pal.Canvas, r, Offset(cx, 0f)) }
    drawIntoCanvas { canvas ->
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            setShadowLayer(14.dp.toPx(), 0f, -2.dp.toPx(), Pal.Shadow.copy(alpha = 0.16f).toArgb())
        }
        canvas.nativeCanvas.drawPath(path.asAndroidPath(), paint)
    }
}

private fun MainTab.icon(on: Boolean): ImageVector = when (this) {
    MainTab.Money -> if (on) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    MainTab.Habits -> if (on) Icons.Rounded.TaskAlt else Icons.Outlined.TaskAlt
    MainTab.Calendar -> if (on) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    MainTab.Notes -> if (on) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    MainTab.Home -> Icons.Rounded.Pets
}

@Composable
private fun RowScope.TabItem(tab: MainTab, on: Boolean, badge: String?, onClick: () -> Unit) {
    val type = LocalPixelType.current
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(selected = on, interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            Box(
                Modifier
                    .background(if (on) Pal.AccentTint else Color.Transparent, Soft.Pill)
                    .padding(horizontal = 14.dp, vertical = 3.dp),
            ) {
                Icon(tab.icon(on), contentDescription = null, modifier = Modifier.size(24.dp), tint = if (on) Pal.AccentDeep else Pal.InkFaint)
            }
            if (badge != null) NavBadge(badge, Modifier.align(Alignment.TopEnd).offset(x = (-4).dp, y = (-4).dp))
        }
        PixelText(
            tab.label,
            style = if (on) type.caption.copy(fontWeight = FontWeight.ExtraBold) else type.caption,
            color = if (on) Pal.Ink else Pal.InkSoft,
            align = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** The raised circle in the middle: Sen's own pixel cat peeking up, a soft glow in the season's accent. */
@Composable
private fun CatButton(catColor: Int?, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val atlas = LocalSprites.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier
            .size(CatSize)
            .scale(if (pressed) 0.94f else 1f)
            .drawBehind {
                val glow = Pal.Accent
                val r = size.minDimension / 2f * 1.6f
                drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = if (selected) 0.55f else 0.32f), glow.copy(alpha = 0f)), center, r), r, center)
            }
            .clip(CircleShape)
            .clickable(interactionSource = source, indication = null, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = "Mèo" },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(Color.White, r)
            val inner = r - 4.dp.toPx()
            drawCircle(Brush.verticalGradient(listOf(Pal.Accent, Pal.AccentPressed), startY = center.y - inner, endY = center.y + inner), inner)
            drawCircle(Color.White.copy(alpha = 0.28f), inner * 0.45f, Offset(center.x - inner * 0.38f, center.y - inner * 0.42f))
            val sprite = catColor?.let { atlas.getOrNull("cat/$it/sit") } ?: return@Canvas
            // the cat peeks up from the bottom of the circle, drawn sharp at a whole scale
            val k = ((inner * 2f * 0.9f) / sprite.height).toInt().coerceAtLeast(1)
            clipPath(Path().apply { addOval(Rect(center, inner)) }) {
                drawSprite(sprite, 0, center.x, center.y + inner + sprite.height * k * 0.2f, scale = k)
            }
        }
    }
}

/** A small red mark on an icon: a number or "!", or a plain dot when [text] is null. */
@Composable
fun NavBadge(text: String?, modifier: Modifier = Modifier) {
    val type = LocalPixelType.current
    if (text == null) {
        Box(modifier.size(10.dp).background(Pal.Red, CircleShape).border(1.5.dp, Pal.Card, CircleShape))
        return
    }
    Box(
        modifier.size(17.dp).background(Pal.Red, CircleShape).border(1.5.dp, Pal.Card, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        PixelText(text, style = type.caption.copy(fontSize = 10.sp, lineHeight = 10.sp), color = Pal.Card, align = TextAlign.Center, maxLines = 1)
    }
}
