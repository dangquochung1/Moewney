package app.meowney.core.ui

import app.meowney.core.db.DefaultData
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppIconsTest {
    @Test fun idsAreUniqueAndClearOfTheOldCells() {
        val ids = AppIcons.all.map { it.id }
        assertThat(ids).containsNoDuplicates()
        // raven16.png had 16 x 137 cells: new ids never collide with a stored old cell
        assertThat(ids.minOrNull()!!).isAtLeast(AppIcons.FIRST)
        assertThat(AppIcons.FIRST).isGreaterThan(16 * 137)
        assertThat(AppIcons.habitChoices.map { it.id }).containsNoDuplicates()
    }

    @Test fun everyIdComesBackAsItself() {
        for (icon in AppIcons.all) assertThat(AppIcons.of(icon.id)).isSameInstanceAs(icon)
    }

    @Test fun oldPixelCellsShowAsTheirLookAlike() {
        assertThat(AppIcons.of(466)).isSameInstanceAs(AppIcons.Meal) // bowl of food
        assertThat(AppIcons.of(100)).isSameInstanceAs(AppIcons.Read) // blue book
        assertThat(AppIcons.of(686)).isSameInstanceAs(AppIcons.Sleep) // "Zz"
        assertThat(AppIcons.of(9)).isSameInstanceAs(AppIcons.Transfer)
        // anything unknown is "Khác", never a crash
        assertThat(AppIcons.of(1234)).isSameInstanceAs(AppIcons.Other)
        assertThat(AppIcons.of(-1)).isSameInstanceAs(AppIcons.Other)
    }

    @Test fun seededCategoriesUseRealIcons() {
        val seeds = DefaultData.expenseCategories + DefaultData.incomeCategories
        for (seed in seeds) {
            val icon = AppIcons.of(seed.icon)
            assertThat(icon.id).isEqualTo(seed.icon)
            if (seed.name != "Khác") assertThat(icon).isNotSameInstanceAs(AppIcons.Other)
        }
    }
}
