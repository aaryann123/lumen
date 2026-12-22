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
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.widget.RemoteViews
import androidx.core.content.res.ResourcesCompat
import java.util.Calendar

/** What the pill says: the time, then the day and date, "3:44" and "Tue 22". */
fun clockParts(now: Calendar): Pair<String, String> = "%d:%02d".format(
    now.get(Calendar.HOUR).let { if (it == 0) 12 else it },
    now.get(Calendar.MINUTE),
) to "%s %d".format(
    now.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, java.util.Locale.ENGLISH),
    now.get(Calendar.DAY_OF_MONTH),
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
            for (id in ids) mgr.updateAppWidget(id, RemoteViews(ctx.packageName, R.layout.clock_widget).apply {
                setImageViewBitmap(R.id.clock, draw(ctx, mgr, id, clockParts(now)))
                setContentDescription(R.id.clock, android.text.format.DateFormat.getTimeFormat(ctx).format(now.time))
            })
            // Next minute. RTC (not _WAKEUP): while the screen is off it waits and fires as soon as the phone wakes,
            // so the lock screen is right the moment you look and the phone is never woken just for this.
            val next = (now.clone() as Calendar).apply { add(Calendar.MINUTE, 1); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
            val tick = PendingIntent.getBroadcast(ctx, 1, Intent(ctx, ClockWidget::class.java).setAction(TICK), PendingIntent.FLAG_IMMUTABLE)
            ctx.getSystemService(AlarmManager::class.java).setExact(AlarmManager.RTC, next.timeInMillis, tick)
        }

        /**
         * A small see-through capsule in the middle of widget [id]'s slot, in a bitmap exactly that size so it shows 1:1.
         * A widget can't blur what is behind it, so the glass is a tint with a light rim. The tint is as thin as it can be
         * with white words still readable on the white wallpapers.
         */
        private fun draw(ctx: Context, mgr: AppWidgetManager, id: Int, parts: Pair<String, String>): Bitmap {
            val d = ctx.resources.displayMetrics.density
            fun ink(font: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = ResourcesCompat.getFont(ctx, font)
                textSize = 15 * d
                color = Color.WHITE
                setShadowLayer(2 * d, 0f, 0.5f * d, 0x66000000)
            }
            val (time, date) = parts
            val bold = ink(R.font.montserrat_medium)
            val thin = ink(R.font.montserrat_regular)
            val gap = 8 * d
            val textW = bold.measureText(time) + gap + thin.measureText(date)
            val pillW = textW + 32 * d
            val pillH = 34 * d
            val o = mgr.getAppWidgetOptions(id)
            val w = maxOf(o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) * d, pillW + 4 * d)
            val h = maxOf(o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT) * d, pillH + 4 * d)
            val pill = RectF((w - pillW) / 2, (h - pillH) / 2, (w + pillW) / 2, (h + pillH) / 2)
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, pill.top, 0f, pill.bottom, 0x7A3A3A42, 0x8F1E1E24.toInt(), Shader.TileMode.CLAMP)
            }
            val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.8f * d
                shader = LinearGradient(0f, pill.top, 0f, pill.bottom, 0xB3FFFFFF.toInt(), 0x40FFFFFF, Shader.TileMode.CLAMP)
            }
            val base = pill.centerY() - (bold.fontMetrics.ascent + bold.fontMetrics.descent) / 2
            val bmp = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
            Canvas(bmp).apply {
                drawRoundRect(pill, pillH / 2, pillH / 2, fill)
                drawRoundRect(pill, pillH / 2, pillH / 2, rim)
                drawText(time, pill.left + 16 * d, base, bold)
                drawText(date, pill.left + 16 * d + bold.measureText(time) + gap, base, thin)
            }
            return bmp
        }
    }
}
