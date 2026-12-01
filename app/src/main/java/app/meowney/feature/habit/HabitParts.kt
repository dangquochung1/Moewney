package app.meowney.feature.habit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.meowney.core.habit.HabitType
import app.meowney.core.habit.Phase
import app.meowney.core.notify.PomodoroTimer
import app.meowney.core.ui.AppIcon
import app.meowney.core.ui.AppIconBadge
import app.meowney.core.ui.AppIcons
import app.meowney.core.ui.ButtonLook
import app.meowney.core.ui.LocalPixelType
import app.meowney.core.ui.Pal
import app.meowney.core.ui.PixelPanel
import app.meowney.core.ui.PixelText
import app.meowney.core.ui.PixelTextButton
import app.meowney.core.ui.Soft
import app.meowney.feature.room.Cat
import app.meowney.feature.room.PlanetStage
import kotlinx.coroutines.delay

// ------------------------------------------------------------------ Pomodoro on top of the list

/**
 * The Pomodoro that heads the Habits tab: the cat on its little planet (asleep while Sen
 * focuses, playing in the breaks), the clock and one button. Tapping the card opens the full
 * Pomodoro (habit to count minutes for, lengths).
 */
@Composable
fun PomodoroCard(vm: PomodoroViewModel, onOpen: () -> Unit) {
    val s by vm.state.collectAsState()
    val type = LocalPixelType.current
    val cat = remember(s.catColor) { Cat(s.catColor) }
    val paused = s.state?.pausedAt != null
    LaunchedEffect(s.phase, paused) {
        cat.forceSleep = s.phase == Phase.FOCUS && !paused
        if (s.phase == Phase.SHORT_BREAK || s.phase == Phase.LONG_BREAK) {
            while (true) {
                cat.play()
                delay(7_000)
            }
        }
    }
    PixelPanel(Modifier.fillMaxWidth().clickable(onClick = onOpen), extraPadding = 1) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            PlanetStage(cat, Modifier.size(120.dp).clip(RoundedCornerShape(18.dp)), onCatTap = { cat.poke() })
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                PixelText("POMODORO", style = type.caption, color = Pal.AccentDeep)
                PixelText(PomodoroTimer.phaseLabel(s.phase) + if (paused) " · tạm dừng" else "", style = type.bodyBold, color = Pal.Ink, maxLines = 1)
                val left = (s.remainingMs + 999) / 1000
                PixelText("%02d:%02d".format(left / 60, left % 60), style = type.display.copy(fontSize = 34.sp, lineHeight = 40.sp), color = Pal.Ink)
                s.habit?.let { PixelText("Tính phút: ${it.name}", style = type.caption, color = Pal.InkSoft, maxLines = 1) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    when {
                        !s.running -> PixelTextButton(if (s.state == null) "Bắt đầu" else "Phiên tiếp", onClick = vm::start)
                        paused -> PixelTextButton("Tiếp tục", onClick = vm::resume)
                        s.phase == Phase.FOCUS -> PixelTextButton("Tạm dừng", onClick = vm::pause, look = ButtonLook.Plain)
                        else -> PixelTextButton("Bỏ qua nghỉ", onClick = vm::skipBreak, look = ButtonLook.Plain)
                    }
                    Box(Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Mở Pomodoro", tint = Pal.InkFaint)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ starting from nothing

/** A ready-made habit a new Sen can start with one tap (it opens the form filled in). */
data class HabitPreset(val key: String, val name: String, val icon: AppIcon, val kind: HabitType, val target: Int, val unit: String = "") {
    val hint
        get() = when (kind) {
            HabitType.COUNT -> "$target $unit mỗi ngày"
            HabitType.TIMER -> "$target phút mỗi ngày"
            else -> kind.label
        }
}

val HABIT_PRESETS = listOf(
    HabitPreset("water", "Uống nước", AppIcons.Water, HabitType.COUNT, 8, "cốc"),
    HabitPreset("read", "Đọc sách", AppIcons.Read, HabitType.TIMER, 20),
    HabitPreset("walk", "Đi bộ", AppIcons.Walk, HabitType.CHECK, 1),
    HabitPreset("sleep", "Ngủ trước 23h", AppIcons.Sleep, HabitType.CHECK, 1),
)

@Composable
fun EmptyHabits(onPick: (String) -> Unit) {
    val type = LocalPixelType.current
    PixelPanel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PixelText("Chưa có thói quen nào", style = type.title, color = Pal.Ink)
            PixelText("Chọn một gợi ý để bắt đầu, hoặc bấm + để tự tạo. Xong mỗi cái là trẫm được vờn len!", style = type.body, color = Pal.InkSoft)
            for (p in HABIT_PRESETS) {
                Row(
                    Modifier.fillMaxWidth().clip(Soft.Small).background(Pal.Well).clickable { onPick(p.key) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppIconBadge(p.icon.id, size = 40.dp)
                    Column(Modifier.weight(1f)) {
                        PixelText(p.name, style = type.bodyBold, color = Pal.Ink)
                        PixelText(p.hint, style = type.caption, color = Pal.InkSoft)
                    }
                    Icon(Icons.Rounded.Add, contentDescription = "Tạo", tint = Pal.AccentDeep)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ form pieces

/** One block of the habit form: a white card with a plain title. */
@Composable
fun FormCard(title: String?, content: @Composable ColumnScope.() -> Unit) {
    val type = LocalPixelType.current
    PixelPanel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (title != null) PixelText(title, style = type.title.copy(fontSize = 16.sp), color = Pal.Ink)
            content()
        }
    }
}

/** A big single-line text field with room for the thumb. */
@Composable
fun BigField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val type = LocalPixelType.current
    Box(modifier.height(52.dp).background(Pal.Well, Soft.Field).padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) PixelText(placeholder, style = type.body.copy(fontSize = 16.sp), color = Pal.InkFaint, maxLines = 1)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = type.bodyBold.copy(fontSize = 17.sp, color = Pal.Ink),
            cursorBrush = SolidColor(Pal.Ink),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** A choice drawn as a soft tile: icon, title, one line of explanation. */
@Composable
fun ChoiceTile(selected: Boolean, icon: ImageVector?, title: String, subtitle: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val type = LocalPixelType.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .clip(shape)
            .background(if (selected) Pal.AccentTint else Pal.Well)
            .then(if (selected) Modifier.border(1.5.dp, Pal.Accent, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = if (selected) Pal.AccentDeep else Pal.InkSoft)
        PixelText(title, style = type.bodyBold, color = Pal.Ink, maxLines = 1)
        if (subtitle != null) PixelText(subtitle, style = type.caption, color = Pal.InkSoft, maxLines = 2)
    }
}

/** The four kinds of habit as 2 x 2 tiles. */
@Composable
fun KindPicker(kind: HabitType, onPick: (HabitType) -> Unit) {
    val info = mapOf(
        HabitType.CHECK to (Icons.Rounded.CheckCircle to "Xong hay chưa"),
        HabitType.COUNT to (Icons.Rounded.Numbers to "Ly nước, trang sách…"),
        HabitType.TIMER to (Icons.Rounded.Timer to "Tính phút, có Pomodoro"),
        HabitType.QUIT to (Icons.Rounded.Block to "Giữ không làm"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (pair in HabitType.entries.chunked(2)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (k in pair) {
                    val (icon, sub) = info.getValue(k)
                    ChoiceTile(kind == k, icon, k.label, sub, Modifier.weight(1f)) { onPick(k) }
                }
            }
        }
    }
}

/** "Label   (−)  value  (+)" with round 44 dp buttons. */
@Composable
fun RoundStepper(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    val type = LocalPixelType.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PixelText(label, style = type.body, color = Pal.Ink, modifier = Modifier.weight(1f))
        RoundGlyph(Icons.Rounded.Remove, "Bớt", onMinus)
        PixelText(value, style = type.title, color = Pal.Ink, align = TextAlign.Center, modifier = Modifier.width(76.dp))
        RoundGlyph(Icons.Rounded.Add, "Thêm", onPlus)
    }
}

@Composable
private fun RoundGlyph(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(Pal.Well).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = Pal.Ink)
    }
}

/** Seven round day buttons, Monday first; [mask] bit i = weekday i. */
@Composable
fun WeekdayCircles(mask: Int, onToggle: (Int) -> Unit) {
    val type = LocalPixelType.current
    val names = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        names.forEachIndexed { i, n ->
            val on = mask and (1 shl i) != 0
            Box(
                Modifier.weight(1f).aspectRatio(1f).clip(CircleShape)
                    .background(if (on) Pal.Accent else Pal.Well)
                    .clickable { onToggle(i) },
                contentAlignment = Alignment.Center,
            ) {
                PixelText(n, style = type.bodyBold, color = if (on) Pal.OnPrimary else Pal.InkSoft)
            }
        }
    }
}

/** A soft on/off switch in the season's accent. */
@Composable
fun SoftToggle(on: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        Modifier.width(52.dp).height(30.dp).clip(Soft.Pill)
            .background(if (on) Pal.Accent else Pal.Line)
            .clickable { onChange(!on) }
            .padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(24.dp).background(Color.White, CircleShape))
    }
}
