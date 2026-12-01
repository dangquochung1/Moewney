package app.meowney.feature.habit

import app.meowney.core.ui.Soft
import app.meowney.core.ui.PixelTimePicker
import app.meowney.core.ui.PixelTabs
import app.meowney.core.ui.PixelButton
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.meowney.core.ui.BarClearance
import app.meowney.AppContainer
import app.meowney.core.data.HabitToday
import app.meowney.core.data.JarState
import app.meowney.core.data.hasMoney
import app.meowney.core.data.kind
import app.meowney.core.data.part
import app.meowney.core.data.rule
import app.meowney.core.db.GoalRow
import app.meowney.core.db.HabitEntity
import app.meowney.core.db.HabitLogEntity
import app.meowney.core.format.formatVnd
import app.meowney.core.format.formatVndShort
import app.meowney.core.habit.HabitEngine
import app.meowney.core.habit.HabitType
import app.meowney.core.habit.PartOfDay
import app.meowney.core.habit.Schedule
import app.meowney.core.money.AmountInput
import app.meowney.core.money.JarCode
import app.meowney.core.notify.HabitReminder
import app.meowney.core.ui.ButtonLook
import app.meowney.core.ui.LocalPixelMetrics
import app.meowney.core.ui.LocalPixelType
import app.meowney.core.ui.Pal
import app.meowney.core.ui.PixelChip
import app.meowney.core.ui.PixelDialog
import app.meowney.core.ui.PixelKeypad
import app.meowney.core.ui.PixelPanel
import app.meowney.core.ui.PixelProgress
import app.meowney.core.ui.PixelScreen
import app.meowney.core.ui.PixelText
import app.meowney.core.ui.PixelTextButton
import app.meowney.core.ui.PixelTextField
import app.meowney.core.ui.AppIconBadge
import app.meowney.core.ui.AppIcons
import app.meowney.core.ui.RoundIconButton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

private val WEEKDAY_SHORT = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

fun scheduleLabel(h: HabitEntity): String = when (Schedule.valueOf(h.schedule)) {
    Schedule.DAILY -> "Hằng ngày"
    Schedule.WEEKLY -> "${h.timesPerWeek} lần/tuần"
    Schedule.WEEKDAYS -> WEEKDAY_SHORT.filterIndexed { i, _ -> h.weekdays and (1 shl i) != 0 }.joinToString(" ")
}

fun targetLabel(h: HabitEntity): String = when (h.kind) {
    HabitType.COUNT -> "${h.target} ${h.unit}".trim()
    HabitType.TIMER -> "${h.target} phút"
    HabitType.QUIT -> ""
    HabitType.CHECK -> ""
}

fun timeLabel(minute: Int) = "%02d:%02d".format(minute / 60, minute % 60)

// ------------------------------------------------------------------ list

/** [habits] is null while loading, so the empty card does not flash up first. */
data class HabitsUi(val habits: List<HabitEntity>? = null, val today: Map<Long, HabitToday> = emptyMap())

class HabitsViewModel(private val c: AppContainer) : ViewModel() {
    val state: StateFlow<HabitsUi> = combine(c.habits.habits, c.habits.today(LocalDate.now())) { all, today ->
        HabitsUi(all, today.associateBy { it.habit.id })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitsUi())

    val asking = MutableStateFlow<DeleteAsk?>(null)

    fun askDelete(h: HabitEntity) = viewModelScope.launch { asking.value = askDelete(c, h) }

    fun delete() = viewModelScope.launch {
        val a = asking.value ?: return@launch
        asking.value = null
        deleteHabit(c, a.id)
    }
}

/**
 * The Habits tab: the Pomodoro first (always there), then today's habits; with none yet, a
 * card of ready-made habits to start from. Long-press a habit to edit or delete it.
 */
@Composable
fun HabitsScreen(
    vm: HabitsViewModel,
    pomodoro: PomodoroViewModel,
    onNew: (preset: String?) -> Unit,
    onOpen: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onPomodoro: () -> Unit,
) {
    val s by vm.state.collectAsState()
    val asking by vm.asking.collectAsState()
    val type = LocalPixelType.current
    var menu by remember { mutableStateOf<HabitEntity?>(null) }
    PixelScreen("Thói quen", onBack = null, actions = {
        RoundIconButton(Icons.Rounded.Add, "Thói quen mới", onClick = { onNew(null) }, primary = true)
    }) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = BarClearance)) {
            item(key = "pomodoro") { PomodoroCard(pomodoro, onOpen = onPomodoro) }
            val habits = s.habits
            when {
                habits == null -> Unit
                habits.isEmpty() -> item(key = "empty") { EmptyHabits(onPick = { onNew(it) }) }
                else -> {
                    item(key = "header") {
                        val due = s.today.values
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            PixelText("Thói quen", style = type.title, color = Pal.Ink, modifier = Modifier.weight(1f))
                            if (due.isNotEmpty()) PixelText("Hôm nay ${due.count { it.done }}/${due.size} xong", style = type.caption, color = Pal.InkSoft)
                        }
                    }
                    items(habits, key = { it.id }) { h -> HabitCard(h, s.today[h.id], onClick = { onOpen(h.id) }, onLongClick = { menu = h }) }
                }
            }
        }
    }
    menu?.let { h -> HabitMenu(h, onDismiss = { menu = null }, onEdit = { menu = null; onEdit(h.id) }, onDelete = { menu = null; vm.askDelete(h) }) }
    asking?.let { a -> DeleteHabitDialog(a, onDismiss = { vm.asking.value = null }, onDelete = { vm.delete() }) }
}

/** Long-press on a habit: edit or delete it without opening it. */
@Composable
private fun HabitMenu(h: HabitEntity, onDismiss: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    PixelDialog(onDismiss = onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppIconBadge(h.icon, size = 40.dp)
            PixelText(h.name, style = LocalPixelType.current.title, color = Pal.Ink, maxLines = 1)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PixelTextButton("Sửa", onClick = onEdit, look = ButtonLook.Plain, modifier = Modifier.weight(1f))
            PixelTextButton("Xoá", onClick = onDelete, look = ButtonLook.Danger, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitCard(h: HabitEntity, today: HabitToday?, onClick: () -> Unit, onLongClick: () -> Unit) {
    val type = LocalPixelType.current
    PixelPanel(Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick), extraPadding = 1) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppIconBadge(h.icon, size = 46.dp)
                Column(Modifier.weight(1f)) {
                    PixelText(h.name, style = type.bodyBold.copy(fontSize = 16.sp), maxLines = 1)
                    val bits = listOfNotNull(
                        scheduleLabel(h), targetLabel(h).ifEmpty { null }, h.part.label,
                        h.reminderMinute?.let { "nhắc ${timeLabel(it)}" },
                    )
                    PixelText(bits.joinToString(" · "), style = type.caption, color = Pal.InkSoft, maxLines = 1)
                }
                val status = when {
                    today == null -> ""
                    today.done && h.kind == HabitType.QUIT -> "đang giữ"
                    today.done -> "xong"
                    h.kind == HabitType.COUNT || h.kind == HabitType.TIMER -> "${today.value}/${h.target}"
                    else -> "chưa"
                }
                if (status.isNotEmpty()) {
                    val done = today?.done == true
                    PixelText(
                        status, style = type.caption, color = if (done) Pal.GreenDeep else Pal.InkSoft,
                        modifier = Modifier.background(if (done) Pal.GreenTint else Pal.Well, Soft.Pill).padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            PixelProgress(h.strength / 100f, color = Pal.Green, heightPx = 4)
            PixelText(
                "Sức mạnh ${h.strength.toInt()}% · chuỗi ${h.streak} · vé nghỉ ${h.tickets}" + if (h.hasMoney) " · nối ${formatVndShort(h.moneyAmount)}" else "",
                style = type.caption, color = Pal.InkSoft,
            )
        }
    }
}

// ------------------------------------------------------------------ create / edit

data class HabitEditUi(
    val habit: HabitEntity? = null,
    val loaded: Boolean = false,
    val jars: List<JarState> = emptyList(),
    val goals: List<GoalRow> = emptyList(),
)

/** [preset]: a key of [HABIT_PRESETS] to start a new habit from. */
class HabitEditViewModel(private val c: AppContainer, private val id: Long, val preset: String? = null) : ViewModel() {
    private val loadedHabit = MutableStateFlow<HabitEntity?>(null)
    private val loaded = MutableStateFlow(id <= 0)
    val closed = MutableStateFlow(false)
    val asking = MutableStateFlow<DeleteAsk?>(null)

    /** Set once the delete has finished, so leaving the screen cannot cancel it halfway. */
    val deleted = MutableStateFlow(false)

    init {
        if (id > 0) viewModelScope.launch {
            loadedHabit.value = c.habits.habitNow(id)
            loaded.value = true
        }
    }

    val state: StateFlow<HabitEditUi> = combine(loadedHabit, loaded, c.money.jarStates, c.money.goals) { h, l, jars, goals ->
        HabitEditUi(h, l, jars, goals.filter { it.achievedDay == null && !it.archived })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitEditUi())

    fun save(h: HabitEntity) = viewModelScope.launch {
        c.habits.save(h)
        HabitReminder.schedule(c.context)
        closed.value = true
    }

    fun askDelete() = viewModelScope.launch { loadedHabit.value?.let { asking.value = askDelete(c, it) } }

    fun delete() = viewModelScope.launch {
        if (asking.value == null) return@launch
        asking.value = null
        deleteHabit(c, id)
        deleted.value = true
    }
}

/**
 * Creating or editing a habit: full-width cards with big touch targets (name and icon, kind,
 * repeat, time of day and reminder, difficulty, money link) and a save button that stays at
 * the bottom.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditScreen(vm: HabitEditViewModel, onBack: () -> Unit, onDone: () -> Unit, onDeleted: () -> Unit) {
    val s by vm.state.collectAsState()
    val closed by vm.closed.collectAsState()
    val deleted by vm.deleted.collectAsState()
    val asking by vm.asking.collectAsState()
    LaunchedEffect(closed) { if (closed) onDone() }
    LaunchedEffect(deleted) { if (deleted) onDeleted() }
    if (!s.loaded) return
    val init = s.habit
    val preset = HABIT_PRESETS.firstOrNull { it.key == vm.preset }.takeIf { init == null }
    val type = LocalPixelType.current
    asking?.let { a -> DeleteHabitDialog(a, onDismiss = { vm.asking.value = null }, onDelete = { vm.delete() }) }

    var name by remember { mutableStateOf(init?.name ?: preset?.name ?: "") }
    // an old pixel icon shows (and saves) as its modern look-alike
    var icon by remember { mutableStateOf(init?.icon?.let { AppIcons.of(it).id } ?: preset?.icon?.id ?: AppIcons.habitChoices.first().id) }
    var kind by remember { mutableStateOf(init?.kind ?: preset?.kind ?: HabitType.CHECK) }
    var target by remember { mutableStateOf(init?.target ?: preset?.target ?: 1) }
    var unit by remember { mutableStateOf(init?.unit ?: preset?.unit ?: "") }
    var schedule by remember { mutableStateOf(init?.rule?.schedule ?: Schedule.DAILY) }
    var weekdays by remember { mutableStateOf(init?.weekdays ?: 0x7F) }
    var perWeek by remember { mutableStateOf(init?.timesPerWeek?.takeIf { it > 0 } ?: 3) }
    var part by remember { mutableStateOf(init?.part ?: PartOfDay.ALL) }
    var remind by remember { mutableStateOf(init?.reminderMinute) }
    var pickingTime by remember { mutableStateOf(false) }
    var difficulty by remember { mutableStateOf(init?.difficulty ?: 2) }
    var linked by remember { mutableStateOf(init?.hasMoney == true) }
    var amount by remember { mutableStateOf(AmountInput(init?.moneyAmount ?: 0)) }
    var typingAmount by remember { mutableStateOf(false) }
    val play = s.jars.firstOrNull { it.code == JarCode.PLAY }?.jar?.id
    var fromJar by remember { mutableStateOf(init?.moneyFromJarId ?: play) }
    var toGoal by remember { mutableStateOf(init?.moneyToGoalId) }
    var toJar by remember { mutableStateOf(init?.moneyToJarId) }
    val canSave = name.isNotBlank() && (!linked || (amount.value > 0 && fromJar != null && (toGoal != null || toJar != null)))

    PixelScreen(
        if (init == null) "Thói quen mới" else "Sửa thói quen", onBack = onBack,
        actions = { if (init != null) RoundIconButton(Icons.Outlined.Delete, "Xoá thói quen", onClick = vm::askDelete) },
    ) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormCard(null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AppIconBadge(icon, size = 58.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PixelText("Tên thói quen", style = type.caption, color = Pal.InkSoft)
                        BigField(name, { name = it.take(28) }, "vd: Uống nước, Đọc sách", Modifier.fillMaxWidth())
                    }
                }
            }
            FormCard("Biểu tượng") {
                // six to a row, each icon as wide as a sixth of the card
                for (row in AppIcons.habitChoices.chunked(6)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (ic in row) {
                            Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                                AppIconBadge(ic.id, Modifier.clip(CircleShape).clickable { icon = ic.id }, size = 46.dp, selected = ic.id == icon)
                            }
                        }
                        repeat(6 - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
            FormCard("Kiểu") {
                KindPicker(kind) { k ->
                    kind = k
                    target = when (k) {
                        HabitType.COUNT -> if (target > 1) target else 8
                        HabitType.TIMER -> if (target >= 5) target else 45
                        else -> 1
                    }
                    if (k == HabitType.QUIT && schedule == Schedule.WEEKLY) schedule = Schedule.DAILY
                }
                when (kind) {
                    HabitType.COUNT -> {
                        RoundStepper("Mỗi ngày", "$target", onMinus = { target = (target - 1).coerceAtLeast(2) }, onPlus = { target = (target + 1).coerceAtMost(99) })
                        BigField(unit, { unit = it.take(10) }, "đơn vị, vd: cốc, trang, lần", Modifier.fillMaxWidth())
                    }
                    HabitType.TIMER -> RoundStepper("Mỗi ngày", "$target phút", onMinus = { target = (target - 5).coerceAtLeast(5) }, onPlus = { target = (target + 5).coerceAtMost(480) })
                    HabitType.QUIT -> Hint("Mặc định Sen giữ được mỗi ngày; lỡ thì bấm \"Lỡ rồi\". Hết ngày mới tính.")
                    HabitType.CHECK -> Unit
                }
            }
            FormCard("Lặp lại") {
                val options = if (kind == HabitType.QUIT) listOf(Schedule.DAILY, Schedule.WEEKDAYS) else Schedule.entries
                PixelTabs(options, schedule, { scheduleName(it) }) { schedule = it }
                if (schedule == Schedule.WEEKDAYS) WeekdayCircles(weekdays) { i -> (weekdays xor (1 shl i)).let { if (it != 0) weekdays = it } }
                if (schedule == Schedule.WEEKLY) {
                    RoundStepper("Mỗi tuần", "$perWeek lần", onMinus = { perWeek = (perWeek - 1).coerceAtLeast(1) }, onPlus = { perWeek = (perWeek + 1).coerceAtMost(6) })
                }
            }
            FormCard("Buổi & nhắc nhở") {
                PixelTabs(PartOfDay.entries, part, { it.label }) { part = it }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        PixelText("Nhắc tôi", style = type.bodyBold, color = Pal.Ink)
                        PixelText(remind?.let { "Lúc ${timeLabel(it)} các ngày có lịch" } ?: "Tắt", style = type.caption, color = Pal.InkSoft)
                    }
                    if (remind != null) PixelTextButton(timeLabel(remind!!), onClick = { pickingTime = true }, look = ButtonLook.Plain)
                    SoftToggle(remind != null) { on -> remind = if (on) defaultReminder(part) else null }
                }
            }
            FormCard("Độ khó") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((level, label) in listOf(1 to "Dễ", 2 to "Vừa", 3 to "Khó")) {
                        ChoiceTile(difficulty == level, null, label, "${level * 2} xu mỗi lần", Modifier.weight(1f)) { difficulty = level }
                    }
                }
            }
            FormCard("Nối tiền") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Hint(
                        if (kind == HabitType.QUIT) "Mỗi ngày giữ được, trẫm chuyển một khoản sang chỗ Sen chọn. Tiền vẫn trong ví, chỉ đổi lọ."
                        else "Mỗi lần xong, trẫm thưởng Sen một khoản vào chỗ Sen chọn. Tiền vẫn trong ví, chỉ đổi lọ.",
                        Modifier.weight(1f),
                    )
                    SoftToggle(linked) { linked = it }
                }
                if (linked) {
                    PixelTextButton(
                        if (amount.value == 0L) "Bao nhiêu?" else formatVnd(amount.value),
                        onClick = { typingAmount = !typingAmount }, look = ButtonLook.Plain, modifier = Modifier.fillMaxWidth(),
                    )
                    if (typingAmount) PixelKeypad(onKey = { amount = amount.press(it) })
                    PixelText("Lấy từ lọ", style = type.caption, color = Pal.InkSoft)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (j in s.jars) PixelChip(j.jar.name, selected = fromJar == j.jar.id) { fromJar = j.jar.id }
                    }
                    PixelText("Chuyển vào", style = type.caption, color = Pal.InkSoft)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (g in s.goals) PixelChip("Mục tiêu ${g.name}", selected = toGoal == g.id) {
                            toGoal = g.id
                            toJar = null
                        }
                        for (j in s.jars.filter { it.jar.id != fromJar }) PixelChip(j.jar.name, selected = toGoal == null && toJar == j.jar.id) {
                            toJar = j.jar.id
                            toGoal = null
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        // the save button stays at the bottom, above the keyboard too
        PixelButton(
            onClick = {
                val base = init ?: HabitEntity(name = "", type = kind.name, icon = icon, closedThrough = 0, createdDay = 0)
                vm.save(
                    base.copy(
                        name = name.trim(), type = kind.name, icon = icon, target = target, unit = if (kind == HabitType.COUNT) unit.trim() else "",
                        schedule = schedule.name, weekdays = weekdays, timesPerWeek = if (schedule == Schedule.WEEKLY) perWeek else 0,
                        partOfDay = part.name, reminderMinute = remind, difficulty = difficulty,
                        moneyAmount = if (linked) amount.value else 0, moneyFromJarId = if (linked) fromJar else null,
                        moneyToGoalId = if (linked) toGoal else null, moneyToJarId = if (linked && toGoal == null) toJar else null,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).height(54.dp),
            enabled = canSave,
        ) {
            PixelText(if (init == null) "Tạo thói quen" else "Lưu thói quen", style = type.title, color = if (canSave) Pal.OnPrimary else Pal.InkFaint)
        }
    }
    if (pickingTime) {
        PixelTimePicker(remind, onPick = { remind = it ?: remind; pickingTime = false }, onDismiss = { pickingTime = false })
    }
}

private fun scheduleName(s: Schedule) = when (s) {
    Schedule.DAILY -> "Mỗi ngày"
    Schedule.WEEKDAYS -> "Chọn thứ"
    Schedule.WEEKLY -> "Số lần/tuần"
}

private fun defaultReminder(part: PartOfDay) = when (part) {
    PartOfDay.MORNING -> 7 * 60
    PartOfDay.AFTERNOON -> 14 * 60
    PartOfDay.EVENING -> 20 * 60
    PartOfDay.ALL -> 9 * 60
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) = PixelText(text, style = LocalPixelType.current.caption, color = Pal.InkSoft, modifier = modifier)

// ------------------------------------------------------------------ detail

data class HabitDetailUi(val habit: HabitEntity? = null, val month: YearMonth = YearMonth.now(), val logs: List<HabitLogEntity> = emptyList())

@OptIn(ExperimentalCoroutinesApi::class)
class HabitDetailViewModel(private val c: AppContainer, private val id: Long) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now())

    // the last habit seen stays on screen while a delete navigates away
    val state: StateFlow<HabitDetailUi> = month.flatMapLatest { ym ->
        combine(c.habits.habit(id).filterNotNull(), c.habits.logs(id, ym.atDay(1), ym.atEndOfMonth())) { h, logs -> HabitDetailUi(h, ym, logs) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitDetailUi())

    val asking = MutableStateFlow<DeleteAsk?>(null)

    /** Set once the delete has finished, so leaving the screen cannot cancel it halfway. */
    val deleted = MutableStateFlow(false)

    fun shift(months: Long) {
        val next = month.value.plusMonths(months)
        if (!next.isAfter(YearMonth.now())) month.value = next
    }

    fun askDelete() = viewModelScope.launch { state.value.habit?.let { asking.value = askDelete(c, it) } }

    fun delete() = viewModelScope.launch {
        if (asking.value == null) return@launch
        asking.value = null
        deleteHabit(c, id)
        deleted.value = true
    }
}

@Composable
fun HabitDetailScreen(vm: HabitDetailViewModel, onBack: () -> Unit, onEdit: () -> Unit, onDeleted: () -> Unit) {
    val s by vm.state.collectAsState()
    val deleted by vm.deleted.collectAsState()
    val asking by vm.asking.collectAsState()
    LaunchedEffect(deleted) { if (deleted) onDeleted() }
    val h = s.habit ?: return
    val m = LocalPixelMetrics.current
    val type = LocalPixelType.current
    asking?.let { a -> DeleteHabitDialog(a, onDismiss = { vm.asking.value = null }, onDelete = { vm.delete() }) }
    PixelScreen(h.name, onBack = onBack, actions = {
        RoundIconButton(Icons.Outlined.Delete, "Xoá thói quen", onClick = vm::askDelete)
        PixelTextButton("Sửa", onClick = onEdit, look = ButtonLook.Plain)
    }) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(m.unit * 3)) {
            PixelPanel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(m.unit)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconBadge(h.icon, size = 56.dp)
                        Spacer(Modifier.width(m.unit * 2))
                        Column(Modifier.weight(1f)) {
                            PixelText("Sức mạnh ${h.strength.toInt()}%", style = type.title)
                            PixelText(listOf(h.kind.label, scheduleLabel(h), targetLabel(h)).filter { it.isNotEmpty() }.joinToString(" · "), style = type.caption, color = Pal.InkSoft)
                        }
                    }
                    PixelProgress(h.strength / 100f, color = Pal.Green)
                    PixelText("Chuỗi ${h.streak} · kỷ lục ${h.bestStreak} · vé nghỉ ${h.tickets}/${HabitEngine.MAX_TICKETS}", style = type.body)
                    PixelText("Giữ ${HabitEngine.TICKET_EVERY} lần liên tiếp được 1 vé; lỡ một lần trẫm tự dùng vé cho Sen.", style = type.caption, color = Pal.InkSoft)
                    if (h.hasMoney) PixelText("Nối tiền: ${formatVnd(h.moneyAmount)} mỗi lần", style = type.caption, color = Pal.InkSoft)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PixelTextButton("<", onClick = { vm.shift(-1) }, look = ButtonLook.Plain)
                PixelText("Tháng ${s.month.monthValue}/${s.month.year}", style = type.bodyBold, color = Pal.Ink, align = TextAlign.Center, modifier = Modifier.weight(1f))
                PixelTextButton(">", onClick = { vm.shift(1) }, enabled = s.month.isBefore(YearMonth.now()), look = ButtonLook.Plain)
            }
            MonthGrid(h, s.month, s.logs)
            Row(horizontalArrangement = Arrangement.spacedBy(m.unit * 3)) {
                Legend(Pal.Green, "xong")
                Legend(Pal.Sky, "nghỉ (vé)")
                Legend(Pal.Red, "lỡ")
                Legend(Pal.Line, "không cần")
            }
        }
    }
}

private fun cellColor(h: HabitEntity, log: HabitLogEntity?, day: LocalDate, today: LocalDate): Color? {
    val epoch = day.toEpochDay()
    if (epoch < h.createdDay || day.isAfter(today)) return null
    return when (log?.status) {
        "DONE", "KEPT" -> Pal.Green
        "RESTED" -> Pal.Sky
        "MISSED", "FAILED" -> Pal.Red
        else -> when {
            !HabitEngine.isScheduled(h.rule, day) -> Pal.Line
            h.kind == HabitType.QUIT && day == today -> Pal.Green.copy(alpha = 0.5f)
            else -> Pal.Well
        }
    }
}

@Composable
private fun MonthGrid(h: HabitEntity, month: YearMonth, logs: List<HabitLogEntity>) {
    val m = LocalPixelMetrics.current
    val type = LocalPixelType.current
    val today = LocalDate.now()
    val byDay = logs.associateBy { it.day }
    val lead = month.atDay(1).dayOfWeek.value - 1
    val cells = lead + month.lengthOfMonth()
    Column(verticalArrangement = Arrangement.spacedBy(m.unit)) {
        Row {
            for (d in WEEKDAY_SHORT) PixelText(d, style = type.caption, color = Pal.InkSoft, align = TextAlign.Center, modifier = Modifier.weight(1f))
        }
        for (week in 0 until (cells + 6) / 7) {
            Row(horizontalArrangement = Arrangement.spacedBy(m.unit)) {
                for (col in 0 until 7) {
                    val n = week * 7 + col - lead + 1
                    Box(Modifier.weight(1f).aspectRatio(1.4f), contentAlignment = Alignment.Center) {
                        if (n in 1..month.lengthOfMonth()) {
                            val day = month.atDay(n)
                            val color = cellColor(h, byDay[day.toEpochDay()], day, today)
                            if (color != null) {
                                Canvas(Modifier.fillMaxWidth().aspectRatio(1.4f)) {
                                    val u = m.ui.toFloat()
                                    val r = androidx.compose.ui.geometry.CornerRadius(u * 3)
                                    drawRoundRect(color, cornerRadius = r)
                                    if (day == today) drawRoundRect(Pal.Accent, cornerRadius = r, style = androidx.compose.ui.graphics.drawscope.Stroke(u))
                                }
                            }
                            PixelText("$n", style = type.caption, color = if (color == Pal.Green || color == Pal.Sky || color == Pal.Red) Pal.Card else if (color == null) Pal.InkFaint else Pal.Ink)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    val m = LocalPixelMetrics.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(m.unit * 4)) { drawRect(color) }
        Spacer(Modifier.width(m.unit))
        PixelText(label, style = LocalPixelType.current.caption, color = Pal.InkSoft)
    }
}
