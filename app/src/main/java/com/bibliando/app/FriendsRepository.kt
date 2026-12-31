package com.bibliando.app

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import kotlin.random.Random

data class FriendProgress(
    val code: String,
    val displayName: String,
    val streakDays: Int,
    val totalChapters: Int,
    val lastReadEpochDay: Long
) {
    val readToday: Boolean
        get() = lastReadEpochDay == LocalDate.now().toEpochDay()
}

class FriendsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("bibliando_friends_prefs", Context.MODE_PRIVATE)
    private val db by lazy { FirebaseFirestore.getInstance() }

    fun getOrCreateMyCode(): String {
        val existing = prefs.getString("my_friend_code", null)
        if (!existing.isNullOrBlank()) return existing

        val number = Random.nextInt(1000, 9999)
        val generated = "BIB-$number"
        prefs.edit().putString("my_friend_code", generated).apply()
        return generated
    }

    fun getMyNickname(): String = prefs.getString("my_nickname", "") ?: ""

    fun setMyNickname(nickname: String) {
        prefs.edit().putString("my_nickname", nickname.trim()).apply()
    }

    fun getFriendCodes(): List<String> {
        val raw = prefs.getStringSet("friend_codes", emptySet()) ?: emptySet()
        return raw.map { it.trim().uppercase() }.filter { it.isNotBlank() }.sorted()
    }

    fun addFriendCode(rawCode: String): String? {
        val normalized = rawCode.trim().uppercase()
        if (normalized.isBlank() || normalized == getOrCreateMyCode()) return null
        val updated = getFriendCodes().toMutableSet().apply { add(normalized) }
        prefs.edit().putStringSet("friend_codes", updated).apply()
        return normalized
    }

    fun removeFriendCode(code: String) {
        val normalized = code.trim().uppercase()
        val updated = getFriendCodes().toMutableSet().apply { remove(normalized) }
        prefs.edit().putStringSet("friend_codes", updated).apply()
    }

    suspend fun publishMySummary(
        streakDays: Int,
        totalChapters: Int,
        lastReadEpochDay: Long = LocalDate.now().toEpochDay()
    ) {
        val code = getOrCreateMyCode()
        val nickname = getMyNickname().ifBlank { "Leitor(a)" }
        val payload = mapOf(
            "code" to code,
            "displayName" to nickname,
            "streakDays" to streakDays,
            "totalChapters" to totalChapters,
            "lastReadEpochDay" to lastReadEpochDay
        )
        db.collection("users")
            .document(code)
            .set(payload)
            .await()
    }

    suspend fun fetchFriendsProgress(): List<FriendProgress> {
        val codes = getFriendCodes()
        if (codes.isEmpty()) return emptyList()

        val results = mutableListOf<FriendProgress>()
        for (code in codes) {
            val doc = db.collection("users").document(code).get().await()
            if (doc.exists()) {
                results.add(
                    FriendProgress(
                        code = code,
                        displayName = doc.getString("displayName") ?: code,
                        streakDays = (doc.getLong("streakDays") ?: 0L).toInt(),
                        totalChapters = (doc.getLong("totalChapters") ?: 0L).toInt(),
                        lastReadEpochDay = doc.getLong("lastReadEpochDay") ?: -1L
                    )
                )
            } else {
                results.add(
                    FriendProgress(
                        code = code,
                        displayName = "Código não encontrado",
                        streakDays = 0,
                        totalChapters = 0,
                        lastReadEpochDay = -1L
                    )
                )
            }
        }
        return results
    }
}
