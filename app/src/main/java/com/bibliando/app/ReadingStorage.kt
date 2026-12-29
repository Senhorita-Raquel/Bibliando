package com.bibliando.app

import android.content.Context
import java.util.concurrent.TimeUnit

data class ChapterValidation(
    val bookId: String,
    val chapter: Int,
    val reflection: String,
    val validatedAtEpochDay: Long
)

class ReadingStorage(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isChapterValidated(bookId: String, chapter: Int): Boolean {
        return prefs.contains(keyFor(bookId, chapter))
    }

    fun getReflection(bookId: String, chapter: Int): String {
        return prefs.getString(keyFor(bookId, chapter), "") ?: ""
    }

    fun validatedChaptersForBook(bookId: String, totalChapters: Int): Set<Int> {
        val result = mutableSetOf<Int>()
        for (chapter in 1..totalChapters) {
            if (isChapterValidated(bookId, chapter)) {
                result.add(chapter)
            }
        }
        return result
    }

    fun totalValidatedChapters(): Int {
        return BibleCatalog.books.sumOf { book ->
            validatedChaptersForBook(book.id, book.chapters).size
        }
    }

    fun validateChapter(bookId: String, chapter: Int, reflection: String): Int {
        val todayEpochDay = currentEpochDay()
        val cleanedReflection = reflection.trim()

        prefs.edit()
            .putString(keyFor(bookId, chapter), cleanedReflection)
            .putLong(dateKeyFor(bookId, chapter), todayEpochDay)
            .apply()

        val totalChapters = totalValidatedChapters()
        StreakWidgetProvider.recordReading(context, todayEpochDay, totalChapters)
        return StreakWidgetProvider.getStreakDays(context)
    }

    fun streakDays(): Int = StreakWidgetProvider.getStreakDays(context)

    fun readToday(): Boolean {
        return StreakWidgetProvider.getLastReadEpochDay(context) == currentEpochDay()
    }

    fun currentEpochDay(): Long {
        val offsetMillis = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()).toLong()
        return Math.floorDiv(System.currentTimeMillis() + offsetMillis, TimeUnit.DAYS.toMillis(1))
    }

    private fun keyFor(bookId: String, chapter: Int): String = "reflection_${bookId}_$chapter"

    private fun dateKeyFor(bookId: String, chapter: Int): String = "date_${bookId}_$chapter"

    companion object {
        private const val PREFS_NAME = "bibliando_readings_prefs"
    }
}
