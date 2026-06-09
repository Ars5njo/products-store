package com.example.productsstore.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PurchaseReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PurchaseReminderScheduler.ACTION_SHOW_REMINDER) return

        val productId = intent.getIntExtra(PurchaseReminderScheduler.EXTRA_PRODUCT_ID, 0)
        val reminder = PurchaseReminderStore(context).getReminder(productId) ?: return
        PurchaseReminderNotifier.show(context, reminder)
    }
}
