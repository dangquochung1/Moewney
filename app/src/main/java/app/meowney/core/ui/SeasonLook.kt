package app.meowney.core.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.YearMonth

/**
 * The four seasons of the app's look, by calendar quarter: spring January–March, summer
 * April–June, autumn July–September, winter October–December.
 *
 * Not the same thing as [app.meowney.core.game.Season], which is the shop's festival windows
 * (Tết, Halloween, Noel, mid-autumn).
 */
enum class ThemeSeason(val label: String) {
    SPRING("Xuân"),
    SUMMER("Hè"),
    AUTUMN("Thu"),
    WINTER("Đông");

    companion object {
        fun of(month: Int): ThemeSeason = entries[((month - 1) / 3).coerceIn(0, 3)]
        fun of(date: LocalDate): ThemeSeason = of(date.monthValue)
        fun of(month: YearMonth): ThemeSeason = of(month.monthValue)

        /** A stored pin ("SPRING", …); null or unknown means "follow the month". */
        fun parse(name: String?): ThemeSeason? = entries.firstOrNull { it.name == name }
    }
}

/**
 * The colours of one season. Page tones stay pale so dark text and dark status-bar icons read
 * on them; the accent is light enough for dark text on it ([Pal.OnPrimary]).
 */
@Immutable
class SeasonPalette(
    /** Day sky, top to bottom. */
    val skyTop: Color,
    val skyBottom: Color,
    /** Night sky (home and calendar after 18:00), top to bottom. */
    val nightTop: Color,
    val nightBottom: Color,
    /** Page background where nothing is painted. */
    val canvas: Color,
    /** Text fields, tab tracks, disabled fills. */
    val well: Color,
    /** Hairlines, plain-button borders, progress tracks. */
    val line: Color,
    /** Main buttons, the chosen chip, tab or day. */
    val accent: Color,
    val accentPressed: Color,
    /** The darker edge under an accent button. */
    val accentLip: Color,
    /** Accent-coloured text on white (about 5:1 or more). */
    val accentDeep: Color,
    /** Soft fills: a selected chip, today's cell. */
    val accentTint: Color,
    /** The underside of clouds. */
    val cloudShade: Color,
    /** The season's falling or floating bits: petals, seeds, leaves, snow. */
    val particles: List<Color>,
) {
    companion object {
        val Spring = SeasonPalette(
            skyTop = Color(0xFFCFE4FA), skyBottom = Color(0xFFFBF4F8),
            nightTop = Color(0xFF4B4F8F), nightBottom = Color(0xFFB69AD0),
            canvas = Color(0xFFFBF5F8), well = Color(0xFFF5EAF0), line = Color(0xFFEBD9E2),
            accent = Color(0xFFF49AB8), accentPressed = Color(0xFFEC87A9), accentLip = Color(0xFFCF6B8D),
            accentDeep = Color(0xFFA8355E), accentTint = Color(0xFFFDE6EF),
            cloudShade = Color(0xFFE5EDF8),
            particles = listOf(Color(0xFFF7B3C9), Color(0xFFF9CDDA), Color(0xFFFFE7EF)),
        )
        val Summer = SeasonPalette(
            skyTop = Color(0xFF9ED3F5), skyBottom = Color(0xFFEAF6FE),
            nightTop = Color(0xFF2F4C8C), nightBottom = Color(0xFF7FA6DE),
            canvas = Color(0xFFF1F8FD), well = Color(0xFFE6F0F8), line = Color(0xFFD6E5F1),
            accent = Color(0xFFF8CB46), accentPressed = Color(0xFFEDB92F), accentLip = Color(0xFFC9951A),
            accentDeep = Color(0xFF8A6200), accentTint = Color(0xFFFFF4CC),
            cloudShade = Color(0xFFDDEBF7),
            particles = listOf(Color(0xFFFFFFFF), Color(0xFFFFF6D6), Color(0xFFF3F1E6)),
        )
        val Autumn = SeasonPalette(
            skyTop = Color(0xFFF6D8C2), skyBottom = Color(0xFFFFF7F0),
            nightTop = Color(0xFF4A3F78), nightBottom = Color(0xFFC9879A),
            canvas = Color(0xFFFFF7F1), well = Color(0xFFF8ECE2), line = Color(0xFFEFDCCB),
            accent = Color(0xFFF4A259), accentPressed = Color(0xFFEA8F43), accentLip = Color(0xFFC8702A),
            accentDeep = Color(0xFF9A4A10), accentTint = Color(0xFFFDE8D6),
            cloudShade = Color(0xFFF3E2D8),
            particles = listOf(Color(0xFFE8743B), Color(0xFFF2A541), Color(0xFFC94F3D)),
        )
        val Winter = SeasonPalette(
            skyTop = Color(0xFFCFE6F7), skyBottom = Color(0xFFF3F9FD),
            nightTop = Color(0xFF2D3F73), nightBottom = Color(0xFF8DA6D6),
            canvas = Color(0xFFF3F8FC), well = Color(0xFFE7F0F7), line = Color(0xFFD6E4EF),
            accent = Color(0xFF7EC3EE), accentPressed = Color(0xFF67B3E3), accentLip = Color(0xFF3F8FC4),
            accentDeep = Color(0xFF1D6599), accentTint = Color(0xFFE0F1FC),
            cloudShade = Color(0xFFDCE8F3),
            particles = listOf(Color(0xFFFFFFFF), Color(0xFFE6F4FD), Color(0xFFD3ECFA)),
        )

        fun of(season: ThemeSeason): SeasonPalette = when (season) {
            ThemeSeason.SPRING -> Spring
            ThemeSeason.SUMMER -> Summer
            ThemeSeason.AUTUMN -> Autumn
            ThemeSeason.WINTER -> Winter
        }
    }
}

/**
 * The season the whole app is dressed in: the pinned one, or the one of today's month.
 * [season] is Compose state, so everything that reads a [Pal] colour redraws when it changes;
 * code outside Compose (widgets, notifications) reads the current value.
 */
object SeasonLook {
    /** The season Sen fixed with the palette button, or null to follow the month. */
    var pinned: ThemeSeason? by mutableStateOf(null)
        private set

    var season: ThemeSeason by mutableStateOf(ThemeSeason.of(LocalDate.now()))
        private set

    val palette: SeasonPalette get() = SeasonPalette.of(season)

    /** Applies a pin (null = follow the month) for [today]. */
    fun sync(pin: ThemeSeason?, today: LocalDate = LocalDate.now()) {
        if (pinned != pin) pinned = pin
        val next = pin ?: ThemeSeason.of(today)
        if (season != next) season = next
    }

    /** Re-reads the month (a new quarter starts while the app is open). */
    fun refresh(today: LocalDate = LocalDate.now()) = sync(pinned, today)

    /** The season for something dated [month]: the pin if there is one, else that month's own. */
    fun forMonth(month: YearMonth): ThemeSeason = pinned ?: ThemeSeason.of(month)
}
