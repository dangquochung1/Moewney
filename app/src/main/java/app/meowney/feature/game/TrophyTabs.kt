package app.meowney.feature.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import app.meowney.core.data.ChallengeView
import app.meowney.core.data.QuestView
import app.meowney.core.game.AchGroup
import app.meowney.core.game.Achievement
import app.meowney.core.game.AchievementEngine
import app.meowney.core.game.Catalog
import app.meowney.core.game.ChallengeEngine
import app.meowney.core.ui.ButtonLook
import app.meowney.core.ui.LocalPixelMetrics
import app.meowney.core.ui.LocalPixelType
import app.meowney.core.ui.LocalSprites
import app.meowney.core.ui.Pal
import app.meowney.core.ui.PixelPanel
import app.meowney.core.ui.PixelProgress
import app.meowney.core.ui.PixelText
import app.meowney.core.ui.PixelTextButton
import kotlin.math.max

private val BRONZE = Color(0xFFF0A868)

/**
 * A trophy medal for a tier: 1 bronze, 2 silver, 3 gold, a round medal with a white cup; 0 = not
 * yet, a pale dashed ring with a grey cup.
 */
@Composable
fun Cup(tier: Int, box: Dp) {
    val (light, deep) = when (tier) {
        3 -> Color(0xFFFFDE6A) to Color(0xFFE3A21C)
        2 -> Color(0xFFEFF3F7) to Color(0xFFA7B4C2)
        1 -> Color(0xFFF8CB9C) to Color(0xFFC9773A)
        else -> Pal.Well to Pal.Well
    }
    Box(Modifier.size(box), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            if (tier == 0) {
                drawCircle(light, r)
                drawCircle(Pal.Line, r - 1.dp.toPx(), style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
            } else {
                drawCircle(Brush.verticalGradient(listOf(light, deep), startY = center.y - r, endY = center.y + r), r)
                drawCircle(Color.White.copy(alpha = 0.6f), r - 2.5.dp.toPx(), style = Stroke(1.5.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.35f), r * 0.32f, Offset(center.x - r * 0.38f, center.y - r * 0.42f))
            }
        }
        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(box * 0.54f), tint = if (tier == 0) Pal.InkFaint else Color.White)
    }
}

@Composable
private fun TrophyRow(a: Achievement, tier: Int, value: Long?) {
    val m = LocalPixelMetrics.current
    val type = LocalPixelType.current
    PixelPanel(Modifier.fillMaxWidth(), extraPadding = 1) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(m.unit * 2)) {
            Cup(tier, 44.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(m.unit)) {
                Row {
                    PixelText(a.name, style = type.bodyBold, color = if (tier > 0) Pal.Ink else Pal.InkSoft, modifier = Modifier.weight(1f), maxLines = 1)
                    if (tier > 0) PixelText(AchievementEngine.TIER_NAMES[tier - 1], style = type.caption, color = if (tier == 1) BRONZE else if (tier == 2) Pal.InkSoft else Pal.GoldDeep)
                }
                val next = a.tiers.getOrNull(tier)
                if (next != null) {
                    PixelText(a.text.format(next) + (value?.let { " · $it/$next" } ?: ""), style = type.caption, color = Pal.InkSoft, maxLines = 2)
                    PixelProgress(((value ?: 0).toFloat() / next).coerceIn(0f, 1f), heightPx = 4, color = Pal.Mint)
                } else {
                    PixelText(a.text.format(a.tiers.last()) + " · đủ cả 3 bậc!", style = type.caption, color = Pal.GreenDeep)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ achievements tab

/** "Thành tích": what to aim for this month on top, the trophy shelf below. */
@Composable
fun AchievementsTab(vm: GiftViewModel) {
    val view by vm.challenge.collectAsState()
    val quest by vm.quest.collectAsState()
    val have by vm.trophies.collectAsState()
    val metrics by vm.metrics.collectAsState()
    val type = LocalPixelType.current
    LaunchedEffect(Unit) {
        vm.loadChallenge()
        vm.loadMetrics()
    }
    val best = have.groupBy { it.id }.mapValues { (_, l) -> l.maxOf { it.tier } }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // one item that is always first: the list keeps its place by key, so cards arriving
        // later must not be inserted above what is on screen
        item(key = "month") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                view?.let { ChallengeCard(it, vm) }
                quest?.let { QuestCard(it, vm) }
                PixelText("Mỗi tháng một thử thách, xong thì mở rương: ${ChallengeEngine.CHEST_COINS} xu + 2 món ăn cho mèo.", style = type.caption, color = Pal.InkSoft)
            }
        }
        item(key = "shelf") {
            Column(Modifier.padding(top = 8.dp)) {
                val cups = best.values.sum()
                PixelText("TỦ CÚP · ${best.size}/${AchievementEngine.all.size} · $cups/${AchievementEngine.all.size * 3} bậc", style = type.caption, color = Pal.AccentText)
                PixelText("Bậc Đồng / Bạc / Vàng thưởng 20 / 50 / 150 xu.", style = type.caption, color = Pal.InkSoft)
            }
        }
        for (g in AchGroup.entries) {
            item(key = g.name) { PixelText(g.label.uppercase(), style = type.caption, color = Pal.InkSoft) }
            items(AchievementEngine.all.filter { it.group == g }, key = { it.id }) { a ->
                TrophyRow(a, best[a.id] ?: 0, metrics[a.metric])
            }
        }
    }
}

// ------------------------------------------------------------------ monthly challenge + season quest

@Composable
private fun ChallengeCard(v: ChallengeView, vm: GiftViewModel) {
    val m = LocalPixelMetrics.current
    val type = LocalPixelType.current
    val atlas = LocalSprites.current
    Column(verticalArrangement = Arrangement.spacedBy(m.unit * 2)) {
        PixelText("THỬ THÁCH THÁNG ${v.month.monthValue}", style = type.caption, color = Pal.AccentDeep)
        val picked = v.picked
        if (picked == null) {
            PixelText("Trẫm có 3 gợi ý, Sen chọn 1 nhé (chọn rồi không đổi được):", style = type.body, color = Pal.Ink)
            v.options.forEachIndexed { i, o ->
                PixelPanel(Modifier.fillMaxWidth().clickable { vm.pickChallenge(i) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelText(o.label, style = type.bodyBold, color = Pal.Ink, modifier = Modifier.weight(1f))
                        PixelTextButton("Chọn", onClick = { vm.pickChallenge(i) })
                    }
                }
            }
        } else {
            PixelPanel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(m.unit * 3)) {
                    Box(Modifier.size(m.unit * 24), contentAlignment = Alignment.Center) {
                        val name = if (v.claimed) "chest/chest_open" else "chest/chest"
                        val chest = atlas.getOrNull(name)
                        if (chest != null) app.meowney.feature.money.SpriteView(name, scale = m.ui, frame = if (v.claimed) chest.frames - 1 else 0)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(m.unit)) {
                        PixelText(picked.label, style = type.bodyBold, color = Pal.Ink)
                        PixelProgress(v.progress, color = if (v.done) Pal.Green else Pal.Mint)
                        PixelText(
                            when {
                                v.claimed -> "Đã mở rương. Tháng sau trẫm ra đề mới."
                                v.done -> "Xong rồi! Mở rương thôi."
                                ChallengeEngine.settledAtMonthEnd(picked.kind) -> if (v.value >= picked.target) "Đang giữ được, cuối tháng chấm." else "Tháng này đã có mượn lọ."
                                else -> "${v.value}/${picked.target}"
                            },
                            style = type.caption, color = Pal.InkSoft,
                        )
                    }
                }
            }
            if (v.done && !v.claimed) PixelTextButton("Mở rương", onClick = { vm.claimChallenge() }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun QuestCard(q: QuestView, vm: GiftViewModel) {
    val m = LocalPixelMetrics.current
    val type = LocalPixelType.current
    val reward = q.quest.rewardItem?.let { Catalog[it] }
    Column(verticalArrangement = Arrangement.spacedBy(m.unit * 2)) {
        PixelText("NHIỆM VỤ ${q.quest.season.label.uppercase()}", style = type.caption, color = Pal.AccentDeep)
        PixelPanel(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(m.unit * 3)) {
                if (reward != null) ItemIcon(reward, m.unit * 22) else app.meowney.feature.money.SpriteView("treasure/littletreasurechest", scale = m.ui, frame = 0)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(m.unit)) {
                    PixelText(q.quest.label, style = type.bodyBold, color = Pal.Ink)
                    PixelProgress((q.value.toFloat() / q.quest.target).coerceIn(0f, 1f), color = if (q.done) Pal.Green else Pal.Mint)
                    PixelText(
                        if (q.claimed) "Đã nhận thưởng." else "${minOf(q.value, q.quest.target)}/${q.quest.target} · thưởng: ${reward?.name ?: "${app.meowney.core.game.SeasonEngine.QUEST_COINS} xu + 2 món ăn"}",
                        style = type.caption, color = Pal.InkSoft,
                    )
                }
            }
        }
        if (q.done && !q.claimed) PixelTextButton("Nhận thưởng", onClick = { vm.claimQuest() }, look = ButtonLook.Primary, modifier = Modifier.fillMaxWidth())
    }
}
