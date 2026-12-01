package app.meowney.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EmojiFoodBeverage
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NoDrinks
import androidx.compose.material.icons.rounded.NoFood
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhonelinkErase
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SmokeFree
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Soft pairs for icon tiles: a pastel [tint] behind, a deeper [ink] for the icon. */
enum class IconHue(val tint: Color, val ink: Color) {
    SKY(Color(0xFFE2F0FB), Color(0xFF3D86C6)),
    MINT(Color(0xFFE3F5E8), Color(0xFF3E9A5E)),
    PINK(Color(0xFFFCE7EF), Color(0xFFD6537F)),
    LILAC(Color(0xFFEEE8F8), Color(0xFF8462C2)),
    PEACH(Color(0xFFFDEBDD), Color(0xFFD9783A)),
    LEMON(Color(0xFFFFF5D1), Color(0xFFB58A00)),
    TEAL(Color(0xFFDFF4F2), Color(0xFF2E9488)),
    CORAL(Color(0xFFFDE5E1), Color(0xFFD65A45)),
    SAND(Color(0xFFF2EDE4), Color(0xFF8C7454)),
}

/** A modern icon a habit or a category can wear. [id] is what the database keeps. */
class AppIcon(val id: Int, val vector: ImageVector, val hue: IconHue, val label: String)

/**
 * Every icon habits and categories use. Ids start at [FIRST] so they never meet the old
 * raven16 cells (0–2191) already saved in the database: those still show, through [LEGACY],
 * as the closest modern icon, and saving a habit stores the new id. No migration needed.
 */
object AppIcons {
    const val FIRST = 10_000

    private fun i(id: Int, v: ImageVector, hue: IconHue, label: String) = AppIcon(id, v, hue, label)

    // health
    val Water = i(10_001, Icons.Rounded.WaterDrop, IconHue.SKY, "Uống nước")
    val Sleep = i(10_002, Icons.Rounded.Bedtime, IconHue.LILAC, "Ngủ sớm")
    val Meditate = i(10_003, Icons.Rounded.SelfImprovement, IconHue.TEAL, "Thiền")
    val Gym = i(10_004, Icons.Rounded.FitnessCenter, IconHue.CORAL, "Tập gym")
    val Run = i(10_005, Icons.AutoMirrored.Rounded.DirectionsRun, IconHue.PEACH, "Chạy bộ")
    val Walk = i(10_006, Icons.AutoMirrored.Rounded.DirectionsWalk, IconHue.MINT, "Đi bộ")
    val Bike = i(10_007, Icons.AutoMirrored.Rounded.DirectionsBike, IconHue.SKY, "Đạp xe")
    val Swim = i(10_008, Icons.Rounded.Pool, IconHue.SKY, "Bơi")
    val SelfCare = i(10_009, Icons.Rounded.Spa, IconHue.PINK, "Chăm sóc bản thân")
    val Pill = i(10_010, Icons.Rounded.Medication, IconHue.CORAL, "Uống thuốc")
    val NoSmoke = i(10_011, Icons.Rounded.SmokeFree, IconHue.SAND, "Bỏ thuốc lá")
    val NoDrink = i(10_012, Icons.Rounded.NoDrinks, IconHue.SAND, "Bỏ rượu bia")
    val Greens = i(10_013, Icons.Rounded.Eco, IconHue.MINT, "Ăn rau")
    val Meal = i(10_014, Icons.Rounded.Restaurant, IconHue.PEACH, "Ăn uống")

    // learning
    val Read = i(10_020, Icons.AutoMirrored.Rounded.MenuBook, IconHue.LILAC, "Đọc sách")
    val Study = i(10_021, Icons.Rounded.School, IconHue.SKY, "Học bài")
    val Write = i(10_022, Icons.Rounded.Edit, IconHue.PEACH, "Viết")
    val Language = i(10_023, Icons.Rounded.Translate, IconHue.TEAL, "Ngoại ngữ")
    val CodeIcon = i(10_024, Icons.Rounded.Code, IconHue.LILAC, "Lập trình")
    val Idea = i(10_025, Icons.Rounded.Lightbulb, IconHue.LEMON, "Ý tưởng")
    val Music = i(10_026, Icons.Rounded.MusicNote, IconHue.PINK, "Nhạc cụ")
    val Draw = i(10_027, Icons.Rounded.Brush, IconHue.CORAL, "Vẽ")

    // home
    val Clean = i(10_030, Icons.Rounded.CleaningServices, IconHue.TEAL, "Dọn dẹp")
    val Laundry = i(10_031, Icons.Rounded.LocalLaundryService, IconHue.SKY, "Giặt đồ")
    val Cook = i(10_032, Icons.Rounded.SoupKitchen, IconHue.PEACH, "Nấu ăn")
    val Plants = i(10_033, Icons.Rounded.Yard, IconHue.MINT, "Tưới cây")
    val Pet = i(10_034, Icons.Rounded.Pets, IconHue.SAND, "Chăm thú cưng")

    // money
    val Save = i(10_040, Icons.Rounded.Savings, IconHue.PINK, "Tiết kiệm")
    val Pay = i(10_041, Icons.Rounded.Payments, IconHue.MINT, "Tiền")
    val Cart = i(10_042, Icons.Rounded.ShoppingCart, IconHue.PEACH, "Mua sắm")
    val NoSnack = i(10_043, Icons.Rounded.NoFood, IconHue.SAND, "Bớt ăn vặt")

    // mind and heart
    val Love = i(10_050, Icons.Rounded.Favorite, IconHue.PINK, "Yêu thương")
    val Smile = i(10_051, Icons.Rounded.Mood, IconHue.LEMON, "Vui vẻ")
    val Think = i(10_052, Icons.Rounded.Psychology, IconHue.LILAC, "Suy ngẫm")
    val Listen = i(10_053, Icons.Rounded.Headphones, IconHue.SKY, "Nghe podcast")
    val LessPhone = i(10_054, Icons.Rounded.PhonelinkErase, IconHue.CORAL, "Bớt điện thoại")
    val Kind = i(10_055, Icons.Rounded.VolunteerActivism, IconHue.PINK, "Giúp người")

    // the day
    val WakeUp = i(10_060, Icons.Rounded.Alarm, IconHue.LEMON, "Dậy sớm")
    val Morning = i(10_061, Icons.Rounded.WbSunny, IconHue.LEMON, "Buổi sáng")
    val Goal = i(10_062, Icons.Rounded.Star, IconHue.LEMON, "Mục tiêu")
    val Done = i(10_063, Icons.Rounded.Check, IconHue.MINT, "Việc nhỏ")
    val Trophy = i(10_064, Icons.Rounded.EmojiEvents, IconHue.LEMON, "Thử thách")

    // money categories
    val Coffee = i(10_101, Icons.Rounded.LocalCafe, IconHue.SAND, "Cà phê")
    val Ride = i(10_102, Icons.Rounded.TwoWheeler, IconHue.SKY, "Đi lại")
    val House = i(10_103, Icons.Rounded.Home, IconHue.TEAL, "Nhà & hoá đơn")
    val Shopping = i(10_104, Icons.Rounded.ShoppingBag, IconHue.PINK, "Mua sắm")
    val Fun = i(10_105, Icons.Rounded.Celebration, IconHue.LILAC, "Giải trí")
    val Health = i(10_106, Icons.Rounded.MedicalServices, IconHue.CORAL, "Sức khoẻ")
    val Gift = i(10_107, Icons.Rounded.Redeem, IconHue.PINK, "Quà")
    val Invest = i(10_108, Icons.AutoMirrored.Rounded.TrendingUp, IconHue.MINT, "Đầu tư")
    val Other = i(10_109, Icons.Rounded.Category, IconHue.SAND, "Khác")
    val SideJob = i(10_110, Icons.Rounded.Handyman, IconHue.PEACH, "Làm thêm")
    val GiftIn = i(10_111, Icons.Rounded.CardGiftcard, IconHue.PINK, "Được cho")
    val Sold = i(10_112, Icons.Rounded.Sell, IconHue.TEAL, "Bán đồ")
    val Tea = i(10_113, Icons.Rounded.EmojiFoodBeverage, IconHue.SAND, "Trà")
    val Snack = i(10_114, Icons.Rounded.BakeryDining, IconHue.PEACH, "Ăn vặt")
    val FastFood = i(10_115, Icons.Rounded.LocalPizza, IconHue.CORAL, "Đồ ăn nhanh")
    val Hike = i(10_117, Icons.Rounded.Landscape, IconHue.TEAL, "Leo núi")

    /** A move between wallets or jars (not a category). */
    val Transfer = i(10_120, Icons.Rounded.SwapHoriz, IconHue.SKY, "Chuyển")

    /** What a new habit can pick, in groups that read well as a grid. */
    val habitChoices: List<AppIcon> = listOf(
        Water, Sleep, WakeUp, Meditate, Gym, Run, Walk, Bike, Swim, SelfCare, Pill, Greens,
        Read, Study, Write, Language, CodeIcon, Idea, Music, Draw, Listen, Think, Smile, Love,
        Clean, Laundry, Cook, Plants, Pet, Kind, Save, Cart, NoSnack, NoSmoke, NoDrink, LessPhone,
        Morning, Goal, Done, Hike, Trophy, Tea,
    )

    val all: List<AppIcon> = (
        habitChoices + listOf(Meal, Pay, Coffee, Ride, House, Shopping, Fun, Health, Gift, Invest, Other, SideJob, GiftIn, Sold, Snack, FastFood, Transfer)
        ).distinctBy { it.id }

    private val byId: Map<Int, AppIcon> = all.associateBy { it.id }

    /** Old raven16 cells (habits and seeded categories before the modern icons) to their closest icon. */
    private val LEGACY: Map<Int, AppIcon> = mapOf(
        // habits
        656 to Gym, 657 to Run, 100 to Read, 96 to Study, 6 to Write, 528 to Coffee, 529 to Tea,
        686 to Sleep, 658 to Love, 280 to Pill, 432 to Greens, 440 to Greens, 159 to Save, 503 to NoDrink,
        527 to Snack, 539 to FastFood, 11 to Goal, 665 to Meditate, 667 to SelfCare, 660 to Kind, 1 to SideJob,
        292 to Idea, 290 to Hike, 12 to Other,
        // categories
        466 to Meal, 890 to Ride, 15 to House, 157 to Shopping, 946 to Fun, 279 to Health, 5 to Gift,
        674 to Kind, 170 to Pay, 27 to Trophy, 126 to SideJob, 24 to Sold, 9 to Transfer,
    )

    /** The icon for a stored id: a modern one, an old raven cell's look-alike, or "Khác". */
    fun of(id: Int): AppIcon = byId[id] ?: LEGACY[id] ?: Other
}

/**
 * An icon in a soft round tile, the way habits, categories and money rows show what they are
 * about. [selected] rings it in the season's accent.
 */
@Composable
fun AppIconBadge(id: Int, modifier: Modifier = Modifier, size: Dp = 40.dp, selected: Boolean = false) {
    val icon = AppIcons.of(id)
    Box(
        modifier
            .size(size)
            .background(icon.hue.tint, CircleShape)
            .then(if (selected) Modifier.border(2.dp, Pal.Accent, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon.vector, contentDescription = icon.label, modifier = Modifier.size(size * 0.55f), tint = icon.hue.ink)
    }
}

/** A gold coin drawn smooth: a darker rim, a bright face with a shine and a little paw print. */
@Composable
fun CoinBadge(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val rim = Color(0xFFC89A2C)
        drawCircle(rim, r)
        drawCircle(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFFFE27E), Color(0xFFF2C14E)), startY = center.y - r, endY = center.y + r), r * 0.8f)
        // the paw: one pad and three toes
        drawOval(rim, Offset(center.x - r * 0.27f, center.y - r * 0.02f), Size(r * 0.54f, r * 0.4f))
        for ((dx, dy) in listOf(-0.3f to -0.28f, 0f to -0.4f, 0.3f to -0.28f)) {
            drawCircle(rim, r * 0.12f, Offset(center.x + dx * r, center.y + dy * r))
        }
        drawCircle(Color.White.copy(alpha = 0.6f), r * 0.14f, Offset(center.x - r * 0.42f, center.y - r * 0.4f))
    }
}

/** The gold star in front of an important to-do. */
@Composable
fun StarMark(size: Dp = 16.dp) {
    Icon(Icons.Rounded.Star, contentDescription = "Quan trọng", modifier = Modifier.size(size), tint = Pal.Gold)
}
