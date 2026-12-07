package com.dinesh.claudecooldown

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AccountStorage {
    private const val PREFS_NAME = "claude_cooldown_prefs"
    private const val KEY_ACCOUNTS = "accounts_json"

    fun loadAccounts(context: Context): List<ClaudeAccount> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<ClaudeAccount>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                val name = obj.optString("name", "")
                if (id.isNotBlank() && name.isNotBlank()) {
                    val resetAt = if (obj.has("resetAtMillis") && !obj.isNull("resetAtMillis")) {
                        obj.getLong("resetAtMillis")
                    } else {
                        null
                    }
                    result.add(ClaudeAccount(id = id, name = name, resetAtMillis = resetAt))
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAccounts(context: Context, accounts: List<ClaudeAccount>) {
        val array = JSONArray()
        for (account in accounts) {
            val obj = JSONObject().apply {
                put("id", account.id)
                put("name", account.name)
                if (account.resetAtMillis != null) {
                    put("resetAtMillis", account.resetAtMillis)
                } else {
                    put("resetAtMillis", JSONObject.NULL)
                }
            }
            array.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACCOUNTS, array.toString())
            .apply()
    }

    fun clearExpiredInStorage(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ClaudeAccount> {
        val loaded = loadAccounts(context)
        val (updated, changed) = CooldownFormatter.clearExpired(loaded, nowMillis)
        if (changed) {
            saveAccounts(context, updated)
        }
        return updated
    }
}
