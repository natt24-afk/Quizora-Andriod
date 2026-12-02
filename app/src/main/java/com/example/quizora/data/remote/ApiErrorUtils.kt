package com.example.quizora.data.remote

import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Extracts a clean user-facing error message from FastAPI JSON error responses.
 * Supports:
 * - Validation 422 format: {"error": "Validation Error", "details": [{"field": "...", "message": "..."}]}
 * - HTTP exception format: {"error": "Username '...' is already taken."}
 * - Standard FastAPI format: {"detail": "..."}
 */
fun parseApiError(errorBody: ResponseBody?, fallback: String): String {
    return try {
        val raw = errorBody?.string() ?: return fallback
        val json = JSONObject(raw)

        // 1. Check 422 validation "details" array
        val detailsArray: JSONArray? = json.optJSONArray("details")
        if (detailsArray != null && detailsArray.length() > 0) {
            val messages = mutableListOf<String>()
            for (i in 0 until detailsArray.length()) {
                val item = detailsArray.optJSONObject(i) ?: continue
                val field = item.optString("field", "")
                    .replace("_", " ")
                    .replaceFirstChar { it.uppercaseChar() }
                val message = item.optString("message", "")
                if (message.isNotBlank()) {
                    messages.add(if (field.isNotBlank()) "$field: $message" else message)
                }
            }
            if (messages.isNotEmpty()) return messages.joinToString("\n")
        }

        // 2. Check custom exception handler "error" field (avoid generic "Validation Error")
        val errorStr = json.optString("error", "")
        if (errorStr.isNotBlank() && !errorStr.equals("Validation Error", ignoreCase = true)) {
            return errorStr
        }

        // 3. Check standard FastAPI "detail" field
        val detailStr = json.optString("detail", "")
        detailStr.ifBlank { fallback }
    } catch (_: Exception) {
        fallback
    }
}
