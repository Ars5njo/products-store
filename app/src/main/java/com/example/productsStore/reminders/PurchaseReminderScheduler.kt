package com.example.productsstore.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.productsstore.domain.model.CartItem

object PurchaseReminderScheduler {
    const val ACTION_SHOW_REMINDER = "com.example.productsstore.action.SHOW_PURCHASE_REMINDER"
    const val EXTRA_PRODUCT_ID = "extra_product_id"

    private const val REQUEST_CODE_OFFSET = 24_000
    private const val REMINDER_INTERVAL_MILLIS = AlarmManager.INTERVAL_HOUR

    fun enable(context: Context, items: List<CartItem>) {
        val reminders = items.map { it.toPurchaseReminder() }
        val store = PurchaseReminderStore(context)
        if (reminders.isEmpty()) {
            disable(context)
            return
        }

        store.setEnabled(true)
        store.saveReminders(reminders)
        reminders.forEach { schedule(context, it.productId) }
    }

    fun syncActiveReminders(context: Context, items: List<CartItem>) {
        val store = PurchaseReminderStore(context)
        if (!store.isEnabled()) return

        val previousReminders = store.getReminders()
        val nextReminders = items.map { it.toPurchaseReminder() }

        if (nextReminders.isEmpty()) {
            disable(context)
            return
        }

        val nextIds = nextReminders.map { it.productId }.toSet()
        previousReminders
            .filterNot { it.productId in nextIds }
            .forEach { cancel(context, it.productId) }

        store.saveReminders(nextReminders)
        nextReminders.forEach { schedule(context, it.productId) }
    }

    fun disable(context: Context) {
        val store = PurchaseReminderStore(context)
        store.getReminders().forEach { cancel(context, it.productId) }
        store.clear()
    }

    fun restoreActiveReminders(context: Context) {
        val store = PurchaseReminderStore(context)
        if (!store.isEnabled()) return

        val reminders = store.getReminders()
        if (reminders.isEmpty()) {
            store.clear()
            return
        }

        reminders.forEach { schedule(context, it.productId) }
    }

    private fun schedule(context: Context, productId: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + REMINDER_INTERVAL_MILLIS,
            REMINDER_INTERVAL_MILLIS,
            reminderPendingIntent(context, productId),
        )
    }

    private fun cancel(context: Context, productId: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(reminderPendingIntent(context, productId))
    }

    private fun reminderPendingIntent(context: Context, productId: Int): PendingIntent {
        val intent = Intent(context, PurchaseReminderReceiver::class.java)
            .setAction(ACTION_SHOW_REMINDER)
            .putExtra(EXTRA_PRODUCT_ID, productId)

        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_OFFSET + productId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
