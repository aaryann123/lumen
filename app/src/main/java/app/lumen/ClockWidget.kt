package app.lumen

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.RemoteViews
import java.util.Calendar

/** The whole clock, one quiet line: "3:44 · saturday". */
fun clockLine(now: Calendar): String = "%d:%02d · %s".format(
    now.get(Calendar.HOUR).let { if (it == 0) 12 else it },
    now.get(Calendar.MINUTE),
    now.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, java.util.Locale.ENGLISH)!!.lowercase(),
)

class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) = render(ctx)
    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, options: android.os.Bundle) = render(ctx)

    override fun onReceive(ctx: Context, intent: Intent) {
        super.onReceive(ctx, intent)
        // An app update cancels our alarms and isn't always followed by an APPWIDGET_UPDATE, so restart the ticking here.
        if (intent.action == TICK || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) render(ctx)
    }

    companion object {
        private const val TICK = "app.lumen.TICK"

        fun render(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, ClockWidget::class.java))
            if (ids.isEmpty()) return
            val now = Calendar.getInstance()
            val art = draw(ctx, clockLine(now))
            for (id in ids) mgr.updateAppWidget(id, RemoteViews(ctx.packageName, R.layout.clock_widget).apply {
                setImageViewBitmap(R.id.clock, inSlot(ctx, id, art, bottom = true))
                setContentDescription(R.id.clock, android.text.format.DateFormat.getTimeFormat(ctx).format(now.time))
            })
            // Next minute. RTC (not _WAKEUP): while the screen is off it waits and fires as soon as the phone wakes,
            // so the lock screen is right the moment you look and the phone is never woken just for this.
            val next = (now.clone() as Calendar).apply { add(Calendar.MINUTE, 1); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
            val tick = PendingIntent.getBroadcast(ctx, 1, Intent(ctx, ClockWidget::class.java).setAction(TICK), PendingIntent.FLAG_IMMUTABLE)
            ctx.getSystemService(AlarmManager::class.java).setExact(AlarmManager.RTC, next.timeInMillis, tick)
        }

        // Regular, not Light: thin white strokes vanished on the light lock wallpapers.
        private fun draw(ctx: Context, line: String): Bitmap {
            val d = ctx.resources.displayMetrics.density
            val ink = ink(ctx, R.font.montserrat_regular, 16f, 0.02f)
            val pad = PAD * d
            val base = pad - ink.ascent()
            val bmp = Bitmap.createBitmap((ink.measureText(line) + pad * 2).toInt(), (base + ink.descent() + pad).toInt(), Bitmap.Config.ARGB_8888)
            Canvas(bmp).apply {
                drawText(line, pad, base, shadeOf(ink, d)) // the dark cloud first, then the white text
                drawText(line, pad, base, ink)
            }
            return bmp
        }
    }
}
