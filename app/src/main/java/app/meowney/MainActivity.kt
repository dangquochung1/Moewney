package app.meowney

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.res.ResourcesCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import app.meowney.core.data.TxnDraft
import app.meowney.core.notify.EveningReminder
import app.meowney.core.notify.MorningReminder
import app.meowney.core.notify.HabitReminder
import app.meowney.core.notify.PomodoroTimer
import app.meowney.core.notify.CalendarReminder
import app.meowney.feature.habit.PomodoroScreen
import app.meowney.feature.calendar.CalendarActions
import app.meowney.feature.notes.DiaryPageScreen
import app.meowney.feature.notes.DiaryPageViewModel
import app.meowney.feature.notes.DiaryViewModel
import app.meowney.feature.notes.MoodStatsScreen
import app.meowney.feature.notes.MoodStatsViewModel
import app.meowney.feature.notes.NoteBinScreen
import app.meowney.feature.notes.NoteBinViewModel
import app.meowney.feature.notes.NoteEditScreen
import app.meowney.feature.notes.NoteEditViewModel
import app.meowney.feature.notes.NoteSearchScreen
import app.meowney.feature.notes.NoteSearchViewModel
import app.meowney.feature.notes.NotesActions
import app.meowney.feature.notes.NotesGate
import app.meowney.feature.game.GiftScreen
import app.meowney.feature.game.GiftTab
import app.meowney.feature.game.GiftViewModel
import app.meowney.feature.notes.NotesScreen
import app.meowney.feature.notes.NotesViewModel
import app.meowney.feature.calendar.CalendarScreen
import app.meowney.feature.calendar.CalendarViewModel
import app.meowney.feature.calendar.EventEditScreen
import app.meowney.feature.calendar.EventEditViewModel
import app.meowney.feature.calendar.LabelsScreen
import app.meowney.feature.calendar.LabelsViewModel
import app.meowney.feature.calendar.TodoEditScreen
import app.meowney.feature.calendar.TodoEditViewModel
import app.meowney.feature.habit.PomodoroViewModel
import app.meowney.widget.OPEN_POMODORO
import app.meowney.widget.EXTRA_HABIT
import app.meowney.core.sprite.SpriteAtlas
import app.meowney.core.ui.MeowneyTheme
import app.meowney.core.ui.Pal
import app.meowney.core.ui.SeasonLook
import app.meowney.core.ui.ThemeSeason
import app.meowney.core.ui.PixelText
import app.meowney.core.ui.vmFactory
import app.meowney.feature.entry.BorrowDialog
import app.meowney.feature.entry.EntryMode
import app.meowney.feature.entry.EntryPrefill
import app.meowney.feature.entry.EntryScreen
import app.meowney.feature.entry.EntryViewModel
import app.meowney.feature.entry.PourScreen
import app.meowney.feature.entry.PourViewModel
import app.meowney.feature.money.DebtsScreen
import app.meowney.feature.money.DebtsViewModel
import app.meowney.feature.money.GoalScreen
import app.meowney.feature.money.GoalViewModel
import app.meowney.feature.money.JarDetailScreen
import app.meowney.feature.money.JarDetailViewModel
import app.meowney.feature.money.MoneyScreen
import app.meowney.feature.money.RecurringScreen
import app.meowney.feature.money.RecurringViewModel
import app.meowney.feature.money.ReportScreen
import app.meowney.feature.habit.HabitDetailScreen
import app.meowney.feature.habit.HabitDetailViewModel
import app.meowney.feature.habit.HabitEditScreen
import app.meowney.feature.habit.HabitEditViewModel
import app.meowney.feature.habit.HabitsScreen
import app.meowney.feature.habit.HabitsViewModel
import app.meowney.feature.money.ReportViewModel
import app.meowney.core.data.code
import app.meowney.feature.money.MoneyViewModel
import app.meowney.feature.money.WalletsScreen
import app.meowney.feature.money.WalletsViewModel
import app.meowney.feature.onboarding.OnboardingScreen
import app.meowney.feature.onboarding.OnboardingViewModel
import app.meowney.feature.room.HomeActions
import app.meowney.feature.room.HomeScreen
import app.meowney.feature.room.HomeViewModel
import app.meowney.feature.settings.CreditsScreen
import app.meowney.feature.settings.SettingsScreen
import app.meowney.feature.settings.SettingsViewModel
import app.meowney.feature.settings.XiaomiGuideScreen
import app.meowney.feature.uikit.UiKitScreen
import app.meowney.widget.EXTRA_OPEN
import app.meowney.core.data.Settings
import app.meowney.core.data.todaySnapshot
import app.meowney.core.format.formatVnd
import app.meowney.core.ui.Zoom
import app.meowney.core.ui.BarBody
import app.meowney.core.ui.BottomBar
import app.meowney.core.ui.LocalBarSpace
import app.meowney.core.ui.MainTab
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.navigation.compose.currentBackStackEntryAsState
import app.meowney.feature.room.WakeIntro
import app.meowney.feature.room.wakeGreeting
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import java.time.LocalTime
import app.meowney.widget.OPEN_ENTRY
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Everything the screens need from assets/, loaded once. */
class GameAssets(
    val sprites: SpriteAtlas,
    val pixelTypeface: Typeface,
    val onboarded: Boolean,
    /** Null = no intro (onboarding shows instead). */
    val intro: IntroPlan?,
)

/** [full] = the first open of the day: the cat wakes up. */
class IntroPlan(val full: Boolean, val catColor: Int, val greeting: String?)

@Serializable object HomeRoute
@Serializable object OnboardingRoute
@Serializable data class EntryRoute(val mode: String = "EXPENSE", val txnId: Long = -1, val amount: Long = 0, val note: String = "", val categoryId: Long = -1)
@Serializable data class PourRoute(val amount: Long, val walletId: Long, val categoryId: Long, val note: String, val day: Long, val editing: Long = -1)
@Serializable object MoneyRoute
@Serializable data class JarRoute(val id: Long)
@Serializable data class GoalRoute(val id: Long)
@Serializable object DebtsRoute
@Serializable object RecurringRoute
@Serializable data class ReportRoute(val yyyymm: Int = -1, val tab: Int = 0)
@Serializable object HabitsRoute
@Serializable data class HabitRoute(val id: Long)
@Serializable data class HabitEditRoute(val id: Long = -1, val preset: String? = null)
@Serializable data class PomodoroRoute(val habitId: Long = -1)
@Serializable data class CalendarRoute(val day: Long = Long.MIN_VALUE)
@Serializable data class EventEditRoute(val id: Long = -1, val day: Long = Long.MIN_VALUE, val minute: Int = -1)
@Serializable data class TodoEditRoute(val id: Long = -1, val day: Long = Long.MIN_VALUE)
@Serializable object LabelsRoute
@Serializable data class NotesRoute(val tab: Int = 0)
@Serializable data class NoteEditRoute(val id: Long = -1)
@Serializable data class DiaryRoute(val day: Long = Long.MIN_VALUE, val mood: Int = -1)
@Serializable object NoteSearchRoute
@Serializable object MoodStatsRoute
@Serializable data class NoteBinRoute(val archive: Boolean = false)
@Serializable data class GiftRoute(val tab: String = "WHEEL")
@Serializable object WalletsRoute
@Serializable object SettingsRoute
@Serializable object XiaomiRoute
@Serializable object CreditsRoute
@Serializable object UiKitRoute

class MainActivity : FragmentActivity() {
    private var loaded by mutableStateOf<GameAssets?>(null)

    /** A screen asked for from outside (the widget "+"), consumed once shown. */
    private var openRequest by mutableStateOf<String?>(null)
    private var openHabit = -1L

    override fun onStart() {
        super.onStart()
        container.notesLock.onAppShown()
        SeasonLook.refresh()
        lifecycleScope.launch { container.settings.markOpen(LocalDate.now().toEpochDay()) }
    }

    override fun onStop() {
        super.onStop()
        container.notesLock.onAppHidden()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openHabit = intent.getLongExtra(EXTRA_HABIT, -1L)
        openRequest = intent.getStringExtra(EXTRA_OPEN)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // pale seasonal pages everywhere: dark bar icons (a night sky switches them while it shows)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        splash.setKeepOnScreenCondition { loaded == null }
        val c = container
        if (savedInstanceState == null) {
            openHabit = intent.getLongExtra(EXTRA_HABIT, -1L)
            openRequest = intent.getStringExtra(EXTRA_OPEN)
        }

        lifecycleScope.launch {
            loaded = withContext(Dispatchers.IO) {
                val settings = c.settings.now()
                // the first frame already wears the right season (the splash still covers it)
                SeasonLook.sync(ThemeSeason.parse(settings.themeSeason))
                c.sfx.enabled = settings.soundOn
                c.purr.enabled = settings.soundOn
                c.music.enabled = settings.musicOn
                app.meowney.core.notify.CatNotifier.createChannels(this@MainActivity)
                EveningReminder.schedule(this@MainActivity, settings.reminderMinute, settings.reminderOn)
                MorningReminder.schedule(this@MainActivity)
                HabitReminder.schedule(this@MainActivity)
                HabitReminder.scheduleClose(this@MainActivity)
                PomodoroTimer.createChannels(this@MainActivity)
                c.calendar.ensureLabels()
                runCatching { c.notes.purge() }
                CalendarReminder.schedule(this@MainActivity)
                PomodoroTimer.catchUp(this@MainActivity)
                // the planets, so the first frame has them (the sky is drawn, not loaded)
                with(c.skies) {
                    planet("earth")
                    planet("moon")
                }
                GameAssets(
                    sprites = c.sprites,
                    pixelTypeface = c.typeface,
                    onboarded = settings.onboarded,
                    intro = introPlan(c, settings, fromWidget = openRequest != null),
                )
            }
        }

        setContent {
            val game = loaded ?: return@setContent
            MeowneyTheme(game.sprites) {
                Box(Modifier.fillMaxSize()) {
                    App(game, c, openRequest, openHabit) { openRequest = null }
                    var intro by remember { mutableStateOf(game.intro) }
                    intro?.let { plan ->
                        WakeIntro(plan.full, plan.catColor, plan.greeting, onDone = { intro = null })
                    }
                }
            }
        }
    }
}

private suspend fun introPlan(c: AppContainer, settings: Settings, fromWidget: Boolean): IntroPlan? {
    if (!settings.onboarded) return null
    val today = LocalDate.now().toEpochDay()
    // in the cat's nap hours Sen finds it asleep, so the wake-up scene waits for a later open
    val napping = app.meowney.feature.room.CatClock.sleepHour(LocalTime.now().hour)
    val full = !fromWidget && !napping && settings.lastIntroDay != today
    if (full) c.settings.markIntro(today)
    val greeting = wakeGreeting(LocalTime.now().hour, settings.catName)
    return IntroPlan(full, settings.catColor, greeting)
}

@androidx.compose.runtime.Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun App(game: GameAssets, c: AppContainer, openRequest: String?, openHabit: Long, onOpened: () -> Unit) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack() }
    // a new quarter can start while the app stays open
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000)
            SeasonLook.refresh()
        }
    }
    // one home model for the whole activity: home uses it, the bottom bar reads its badges
    val homeVm: HomeViewModel = viewModel(factory = vmFactory { HomeViewModel(c) })
    val homeState by homeVm.state.collectAsState()
    val current by nav.currentBackStackEntryAsState()
    val tab = current?.let(::mainTab)
    Zoom.isTab = { mainTab(it) != null }
    val keyboard = androidx.compose.foundation.layout.WindowInsets.isImeVisible
    val showBar = tab != null && !keyboard
    fun go(t: MainTab) {
        if (t == MainTab.Home) {
            nav.popBackStack<HomeRoute>(inclusive = false)
            return
        }
        val route: Any = when (t) {
            MainTab.Money -> MoneyRoute
            MainTab.Habits -> HabitsRoute
            MainTab.Calendar -> CalendarRoute()
            MainTab.Notes -> NotesRoute()
            MainTab.Home -> return
        }
        nav.navigate(route) {
            popUpTo<HomeRoute>()
            launchSingleTop = true
        }
    }

    /** After a habit is deleted: straight back to the list (it is always under its detail and edit screens). */
    fun toHabits() {
        if (!nav.popBackStack<HabitsRoute>(inclusive = false)) {
            nav.navigate(HabitsRoute) {
                popUpTo<HomeRoute>()
                launchSingleTop = true
            }
        }
    }
    LaunchedEffect(openRequest) {
        if (openRequest == OPEN_ENTRY) {
            val onboarding = nav.currentBackStackEntry?.destination?.hasRoute(OnboardingRoute::class) ?: !game.onboarded
            if (!onboarding) nav.navigate(EntryRoute()) { launchSingleTop = true }
        }
        if (openRequest == OPEN_POMODORO && game.onboarded) nav.navigate(PomodoroRoute(openHabit)) { launchSingleTop = true }
        // a message from the cat opens the screen it is about
        if (game.onboarded) when (openRequest) {
            app.meowney.widget.OPEN_CALENDAR -> nav.navigate(CalendarRoute()) { launchSingleTop = true }
            app.meowney.widget.OPEN_HABITS -> nav.navigate(HabitsRoute) { launchSingleTop = true }
            app.meowney.widget.OPEN_MONEY -> nav.navigate(MoneyRoute) { launchSingleTop = true }
        }
        if (openRequest != null) onOpened()
    }
    // first open of a new month: the cat hands over last month's report card
    LaunchedEffect(Unit) {
        if (game.onboarded && openRequest == null) {
            val pending = withContext(Dispatchers.IO) { c.reports.pending(LocalDate.now()) }
            if (pending != null) nav.navigate(ReportRoute(pending.code())) { launchSingleTop = true }
        }
    }
    // the pages run under the bar (its cradle and corners show the page), the bar floats on top
    Box(Modifier.fillMaxSize().background(Pal.Canvas)) {
    CompositionLocalProvider(LocalBarSpace provides if (showBar) BarBody else 0.dp) {
    NavHost(
        nav,
        modifier = Modifier.fillMaxSize(),
        startDestination = if (game.onboarded) HomeRoute else OnboardingRoute,
        enterTransition = Zoom.enter,
        exitTransition = Zoom.exit,
        popEnterTransition = Zoom.popEnter,
        popExitTransition = Zoom.popExit,
    ) {
        composable<OnboardingRoute> {
            val vm: OnboardingViewModel = viewModel(factory = vmFactory { OnboardingViewModel(c) })
            OnboardingScreen(vm, game.pixelTypeface, onFinished = {
                nav.navigate(HomeRoute) { popUpTo<OnboardingRoute> { inclusive = true } }
            })
        }
        composable<HomeRoute> {
            val vm = homeVm
            val state = homeState
            val event by c.events.pending.collectAsState()
            val pending by vm.pending.collectAsState()
            if (state.ready) {
                HomeScreen(
                    state = state,
                    catEvent = event,
                    onCatEventHandled = c.events::consume,
                    actions = HomeActions(
                        onSettings = { nav.navigate(SettingsRoute) },
                        onMoney = { nav.navigate(MoneyRoute) },
                        onAdd = { nav.navigate(EntryRoute()) },
                        onQuick = vm::quickLog,
                        onPin = vm::togglePin,
                        onNoSpend = vm::claimNoSpend,
                        onPayBill = { bill, amount -> vm.payBill(bill, amount) },
                        onSkipBill = { vm.skipBill(it) },
                        onBackupNudged = vm::markBackupNudge,
                        onHabits = { nav.navigate(HabitsRoute) },
                        onHabitTap = vm::habitTap,
                        onHabitCount = vm::habitCount,
                        onHabitFailed = vm::habitFailed,
                        onTimer = { nav.navigate(PomodoroRoute(it.habit.id)) },
                        onCalendar = { nav.navigate(CalendarRoute()) },
                        onNotes = { nav.navigate(NotesRoute()) },
                        onDiary = { mood -> nav.navigate(DiaryRoute(mood = mood ?: -1)) },
                        onNote = { nav.navigate(NoteEditRoute(it)) },
                        onCheck = { vm.toggleCheck(it) },
                        onGift = { nav.navigate(GiftRoute()) },
                        onShop = { nav.navigate(GiftRoute("SHOP")) { popUpTo<HomeRoute>(); launchSingleTop = true } },
                        onWardrobe = { nav.navigate(GiftRoute("SHOP")) { popUpTo<HomeRoute>(); launchSingleTop = true } },
                        onChallenge = { nav.navigate(GiftRoute("TROPHY")) { popUpTo<HomeRoute>(); launchSingleTop = true } },
                        onTodo = vm::todoToggle,
                    ),
                )
            }
            pending?.let { BorrowDialog(it, state.jarNames, onConfirm = vm::confirmBorrow, onDismiss = vm::dismissBorrow) }
        }
        composable<EntryRoute> { entry ->
            val r = entry.toRoute<EntryRoute>()
            val vm: EntryViewModel = viewModel(factory = vmFactory {
                EntryViewModel(
                    c, EntryMode.valueOf(r.mode), r.txnId.takeIf { it >= 0 },
                    EntryPrefill(r.amount, r.note, r.categoryId.takeIf { it >= 0 }).takeIf { r.amount > 0 },
                )
            })
            EntryScreen(vm, onBack = back, onDone = back, onPour = { p ->
                nav.navigate(
                    PourRoute(p.draft.amount, p.draft.walletId, p.draft.categoryId ?: -1, p.draft.note, p.draft.date.toEpochDay(), p.editing ?: -1),
                ) { popUpTo<EntryRoute> { inclusive = true } }
            })
        }
        composable<PourRoute> { entry ->
            val r = entry.toRoute<PourRoute>()
            val vm: PourViewModel = viewModel(factory = vmFactory {
                PourViewModel(
                    c,
                    TxnDraft(r.amount, r.walletId, categoryId = r.categoryId.takeIf { it >= 0 }, note = r.note, date = LocalDate.ofEpochDay(r.day)),
                    r.editing.takeIf { it >= 0 },
                )
            })
            PourScreen(vm, game.pixelTypeface, onBack = back, onDone = back)
        }
        composable<MoneyRoute> {
            val vm: MoneyViewModel = viewModel(factory = vmFactory { MoneyViewModel(c) })
            MoneyScreen(
                vm, game.pixelTypeface, onBack = back,
                onJar = { nav.navigate(JarRoute(it)) },
                onWallets = { nav.navigate(WalletsRoute) },
                onTxn = { nav.navigate(EntryRoute(txnId = it)) },
                onAdd = { nav.navigate(EntryRoute()) },
                onGoal = { nav.navigate(GoalRoute(it)) },
                onDebts = { nav.navigate(DebtsRoute) },
                onRecurring = { nav.navigate(RecurringRoute) },
                onReport = { nav.navigate(ReportRoute()) },
            )
        }
        composable<HabitsRoute> {
            val vm: HabitsViewModel = viewModel(factory = vmFactory { HabitsViewModel(c) })
            val pomodoro: PomodoroViewModel = viewModel(factory = vmFactory { PomodoroViewModel(c, -1) })
            HabitsScreen(
                vm, pomodoro,
                onNew = { nav.navigate(HabitEditRoute(preset = it)) },
                onOpen = { nav.navigate(HabitRoute(it)) },
                onEdit = { nav.navigate(HabitEditRoute(it)) },
                onPomodoro = { nav.navigate(PomodoroRoute()) },
            )
        }
        composable<CalendarRoute> { entry ->
            val day = entry.toRoute<CalendarRoute>().day
            // open on the view used last time (Day the first time)
            val settings by c.settings.flow.collectAsState(initial = null)
            val startView = settings?.calendarView ?: return@composable
            val vm: CalendarViewModel = viewModel(factory = vmFactory {
                CalendarViewModel(
                    c,
                    if (day == Long.MIN_VALUE) LocalDate.now() else LocalDate.ofEpochDay(day),
                    runCatching { app.meowney.feature.calendar.CalView.valueOf(startView) }.getOrDefault(app.meowney.feature.calendar.CalView.DAY),
                )
            })
            CalendarScreen(
                vm,
                CalendarActions(
                    onBack = back,
                    onNewEvent = { d, minute -> nav.navigate(EventEditRoute(day = d.toEpochDay(), minute = minute ?: -1)) },
                    onNewTodo = { d -> nav.navigate(TodoEditRoute(day = d?.toEpochDay() ?: Long.MIN_VALUE)) },
                    onEvent = { nav.navigate(EventEditRoute(id = it)) },
                    onTodo = { nav.navigate(TodoEditRoute(id = it)) },
                    onLabels = { nav.navigate(LabelsRoute) },
                    onSpend = { e -> nav.navigate(EntryRoute(amount = e.event.cost, note = e.event.title, categoryId = e.event.costCategoryId ?: -1)) },
                    onMoney = { nav.navigate(MoneyRoute) },
                    onHabits = {
                        nav.navigate(HabitsRoute) {
                            popUpTo<HomeRoute>()
                            launchSingleTop = true
                        }
                    },
                ),
            )
        }
        composable<EventEditRoute> { entry ->
            val r = entry.toRoute<EventEditRoute>()
            val vm: EventEditViewModel = viewModel(factory = vmFactory { EventEditViewModel(c, r.id) })
            EventEditScreen(
                vm,
                presetDay = if (r.day == Long.MIN_VALUE) LocalDate.now() else LocalDate.ofEpochDay(r.day),
                presetMinute = r.minute.takeIf { it >= 0 },
                onBack = back, onDone = { nav.popBackStack() },
            )
        }
        composable<TodoEditRoute> { entry ->
            val r = entry.toRoute<TodoEditRoute>()
            val vm: TodoEditViewModel = viewModel(factory = vmFactory { TodoEditViewModel(c, r.id) })
            TodoEditScreen(
                vm,
                presetDay = if (r.day == Long.MIN_VALUE) null else LocalDate.ofEpochDay(r.day),
                onBack = back, onDone = { nav.popBackStack() },
            )
        }
        composable<NotesRoute> { entry ->
            val tab = entry.toRoute<NotesRoute>().tab
            val vm: NotesViewModel = viewModel(factory = vmFactory { NotesViewModel(c, tab) })
            val diary: DiaryViewModel = viewModel(factory = vmFactory { DiaryViewModel(c) })
            NotesGate(back) { NotesScreen(
                vm, diary,
                NotesActions(
                    onBack = back,
                    onNote = { nav.navigate(NoteEditRoute(it)) },
                    onNewNote = { nav.navigate(NoteEditRoute()) },
                    onDiary = { d, mood -> nav.navigate(DiaryRoute(d.toEpochDay(), mood ?: -1)) },
                    onSearch = { nav.navigate(NoteSearchRoute) },
                    onStats = { nav.navigate(MoodStatsRoute) },
                    onBin = { nav.navigate(NoteBinRoute(it)) },
                ),
            ) }
        }
        composable<NoteEditRoute> { entry ->
            val id = entry.toRoute<NoteEditRoute>().id
            val vm: NoteEditViewModel = viewModel(factory = vmFactory { NoteEditViewModel(c, id) })
            NotesGate(back) { NoteEditScreen(vm, onBack = back) }
        }
        composable<DiaryRoute> { entry ->
            val r = entry.toRoute<DiaryRoute>()
            val day = if (r.day == Long.MIN_VALUE) LocalDate.now() else LocalDate.ofEpochDay(r.day)
            val vm: DiaryPageViewModel = viewModel(factory = vmFactory { DiaryPageViewModel(c, day, r.mood.takeIf { it in 1..5 }) })
            NotesGate(back) { DiaryPageScreen(vm, onBack = back) }
        }
        composable<NoteSearchRoute> {
            val vm: NoteSearchViewModel = viewModel(factory = vmFactory { NoteSearchViewModel(c) })
            NotesGate(back) { NoteSearchScreen(vm, onBack = back, onNote = { nav.navigate(NoteEditRoute(it)) }, onDiary = { nav.navigate(DiaryRoute(it.toEpochDay())) }) }
        }
        composable<MoodStatsRoute> {
            val vm: MoodStatsViewModel = viewModel(factory = vmFactory { MoodStatsViewModel(c) })
            NotesGate(back) { MoodStatsScreen(vm, onBack = back) }
        }
        composable<NoteBinRoute> { entry ->
            val archive = entry.toRoute<NoteBinRoute>().archive
            val vm: NoteBinViewModel = viewModel(factory = vmFactory { NoteBinViewModel(c, archive) })
            NotesGate(back) { NoteBinScreen(vm, onBack = back, onOpen = { nav.navigate(NoteEditRoute(it)) }) }
        }
        composable<GiftRoute> { entry ->
            val tab = GiftTab.of(entry.toRoute<GiftRoute>().tab)
            val vm: GiftViewModel = viewModel(factory = vmFactory { GiftViewModel(c, tab) })
            GiftScreen(vm, onBack = back, onUseVoucher = { v ->
                nav.navigate(EntryRoute(amount = v.amount, note = v.name, categoryId = v.categoryId ?: -1))
            }) { t ->
                PixelText("${t.label}: sắp có", color = Pal.InkSoft)
            }
        }
        composable<LabelsRoute> {
            val vm: LabelsViewModel = viewModel(factory = vmFactory { LabelsViewModel(c) })
            LabelsScreen(vm, onBack = back)
        }
        composable<PomodoroRoute> { entry ->
            val habitId = entry.toRoute<PomodoroRoute>().habitId
            val vm: PomodoroViewModel = viewModel(factory = vmFactory { PomodoroViewModel(c, habitId) })
            PomodoroScreen(vm, onBack = back)
        }
        composable<HabitRoute> { entry ->
            val id = entry.toRoute<HabitRoute>().id
            val vm: HabitDetailViewModel = viewModel(factory = vmFactory { HabitDetailViewModel(c, id) })
            HabitDetailScreen(vm, onBack = back, onEdit = { nav.navigate(HabitEditRoute(id)) }, onDeleted = ::toHabits)
        }
        composable<HabitEditRoute> { entry ->
            val route = entry.toRoute<HabitEditRoute>()
            val vm: HabitEditViewModel = viewModel(factory = vmFactory { HabitEditViewModel(c, route.id, route.preset) })
            HabitEditScreen(vm, onBack = back, onDone = { nav.popBackStack() }, onDeleted = ::toHabits)
        }
        composable<ReportRoute> { entry ->
            val route = entry.toRoute<ReportRoute>()
            val month = route.yyyymm
            val vm: ReportViewModel = viewModel(factory = vmFactory { ReportViewModel(c, month) })
            val analytics: app.meowney.feature.money.AnalyticsViewModel = viewModel(factory = vmFactory { app.meowney.feature.money.AnalyticsViewModel(c) })
            val settings by c.settings.flow.collectAsState(initial = null)
            ReportScreen(vm, analytics, catColor = settings?.catColor ?: 0, onBack = back, startTab = route.tab)
        }
        composable<RecurringRoute> {
            val vm: RecurringViewModel = viewModel(factory = vmFactory { RecurringViewModel(c) })
            RecurringScreen(vm, onBack = back)
        }
        composable<DebtsRoute> {
            val vm: DebtsViewModel = viewModel(factory = vmFactory { DebtsViewModel(c) })
            DebtsScreen(vm, onBack = back)
        }
        composable<GoalRoute> { entry ->
            val id = entry.toRoute<GoalRoute>().id
            val vm: GoalViewModel = viewModel(factory = vmFactory { GoalViewModel(c, id) })
            GoalScreen(vm, onBack = back)
        }
        composable<JarRoute> { entry ->
            val id = entry.toRoute<JarRoute>().id
            val vm: JarDetailViewModel = viewModel(factory = vmFactory { JarDetailViewModel(c, id) })
            JarDetailScreen(vm, onBack = back)
        }
        composable<WalletsRoute> {
            val vm: WalletsViewModel = viewModel(factory = vmFactory { WalletsViewModel(c) })
            WalletsScreen(vm, onBack = back)
        }
        composable<SettingsRoute> {
            val ctx = androidx.compose.ui.platform.LocalContext.current.applicationContext
            val vm: SettingsViewModel = viewModel(factory = vmFactory { SettingsViewModel(c, ctx) })
            SettingsScreen(
                vm, onBack = back,
                onGift = { nav.navigate(GiftRoute(it)) },
                onXiaomi = { nav.navigate(XiaomiRoute) },
                onCredits = { nav.navigate(CreditsRoute) },
                onUiKit = { nav.navigate(UiKitRoute) },
            )
        }
        composable<XiaomiRoute> { XiaomiGuideScreen(onBack = back) }
        composable<CreditsRoute> { CreditsScreen(onBack = back) }
        composable<UiKitRoute> { UiKitScreen(onBack = back) }
    }
    }
    if (showBar) {
        BottomBar(tab!!, badges(homeState), homeState.catColor.takeIf { homeState.ready }, onSelect = ::go, Modifier.align(Alignment.BottomCenter))
    }
    }
}

/** Which bottom-bar tab a screen is, or null for the screens under them. */
private fun mainTab(entry: androidx.navigation.NavBackStackEntry): MainTab? {
    val d = entry.destination
    return when {
        d.hasRoute(HomeRoute::class) -> MainTab.Home
        d.hasRoute(MoneyRoute::class) -> MainTab.Money
        d.hasRoute(HabitsRoute::class) -> MainTab.Habits
        d.hasRoute(CalendarRoute::class) -> MainTab.Calendar
        d.hasRoute(NotesRoute::class) -> MainTab.Notes
        else -> null
    }
}

/** Little marks on the bar: unpaid bills, habits left, things on the calendar, no diary yet (the spin dot is on Home's gift button). */
private fun badges(s: app.meowney.feature.room.HomeState): Map<MainTab, String> = buildMap {
    if (!s.ready) return@buildMap
    if (s.billsDue.isNotEmpty()) put(MainTab.Money, "!")
    val habitsLeft = s.habits.count { !it.done }
    if (habitsLeft > 0) put(MainTab.Habits, if (habitsLeft > 9) "9" else "$habitsLeft")
    val now = java.time.LocalTime.now().let { it.hour * 60 + it.minute }
    val cal = s.calendarCount(now)
    if (cal > 0) put(MainTab.Calendar, if (cal > 9) "9" else "$cal")
    if (!s.diaryWritten) put(MainTab.Notes, "!")
}
