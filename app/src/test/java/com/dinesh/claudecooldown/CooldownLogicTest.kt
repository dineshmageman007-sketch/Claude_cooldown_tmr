package com.dinesh.claudecooldown

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CooldownLogicTest {

    @Test
    fun cooldownIsActiveBeforeSixHoursAndExpiresAfterSixHours() {
        val start = 1_000_000L
        val account = ClaudeAccount(
            id = "1",
            name = "dinesh007ro.long.email.address@gmail.com",
            resetAtMillis = start + COOLDOWN_DURATION_MS
        )

        assertTrue(account.isOnCooldown(start + 1_000L))
        assertEquals(COOLDOWN_DURATION_MS - 1_000L, account.remainingMillis(start + 1_000L))
        assertFalse(account.isOnCooldown(start + COOLDOWN_DURATION_MS))
        assertEquals(0L, account.remainingMillis(start + COOLDOWN_DURATION_MS))
    }

    @Test
    fun clearExpiredUnticksOnlyExpiredAccounts() {
        val now = 50_000_000L
        val accounts = listOf(
            ClaudeAccount("1", "expired@gmail.com", resetAtMillis = now - 1L),
            ClaudeAccount("2", "exact@gmail.com", resetAtMillis = now),
            ClaudeAccount("3", "active@gmail.com", resetAtMillis = now + 60_000L),
            ClaudeAccount("4", "ready@gmail.com", resetAtMillis = null)
        )

        val (updated, changed) = CooldownFormatter.clearExpired(accounts, now)

        assertTrue(changed)
        assertNull(updated[0].resetAtMillis)
        assertNull(updated[1].resetAtMillis)
        assertEquals(now + 60_000L, updated[2].resetAtMillis)
        assertNull(updated[3].resetAtMillis)
    }

    @Test
    fun formatRemainingFormatsHoursAndMinutes() {
        assertEquals("Ready", CooldownFormatter.formatRemaining(0L))
        assertEquals("< 1m left", CooldownFormatter.formatRemaining(30_000L))
        assertEquals("45m left", CooldownFormatter.formatRemaining(45L * 60_000L))
        assertEquals("6h left", CooldownFormatter.formatRemaining(6L * 60L * 60_000L))
        assertEquals("5h 30m left", CooldownFormatter.formatRemaining((5L * 60L + 30L) * 60_000L))
    }
}
