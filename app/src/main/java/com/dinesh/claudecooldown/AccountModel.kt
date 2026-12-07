package com.dinesh.claudecooldown

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val COOLDOWN_HOURS = 6L
const val COOLDOWN_DURATION_MS = COOLDOWN_HOURS * 60L * 60L * 1000L

data class ClaudeAccount(
    val id: String,
    val name: String,
    val resetAtMillis: Long? = null
) {
    fun isOnCooldown(nowMillis: Long): Boolean {
        return resetAtMillis != null && resetAtMillis > nowMillis
    }

    fun remainingMillis(nowMillis: Long): Long {
        val target = resetAtMillis ?: return 0L
        return (target - nowMillis).coerceAtLeast(0L)
    }
}

object CooldownFormatter {
    fun formatRemaining(remainingMs: Long): String {
        if (remainingMs <= 0L) return "Ready"
        val totalMinutes = (remainingMs + 59_999L) / 60_000L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0L && minutes > 0L -> "${hours}h ${minutes}m left"
            hours > 0L -> "${hours}h left"
            totalMinutes <= 1L -> "< 1m left"
            else -> "${minutes}m left"
        }
    }

    fun formatReadyClockTime(resetAtMillis: Long): String {
        val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
        return formatter.format(Date(resetAtMillis))
    }

    fun clearExpired(
        accounts: List<ClaudeAccount>,
        nowMillis: Long
    ): Pair<List<ClaudeAccount>, Boolean> {
        var changed = false
        val updated = accounts.map { account ->
            if (account.resetAtMillis != null && account.resetAtMillis <= nowMillis) {
                changed = true
                account.copy(resetAtMillis = null)
            } else {
                account
            }
        }
        return updated to changed
    }
}
