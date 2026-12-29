package com.bibliando.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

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
        private const val PREFS_NAME = "bibliando_prefs"
        private const val KEY_STREAK = "streak_days"
        private const val KEY_READ_TODAY = "read_today_epoch_day"
        private const val KEY_TOTAL_CHAPTERS = "total_chapters_read"

        fun recordReading(context: Context, currentEpochDay: Long, totalChapters: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val lastDay = prefs.getLong(KEY_READ_TODAY, -1L)
            val currentStreak = prefs.getInt(KEY_STREAK, 0)

            val nextStreak = when (lastDay) {
                currentEpochDay -> currentStreak.coerceAtLeast(1)
                currentEpochDay - 1L -> currentStreak + 1
                else -> 1
            }

            prefs.edit()
                .putInt(KEY_STREAK, nextStreak)
                .putLong(KEY_READ_TODAY, currentEpochDay)
                .putInt(KEY_TOTAL_CHAPTERS, totalChapters)
                .apply()

            refreshAllWidgets(context)
        }

        fun getStreakDays(context: Context): Int {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_STREAK, 0)
        }

        fun getLastReadEpochDay(context: Context): Long {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_READ_TODAY, -1L)
        }

        fun getTotalChaptersRead(context: Context): Int {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_TOTAL_CHAPTERS, 0)
        }

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, StreakWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateWidget(context, manager, id)
                }
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val streak = prefs.getInt(KEY_STREAK, 0)
            val totalChapters = prefs.getInt(KEY_TOTAL_CHAPTERS, 0)

            val views = RemoteViews(context.packageName, R.layout.widget_streak)
            val dayLabel = if (streak == 1) "1 dia" else "$streak dias"
            views.setTextViewText(R.id.widget_streak_count, dayLabel)
            views.setTextViewText(
                R.id.widget_status,
                "Capítulos validados: $totalChapters"
            )

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
