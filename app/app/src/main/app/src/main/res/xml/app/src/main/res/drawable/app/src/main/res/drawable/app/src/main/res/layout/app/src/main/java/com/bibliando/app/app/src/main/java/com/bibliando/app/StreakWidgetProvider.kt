package com.bibliando.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StreakWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS = "bibliando_prefs"
        private const val KEY_STREAK = "streak_count"
        private const val KEY_READ_DATES = "read_dates"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, StreakWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val streak = prefs.getInt(KEY_STREAK, 0)
            val readDates = prefs.getStringSet(KEY_READ_DATES, emptySet()) ?: emptySet()

            val views = RemoteViews(context.packageName, R.layout.widget_streak)
            val labelDias = if (streak == 1) "dia" else "dias"
            views.setTextViewText(R.id.tv_streak_count, "🔥 $streak $labelDias")
            views.setTextViewText(
                R.id.tv_streak_subtitle,
                if (streak > 0) "Até a próxima!" else "Leia hoje para começar!"
            )

            val dayIds = listOf(
                R.id.tv_day_1, R.id.tv_day_2, R.id.tv_day_3, R.id.tv_day_4, R.id.tv_day_5
            )
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -4)

            for (i in 0 until 5) {
                val dateKey = fmt.format(cal.time)
                val letter = when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.SUNDAY -> "D"
                    Calendar.MONDAY -> "S"
                    Calendar.TUESDAY -> "T"
                    Calendar.WEDNESDAY -> "Q"
                    Calendar.THURSDAY -> "Q"
                    Calendar.FRIDAY -> "S"
                    else -> "S"
                }
                val text = if (readDates.contains(dateKey)) "✓" else letter
                views.setTextViewText(dayIds[i], text)
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
