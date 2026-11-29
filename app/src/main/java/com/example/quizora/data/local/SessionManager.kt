package com.example.quizora.data.local

import android.content.Context
import android.content.SharedPreferences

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

    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    fun getFullName(): String? {
        return prefs.getString(KEY_FULL_NAME, null)
    }

    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    fun isLoggedIn(): Boolean {
        return !fetchAuthToken().isNullOrEmpty()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}