package com.example.quizora.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.quizora.data.repository.PublishedQuizCache
import com.example.quizora.data.repository.QuizAttemptSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "quizora_session"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USERNAME = "username"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_SCHOOL_ID = "school_id"
        private const val KEY_EMAIL = "email"

        private const val PREFIX_STREAK_COUNT = "streak_count_"
        private const val PREFIX_LAST_QUIZ_DATE = "last_quiz_date_"
        private const val PREFIX_COMPLETED_QUIZZES = "completed_quizzes_"
    }

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    fun fetchAuthToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }

    fun saveUserSession(
        userId: Int,
        username: String,
        fullName: String,
        role: String,
        token: String,
        schoolId: String? = null,
        email: String? = null
    ) {
        val previousUserId = getUserId()
        if (previousUserId != -1 && previousUserId != userId) {
            // User changed! Wipe any in-memory cached attempts & quizzes from the prior user
            QuizAttemptSession.clearAll()
            PublishedQuizCache.clear()
        }

        prefs.edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_FULL_NAME, fullName)
            putString(KEY_USER_ROLE, role)
            putString(KEY_AUTH_TOKEN, token)
            putString(KEY_SCHOOL_ID, schoolId)
            if (email != null) {
                putString(KEY_EMAIL, email)
            }
            apply()
        }
    }

    fun getEmail(): String? {
        return prefs.getString(KEY_EMAIL, null)
    }

    fun getSchoolId(): String? {
        return prefs.getString(KEY_SCHOOL_ID, null)
    }

    fun getUserRole(): String {
        return prefs.getString(KEY_USER_ROLE, "student") ?: "student"
    }

    fun isTeacherOrAdmin(): Boolean {
        val role = getUserRole()
        return role.equals("teacher", ignoreCase = true) ||
            role.equals("admin", ignoreCase = true)
    }

    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    fun getFullName(): String? {
        return prefs.getString(KEY_FULL_NAME, null)
    }

    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    /**
     * Records a quiz completion today for the specified user and updates their daily fire streak.
     * Streaks are strictly isolated per student userId.
     */
    fun recordQuizCompletionToday(userId: Int = getUserId()): Int {
        if (userId == -1) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        val streakKey = "$PREFIX_STREAK_COUNT$userId"
        val dateKey = "$PREFIX_LAST_QUIZ_DATE$userId"

        val lastDateStr = prefs.getString(dateKey, null)
        var currentStreak = prefs.getInt(streakKey, 0)

        if (lastDateStr == null) {
            currentStreak = 1
        } else if (lastDateStr == todayStr) {
            if (currentStreak <= 0) currentStreak = 1
        } else {
            val lastDate = try { sdf.parse(lastDateStr) } catch (_: Exception) { null }
            val today = try { sdf.parse(todayStr) } catch (_: Exception) { null }

            val diffDays = if (lastDate != null && today != null) {
                ((today.time - lastDate.time) / (1000 * 60 * 60 * 24)).toInt()
            } else 999

            if (diffDays == 1) {
                currentStreak += 1
            } else if (diffDays > 1) {
                currentStreak = 1
            }
        }

        prefs.edit()
            .putString(dateKey, todayStr)
            .putInt(streakKey, currentStreak)
            .apply()

        return currentStreak
    }

    /**
     * Retrieves current active streak strictly for the given user.
     * For a new user with no attempts, returns 0.
     */
    fun getStreakCount(userId: Int = getUserId()): Int {
        if (userId == -1) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        val streakKey = "$PREFIX_STREAK_COUNT$userId"
        val dateKey = "$PREFIX_LAST_QUIZ_DATE$userId"

        val lastDateStr = prefs.getString(dateKey, null) ?: return 0
        val currentStreak = prefs.getInt(streakKey, 0)

        val lastDate = try { sdf.parse(lastDateStr) } catch (_: Exception) { null }
        val today = try { sdf.parse(todayStr) } catch (_: Exception) { null }

        val diffDays = if (lastDate != null && today != null) {
            ((today.time - lastDate.time) / (1000 * 60 * 60 * 24)).toInt()
        } else 999

        return if (diffDays <= 1) currentStreak else 0
    }

    fun saveCompletedQuizAttempts(userId: Int, completedMap: Map<Int, Int>) {
        if (userId == -1) return
        val encoded = completedMap.entries.joinToString(",") { "${it.key}:${it.value}" }
        prefs.edit().putString("$PREFIX_COMPLETED_QUIZZES$userId", encoded).apply()
    }

    fun getCompletedQuizAttempts(userId: Int): Map<Int, Int> {
        if (userId == -1) return emptyMap()
        val raw = prefs.getString("$PREFIX_COMPLETED_QUIZZES$userId", null) ?: return emptyMap()
        if (raw.isBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            val qId = parts.getOrNull(0)?.toIntOrNull()
            val aId = parts.getOrNull(1)?.toIntOrNull()
            if (qId != null && aId != null) qId to aId else null
        }.toMap()
    }

    fun recordCompletedQuizAttempt(userId: Int, quizId: Int, attemptId: Int) {
        if (userId == -1) return
        val updated = getCompletedQuizAttempts(userId) + (quizId to attemptId)
        saveCompletedQuizAttempts(userId, updated)
    }

    fun isLoggedIn(): Boolean {
        return !fetchAuthToken().isNullOrEmpty()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        QuizAttemptSession.clearAll()
        PublishedQuizCache.clear()
    }
}
