package com.bibliando.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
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
        private const val PREFS_NAME = "bibliando_readings_prefs"
        private const val KEY_READ_DAYS = "read_days"
        private const val KEY_STREAK_COUNT = "streak_count"
        private const val KEY_LAST_READ_EPOCH = "last_read_epoch_day"
        private const val KEY_TOTAL_CHAPTERS = "total_chapters"

        private val labelIds = intArrayOf(
            R.id.day_label_0, R.id.day_label_1, R.id.day_label_2,
            R.id.day_label_3, R.id.day_label_4, R.id.day_label_5, R.id.day_label_6
        )

        private val checkIds = intArrayOf(
            R.id.day_check_0, R.id.day_check_1, R.id.day_check_2,
            R.id.day_check_3, R.id.day_check_4, R.id.day_check_5, R.id.day_check_6
        )

        fun recordReading(context: Context, epochDay: Long, totalChapters: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val days = prefs.getStringSet(KEY_READ_DAYS, emptySet())
                ?.mapNotNull { it.toLongOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()

            days.add(epochDay)
            val streak = calculateStreak(days, LocalDate.now().toEpochDay())

            prefs.edit()
                .putStringSet(KEY_READ_DAYS, days.map { it.toString() }.toSet())
                .putLong(KEY_LAST_READ_EPOCH, epochDay)
                .putInt(KEY_STREAK_COUNT, streak)
                .putInt(KEY_TOTAL_CHAPTERS, totalChapters)
                .apply()

            refreshAll(context)
        }

        fun getStreakDays(context: Context): Int {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val days = prefs.getStringSet(KEY_READ_DAYS, emptySet())
                ?.mapNotNull { it.toLongOrNull() }
                ?.toSet()
                ?: emptySet()

            val todayEpoch = LocalDate.now().toEpochDay()
            return if (days.isNotEmpty()) {
                calculateStreak(days, todayEpoch)
            } else {
                prefs.getInt(KEY_STREAK_COUNT, 0)
            }
        }

        fun getLastReadEpochDay(context: Context): Long {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getLong(KEY_LAST_READ_EPOCH, Long.MIN_VALUE)
            if (saved != Long.MIN_VALUE) return saved

            val days = prefs.getStringSet(KEY_READ_DAYS, emptySet())
                ?.mapNotNull { it.toLongOrNull() }
                ?: emptyList()
            return days.maxOrNull() ?: Long.MIN_VALUE
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedDays: Set<Long> = prefs.getStringSet(KEY_READ_DAYS, emptySet())
                ?.mapNotNull { it.toLongOrNull() }
                ?.toSet()
                ?: emptySet()

            val zone = ZoneId.systemDefault()
            val today = Instant.now().atZone(zone).toLocalDate()
            val todayEpoch = today.toEpochDay()

            val streakCount = if (savedDays.isNotEmpty()) {
                calculateStreak(savedDays, todayEpoch)
            } else {
                prefs.getInt(KEY_STREAK_COUNT, 0)
            }

            val views = RemoteViews(context.packageName, R.layout.widget_streak)
            views.setTextViewText(R.id.tv_streak_count, "$streakCount dias")
            views.setTextViewText(
                R.id.tv_widget_subtitle,
                if (savedDays.contains(todayEpoch)) "Leitura de hoje validada!" else "Até a próxima leitura!"
            )

            val ptLocale = Locale("pt", "BR")
            for (i in 0 until 7) {
                val date = today.minusDays((6 - i).toLong())
                val initial = date.dayOfWeek
                    .getDisplayName(TextStyle.NARROW, ptLocale)
                    .uppercase(ptLocale)
                val done = savedDays.contains(date.toEpochDay())

                views.setTextViewText(labelIds[i], initial)
                views.setTextViewText(checkIds[i], if (done) "✓" else "·")
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun calculateStreak(days: Set<Long>, todayEpoch: Long): Int {
            if (days.isEmpty()) return 0
            var cursor = if (days.contains(todayEpoch)) todayEpoch else todayEpoch - 1
            if (!days.contains(cursor)) return 0

            var count = 0
            while (days.contains(cursor)) {
                count++
                cursor--
            }
            return count
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, StreakWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateWidget(context, manager, id)
                }
            }
        }
    }
}
