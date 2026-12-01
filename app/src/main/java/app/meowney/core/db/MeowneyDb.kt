package app.meowney.core.db

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import app.meowney.core.money.JarCode

@Database(
    entities = [
        WalletEntity::class, JarEntity::class, CategoryEntity::class, TxnEntity::class,
        JarEntryEntity::class, CoinEntryEntity::class, QuickTemplateEntity::class,
        GoalEntity::class, GoalEntryEntity::class, DebtEntity::class, RecurringEntity::class,
        DayStatEntity::class, MonthReportEntity::class,
        HabitEntity::class, HabitLogEntity::class, FocusSessionEntity::class,
        CalLabelEntity::class, EventEntity::class, TodoEntity::class, TodoStepEntity::class,
        NoteEntity::class, NoteBlockEntity::class, NoteTagEntity::class, NoteTagRef::class,
        OwnedItemEntity::class, PetEntity::class, EquipEntity::class, RealRewardEntity::class, VoucherEntity::class,
        AchievementEntity::class, ChallengeEntity::class, GameLogEntity::class,
        WeekGoalEntity::class,
    ],
    version = 7,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4), AutoMigration(from = 4, to = 5), AutoMigration(from = 5, to = 6), AutoMigration(from = 6, to = 7)],
)
abstract class MeowneyDb : RoomDatabase() {
    abstract fun money(): MoneyDao
    abstract fun plans(): PlanDao
    abstract fun reports(): ReportDao
    abstract fun habits(): HabitDao
    abstract fun calendar(): CalendarDao
    abstract fun notes(): NoteDao
    abstract fun game(): GameDao

    companion object {
        const val FILE = "meowney.db"
        const val SCHEMA_VERSION = 7

        fun open(context: Context): MeowneyDb =
            Room.databaseBuilder(context.applicationContext, MeowneyDb::class.java, FILE).build()
    }
}

/** What a fresh install starts with. */
object DefaultData {
    data class JarSeed(val code: JarCode, val name: String, val percent: Int)

    val jars = listOf(
        JarSeed(JarCode.NEC, "Thiết yếu", 55),
        JarSeed(JarCode.FFA, "Tự do tài chính", 10),
        JarSeed(JarCode.LTSS, "Tiết kiệm dài hạn", 10),
        JarSeed(JarCode.EDU, "Giáo dục", 10),
        JarSeed(JarCode.PLAY, "Hưởng thụ", 10),
        JarSeed(JarCode.GIVE, "Cho đi", 5),
        JarSeed(JarCode.UNALLOC, "Chưa phân bổ", 0),
    )

    /** name, icon id (AppIcons), jar it is paid from */
    data class CategorySeed(val name: String, val icon: Int, val jar: JarCode?)

    val expenseCategories = listOf(
        CategorySeed("Ăn uống", SeedIcons.FOOD, JarCode.NEC),
        CategorySeed("Cà phê", SeedIcons.DRINK, JarCode.PLAY),
        CategorySeed("Đi lại", SeedIcons.TRAVEL, JarCode.NEC),
        CategorySeed("Nhà & hoá đơn", SeedIcons.HOME, JarCode.NEC),
        CategorySeed("Mua sắm", SeedIcons.SHOP, JarCode.PLAY),
        CategorySeed("Giải trí", SeedIcons.FUN, JarCode.PLAY),
        CategorySeed("Sức khoẻ", SeedIcons.HEALTH, JarCode.NEC),
        CategorySeed("Học tập", SeedIcons.STUDY, JarCode.EDU),
        CategorySeed("Quà & hiếu hỷ", SeedIcons.GIFT, JarCode.GIVE),
        CategorySeed("Từ thiện", SeedIcons.CHARITY, JarCode.GIVE),
        CategorySeed("Đầu tư", SeedIcons.INVEST, JarCode.FFA),
        CategorySeed("Khác", SeedIcons.OTHER, JarCode.NEC),
    )

    val incomeCategories = listOf(
        CategorySeed("Lương", SeedIcons.SALARY, null),
        CategorySeed("Thưởng", SeedIcons.BONUS, null),
        CategorySeed("Làm thêm", SeedIcons.SIDE_JOB, null),
        CategorySeed("Được cho", SeedIcons.GIFT_IN, null),
        CategorySeed("Bán đồ", SeedIcons.SELL, null),
        CategorySeed("Khác", SeedIcons.OTHER, null),
    )
}

/**
 * Icons of the seeded categories: ids of [app.meowney.core.ui.AppIcons] (kept as numbers here
 * so the database code does not reach into the UI). Older installs stored raven16 cells; those
 * still show through AppIcons' look-alike table.
 */
object SeedIcons {
    const val FOOD = 10_014     // Restaurant
    const val DRINK = 10_101    // LocalCafe
    const val TRAVEL = 10_102   // TwoWheeler
    const val HOME = 10_103     // Home
    const val SHOP = 10_104     // ShoppingBag
    const val FUN = 10_105      // Celebration
    const val HEALTH = 10_106   // MedicalServices
    const val STUDY = 10_021    // School
    const val GIFT = 10_107     // Redeem
    const val CHARITY = 10_055  // VolunteerActivism
    const val INVEST = 10_108   // TrendingUp
    const val OTHER = 10_109    // Category
    const val SALARY = 10_041   // Payments
    const val BONUS = 10_064    // EmojiEvents
    const val SIDE_JOB = 10_110 // Handyman
    const val GIFT_IN = 10_111  // CardGiftcard
    const val SELL = 10_112     // Sell
}
