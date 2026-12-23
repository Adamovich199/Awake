package app.dayglass.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.widget.RemoteViews
import app.dayglass.DayglassApplication
import app.dayglass.MainActivity
import app.dayglass.R
import app.dayglass.data.model.DailyReport
import app.dayglass.data.model.Formatters
import app.dayglass.data.model.WidgetSnapshot
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Crisp native home screen widget rendering the signature Dayglass ring onto a Bitmap
 * so it matches the in-app obsidian & amber aesthetic cleanly on every Android launcher.
 */
class DayglassWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val app = context.applicationContext as? DayglassApplication ?: return
        val snapshot = app.preferencesStore.loadWidgetSnapshot()
        appWidgetIds.forEach { widgetId ->
            updateSingleWidget(context, appWidgetManager, widgetId, snapshot)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context, report: DailyReport) {
            val app = context.applicationContext as? DayglassApplication ?: return
            val snapshot = WidgetSnapshot(
                totalMinutes = report.totalMinutes,
                goalMinutes = report.dailyGoalMinutes,
                focusScore = report.focusScore,
                archetypeLabel = report.archetype.displayLabel,
                archetypeAccentHex = report.archetype.accentHex,
                streakDays = report.streakDaysUnderGoal,
                topAppName = report.topApps.firstOrNull()?.appName,
                updatedLabel = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"))
            )
            app.preferencesStore.saveWidgetSnapshot(snapshot)

            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, DayglassWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { widgetId ->
                updateSingleWidget(context, manager, widgetId, snapshot)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            snapshot: WidgetSnapshot?
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_dayglass)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            if (snapshot != null) {
                val accent = snapshot.archetypeAccentHex.toInt()
                views.setTextViewText(R.id.widget_total, Formatters.formatMinutes(snapshot.totalMinutes))
                views.setTextViewText(R.id.widget_archetype, snapshot.archetypeLabel)
                views.setTextColor(R.id.widget_archetype, accent)
                views.setTextViewText(
                    R.id.widget_meta,
                    "Score ${snapshot.focusScore} · ${snapshot.streakDays}d streak"
                )
                views.setImageViewBitmap(
                    R.id.widget_ring_image,
                    drawRingBitmap(
                        totalMinutes = snapshot.totalMinutes,
                        goalMinutes = snapshot.goalMinutes,
                        accentColor = accent
                    )
                )
            } else {
                views.setTextViewText(R.id.widget_total, "—")
                views.setTextViewText(R.id.widget_archetype, "Tap to sync")
                views.setTextViewText(R.id.widget_meta, "Dayglass ready")
                views.setImageViewBitmap(
                    R.id.widget_ring_image,
                    drawRingBitmap(0, 240, 0xFFF5A65B.toInt())
                )
            }

            manager.updateAppWidget(widgetId, views)
        }

        private fun drawRingBitmap(
            totalMinutes: Int,
            goalMinutes: Int,
            accentColor: Int
        ): Bitmap {
            val sizePx = 220
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val stroke = 20f
            val inset = stroke / 2f + 10f
            val rect = RectF(inset, inset, sizePx - inset, sizePx - inset)

            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
                color = Color.parseColor("#232733")
            }
            canvas.drawArc(rect, 135f, 270f, false, trackPaint)

            val safeGoal = goalMinutes.coerceAtLeast(1)
            val fraction = (totalMinutes.toFloat() / safeGoal.toFloat()).coerceIn(0.02f, 1f)
            val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
                color = if (totalMinutes > safeGoal) Color.parseColor("#F06A78") else accentColor
            }
            canvas.drawArc(rect, 135f, 270f * fraction, false, progressPaint)

            val pctText = "${((totalMinutes.toFloat() / safeGoal.toFloat()) * 100f).toInt().coerceAtMost(999)}%"
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F4F2EE")
                textSize = 42f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            val textY = (sizePx / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
            canvas.drawText(pctText, sizePx / 2f, textY, textPaint)

            return bitmap
        }
    }
}
