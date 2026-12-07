package com.dinesh.claudecooldown

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ResetAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val accountId = intent.getStringExtra(CooldownScheduler.EXTRA_ACCOUNT_ID) ?: return
        val accountName = intent.getStringExtra(CooldownScheduler.EXTRA_ACCOUNT_NAME)
            ?.takeIf { it.isNotBlank() }
            ?: "Claude account"

        val accounts = AccountStorage.loadAccounts(context)
        val updated = accounts.map { account ->
            if (account.id == accountId) {
                account.copy(resetAtMillis = null)
            } else if (account.resetAtMillis != null && account.resetAtMillis <= System.currentTimeMillis()) {
                account.copy(resetAtMillis = null)
            } else {
                account
            }
        }
        AccountStorage.saveAccounts(context, updated)

        NotificationHelper.showResetNotification(context, accountId, accountName)
    }
}
