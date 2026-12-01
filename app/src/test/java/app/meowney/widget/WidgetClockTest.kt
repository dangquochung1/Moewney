package app.meowney.widget

import app.meowney.core.ui.ThemeSeason
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDateTime

class WidgetClockTest {
    private fun at(month: Int, day: Int, hour: Int, minute: Int = 0) = LocalDateTime.of(2026, month, day, hour, minute)

    @Test fun nextChangeIsTheNextHourThePictureChanges() {
        // dawn: the night sky ends at 7
        assertThat(WidgetClock.nextChange(at(11, 30, 6, 59))).isEqualTo(at(11, 30, 7))
        // morning nap at 8, awake again at 12
        assertThat(WidgetClock.nextChange(at(11, 30, 7, 30))).isEqualTo(at(11, 30, 8))
        assertThat(WidgetClock.nextChange(at(11, 30, 9, 15))).isEqualTo(at(11, 30, 12))
        // dusk at 18, the night nap at 21
        assertThat(WidgetClock.nextChange(at(11, 30, 17, 30))).isEqualTo(at(11, 30, 18))
        assertThat(WidgetClock.nextChange(at(11, 30, 20, 10))).isEqualTo(at(11, 30, 21))
        // asleep under the night sky until 4
        assertThat(WidgetClock.nextChange(at(11, 30, 23, 0))).isEqualTo(at(12, 1, 4))
    }

    @Test fun aNewSeasonIsAChangeToo() {
        assertThat(WidgetClock.nextChange(LocalDateTime.of(2026, 12, 31, 23, 0))).isEqualTo(LocalDateTime.of(2027, 1, 1, 0, 0))
        assertThat(WidgetClock.nextChange(at(3, 31, 22, 0))).isEqualTo(at(4, 1, 0))
        assertThat(WidgetClock.phase(at(4, 1, 0)).autoSeason).isEqualTo(ThemeSeason.SUMMER)
    }

    @Test fun phaseFollowsTheCatsDay() {
        val noon = WidgetClock.phase(at(11, 30, 12))
        assertThat(noon.night).isFalse()
        assertThat(noon.asleep).isFalse()
        val late = WidgetClock.phase(at(11, 30, 22))
        assertThat(late.night).isTrue()
        assertThat(late.asleep).isTrue()
        assertThat(late.autoSeason).isEqualTo(ThemeSeason.WINTER)
    }
}
