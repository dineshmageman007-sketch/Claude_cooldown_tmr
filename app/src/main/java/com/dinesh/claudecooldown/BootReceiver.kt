package com.dinesh.claudecooldown

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val now = System.currentTimeMillis()
        val accounts = AccountStorage.clearExpiredInStorage(context, now)
        for (account in accounts) {
            if (account.isOnCooldown(now)) {
                CooldownScheduler.scheduleResetAlarm(context, account)
            }
        }
    }
}
