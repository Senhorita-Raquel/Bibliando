package com.bibliando.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleIfEnabled(context)
            return
        }

        ReminderScheduler.showNotification(context)
        ReminderScheduler.rescheduleIfEnabled(context)
    }
}
