package app.meowney

import android.app.Application
import android.content.Context
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import app.meowney.core.sprite.SpriteAtlas
import app.meowney.core.AppEvents
import app.meowney.core.data.MoneyRepository
import app.meowney.core.data.Reports
import app.meowney.core.data.HabitRepository
import app.meowney.core.data.CalendarRepository
import app.meowney.core.data.NoteRepository
import app.meowney.core.notes.NoteImages
import app.meowney.core.data.SettingsStore
import app.meowney.core.db.MeowneyDb
import app.meowney.core.sound.Sfx
import app.meowney.core.ui.SeasonLook
import app.meowney.core.ui.ThemeSeason
import app.meowney.widget.WidgetClock
import app.meowney.widget.updateWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Manual dependency injection: one of each, created on first use. */
class AppContainer(val context: Context) {
    val db: MeowneyDb by lazy { MeowneyDb.open(context) }
    val money: MoneyRepository by lazy { MoneyRepository(db) }
    val reports: Reports by lazy { Reports(db) }
    val analytics: app.meowney.core.data.Analytics by lazy { app.meowney.core.data.Analytics(db) }
    val habits: HabitRepository by lazy { HabitRepository(db, money) }
    val calendar: CalendarRepository by lazy { CalendarRepository(db) }
    val noteImages: NoteImages by lazy { NoteImages(context) }
    val notes: NoteRepository by lazy { NoteRepository(db, noteImages) }
    val notesLock = app.meowney.core.notes.NotesLock()
    val game: app.meowney.core.data.GameRepository by lazy {
        app.meowney.core.data.GameRepository(db, object : app.meowney.core.data.CatProfile {
            override suspend fun current() = settings.now().let { it.catColor to it.catName }
            override suspend fun set(color: Int, name: String) {
                settings.update { it.copy(catColor = color, catName = name) }
            }
        })
    }
    val settings = SettingsStore(context)
    val events = AppEvents()
    val sfx: Sfx by lazy { Sfx(context) }
    val music: app.meowney.core.sound.Music by lazy { app.meowney.core.sound.Music(context) }
    val purr: app.meowney.core.sound.Purr by lazy { app.meowney.core.sound.Purr(context) }

    // Art shared by the app and the home-screen widgets (which may run without the activity).
    val sprites: SpriteAtlas by lazy { SpriteAtlas.load(context.assets) }
    val skies: app.meowney.core.ui.SkyLibrary by lazy { app.meowney.core.ui.SkyLibrary(context.assets) }
    val typeface: Typeface by lazy { ResourcesCompat.getFont(context, R.font.meowney_pixel_regular)!! }
}

class MeowneyApp : Application() {
    lateinit var container: AppContainer
        private set

    /** Lives as long as the process: keeps the home-screen widgets in step with the ledger. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @OptIn(FlowPreview::class)
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // both widgets turn day/night (and nap) on the hour, not on their own 30-minute timers
        runCatching { WidgetClock.schedule(this) }
        // the season the app is dressed in follows the palette button (or the month)
        appScope.launch(Dispatchers.Main) {
            container.settings.flow.map { it.themeSeason }.distinctUntilChanged()
                .collect { SeasonLook.sync(ThemeSeason.parse(it)) }
        }
        appScope.launch {
            val m = container.money
            combine(m.jarStates, container.calendar.todos, m.templates, container.settings.flow, container.game.state) { a, b, c, d, e -> listOf(a, b, c, d, e) }
                .drop(1) // the first value is what the widget already shows
                .debounce(800)
                .collect { runCatching { updateWidgets(this@MeowneyApp) } }
        }
    }
}

val Context.container: AppContainer get() = (applicationContext as MeowneyApp).container
