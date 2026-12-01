package app.meowney.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import app.meowney.core.ui.ThemeSeason
import app.meowney.feature.room.CatClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** What the widget picture takes from the clock: night sky, the cat napping, the season. */
data class WidgetPhase(val night: Boolean, val asleep: Boolean, val autoSeason: ThemeSeason) {
    companion object {
        fun at(t: LocalDateTime) = WidgetPhase(CatClock.isNight(t.hour), CatClock.sleepHour(t.hour), ThemeSeason.of(t.toLocalDate()))
    }
}

/**
 * Redraws both home-screen widgets the moment their picture changes: dawn, dusk, the start and
 * end of a nap, a new season. Without it each widget kind only refreshed on its own 30-minute
 * system timer, and the two kinds turned day/night at different times.
 */
object WidgetClock {
    private const val ACTION_TICK = "app.meowney.WIDGET_TICK"

    fun phase(now: LocalDateTime = LocalDateTime.now()) = WidgetPhase.at(now)

    /** The next whole hour at which [phase] is different from now. */
    fun nextChange(now: LocalDateTime): LocalDateTime {
        val current = WidgetPhase.at(now)
        var t = now.truncatedTo(ChronoUnit.HOURS).plusHours(1)
        repeat(48) {
            if (WidgetPhase.at(t) != current) return t
            t = t.plusHours(1)
        }
        return t
    }

    /** The phase for an open widget session, re-read every half minute. */
    fun phases(): Flow<WidgetPhase> = flow {
        while (true) {
            emit(phase())
            delay(30_000)
        }
    }.distinctUntilChanged()

    private fun tickIntent(context: Context) = PendingIntent.getBroadcast(
        context, 62, Intent(context, Receiver::class.java).setAction(ACTION_TICK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /**
     * Arms the next tick. RTC does not wake a sleeping phone: if the screen is off nobody sees
     * the widget, and the tick is delivered as soon as the phone wakes.
     */
    fun schedule(context: Context, now: LocalDateTime = LocalDateTime.now()) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val at = nextChange(now).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 500
        val pi = tickIntent(context)
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
            am.setExact(AlarmManager.RTC, at, pi)
        } else {
            am.setWindow(AlarmManager.RTC, at, 10 * 60_000L, pi)
        }
    }

    /** The tick, and the clock or the phone changing under it (alarms are lost on reboot). */
    class Receiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val pending = goAsync()
            CoroutineScope(Dispatchers.Default).launch {
                try {
                    runCatching { updateWidgets(context) }
                    schedule(context)
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
