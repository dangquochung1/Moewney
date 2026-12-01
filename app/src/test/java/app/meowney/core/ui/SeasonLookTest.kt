package app.meowney.core.ui

import androidx.compose.ui.graphics.Color
import app.meowney.core.ui.ThemeSeason.AUTUMN
import app.meowney.core.ui.ThemeSeason.SPRING
import app.meowney.core.ui.ThemeSeason.SUMMER
import app.meowney.core.ui.ThemeSeason.WINTER
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SeasonLookTest {
    private val nov = LocalDate.of(2026, 11, 30)

    @After fun followTheMonthAgain() = SeasonLook.sync(null)

    @Test fun calendarQuartersMakeTheSeasons() {
        assertThat((1..12).map { ThemeSeason.of(it) }).containsExactly(
            SPRING, SPRING, SPRING, SUMMER, SUMMER, SUMMER, AUTUMN, AUTUMN, AUTUMN, WINTER, WINTER, WINTER,
        ).inOrder()
        assertThat(ThemeSeason.of(LocalDate.of(2027, 1, 1))).isEqualTo(SPRING)
        assertThat(ThemeSeason.of(YearMonth.of(2026, 7))).isEqualTo(AUTUMN)
    }

    @Test fun aPinBeatsTheMonth() {
        SeasonLook.sync(null, nov)
        assertThat(SeasonLook.season).isEqualTo(WINTER)
        assertThat(SeasonLook.forMonth(YearMonth.of(2026, 5))).isEqualTo(SUMMER)

        SeasonLook.sync(SPRING, nov)
        assertThat(SeasonLook.season).isEqualTo(SPRING)
        // a pinned look dresses every month the same, the diary included
        assertThat(SeasonLook.forMonth(YearMonth.of(2026, 5))).isEqualTo(SPRING)

        assertThat(ThemeSeason.parse("AUTUMN")).isEqualTo(AUTUMN)
        assertThat(ThemeSeason.parse(null)).isNull()
        assertThat(ThemeSeason.parse("MONSOON")).isNull()
    }

    @Test fun refreshFollowsANewQuarterUnlessPinned() {
        SeasonLook.sync(null, LocalDate.of(2026, 12, 31))
        SeasonLook.refresh(LocalDate.of(2027, 1, 1))
        assertThat(SeasonLook.season).isEqualTo(SPRING)
        SeasonLook.sync(AUTUMN, LocalDate.of(2027, 1, 1))
        SeasonLook.refresh(LocalDate.of(2027, 4, 1))
        assertThat(SeasonLook.season).isEqualTo(AUTUMN)
    }

    @Test fun theAccentFollowsTheSeasonButCoinsStayGold() {
        SeasonLook.sync(WINTER)
        assertThat(Pal.Accent).isEqualTo(SeasonPalette.Winter.accent)
        assertThat(Pal.Canvas).isEqualTo(SeasonPalette.Winter.canvas)
        assertThat(CardTone.Selected.fill).isEqualTo(SeasonPalette.Winter.accentTint)
        assertThat(CardTone.Selected.border).isEqualTo(SeasonPalette.Winter.accent)

        SeasonLook.sync(SPRING)
        assertThat(Pal.Accent).isEqualTo(SeasonPalette.Spring.accent)
        assertThat(Pal.Primary).isEqualTo(SeasonPalette.Spring.accent)
        assertThat(CardTone.Selected.fill).isEqualTo(SeasonPalette.Spring.accentTint)

        assertThat(Pal.Gold).isEqualTo(Color(0xFFF2C14E))
        assertThat(CardTone.Lemon.fill).isEqualTo(Pal.GoldTint)
        assertThat(CardTone.Plain.border).isNull()
    }

    @Test fun everySeasonHasItsOwnAccent() {
        val accents = ThemeSeason.entries.map { SeasonPalette.of(it).accent }
        assertThat(accents.toSet()).hasSize(4)
    }
}
