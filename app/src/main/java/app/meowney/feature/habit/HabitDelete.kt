package app.meowney.feature.habit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationManagerCompat
import app.meowney.AppContainer
import app.meowney.core.db.HabitEntity
import app.meowney.core.notify.HabitReminder
import app.meowney.core.notify.PomodoroTimer
import app.meowney.core.ui.ButtonLook
import app.meowney.core.ui.LocalPixelMetrics
import app.meowney.core.ui.LocalPixelType
import app.meowney.core.ui.Pal
import app.meowney.core.ui.PixelDialog
import app.meowney.core.ui.PixelText
import app.meowney.core.ui.PixelTextButton

/** A delete waiting for Sen's yes; [challenge]: this month's challenge is about the habit. */
data class DeleteAsk(val id: Long, val name: String, val challenge: Boolean)

suspend fun askDelete(c: AppContainer, h: HabitEntity) = DeleteAsk(h.id, h.name, runCatching { c.game.usesHabit(h.id) }.getOrDefault(false))

/**
 * Deletes a habit for good and lets go of everything still pointing at it: its reminder
 * notification, a running Pomodoro that counts minutes for it, this month's challenge.
 * Coins already earned and money already moved stay.
 */
suspend fun deleteHabit(c: AppContainer, id: Long) {
    c.habits.delete(id)
    NotificationManagerCompat.from(c.context).cancel(HabitReminder.notificationId(id))
    HabitReminder.schedule(c.context)
    PomodoroTimer.forgetHabit(c.context, id)
    runCatching { c.game.forgetHabit(id) }
}

/** "Xoá hẳn …?" saying what goes and what stays. */
@Composable
fun DeleteHabitDialog(ask: DeleteAsk, onDismiss: () -> Unit, onDelete: () -> Unit) {
    val m = LocalPixelMetrics.current
    val type = LocalPixelType.current
    PixelDialog(onDismiss = onDismiss) {
        PixelText("Xoá hẳn \"${ask.name}\"?", style = type.title, color = Pal.Ink)
        PixelText(
            "Lịch sử các ngày mất luôn, xu đã nhận vẫn giữ." + if (ask.challenge) " Thử thách tháng này sẽ được chọn lại." else "",
            style = type.body, color = Pal.InkSoft,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(m.unit * 2)) {
            PixelTextButton("Thôi", onClick = onDismiss, look = ButtonLook.Plain, modifier = Modifier.weight(1f))
            PixelTextButton("Xoá hẳn", onClick = onDelete, look = ButtonLook.Danger, modifier = Modifier.weight(1f))
        }
    }
}
