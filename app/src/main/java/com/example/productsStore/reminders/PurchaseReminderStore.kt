package com.example.productsstore.reminders

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PurchaseReminderStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun isEnabled(): Boolean = preferences.getBoolean(KEY_ENABLED, false)

    fun setEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    fun saveReminders(reminders: List<PurchaseReminder>) {
        preferences.edit()
            .putString(KEY_REMINDERS, reminders.toJson())
            .apply()
    }

    fun getReminders(): List<PurchaseReminder> {
        val rawReminders = preferences.getString(KEY_REMINDERS, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(rawReminders)
            buildList {
                for (index in 0 until json.length()) {
                    val reminder = json.getJSONObject(index)
                    add(
                        PurchaseReminder(
                            productId = reminder.getInt(KEY_PRODUCT_ID),
                            title = reminder.getString(KEY_TITLE),
                            quantity = reminder.getInt(KEY_QUANTITY),
                        ),
                    )
                }
            }
        }.getOrElse {
            clear()
            emptyList()
        }
    }

    fun getReminder(productId: Int): PurchaseReminder? {
        return getReminders().firstOrNull { it.productId == productId }
    }

    fun clear() {
        preferences.edit()
            .remove(KEY_ENABLED)
            .remove(KEY_REMINDERS)
            .apply()
    }

    private fun List<PurchaseReminder>.toJson(): String {
        val json = JSONArray()
        forEach { reminder ->
            json.put(
                JSONObject()
                    .put(KEY_PRODUCT_ID, reminder.productId)
                    .put(KEY_TITLE, reminder.title)
                    .put(KEY_QUANTITY, reminder.quantity),
            )
        }
        return json.toString()
    }

    companion object {
        private const val PREFERENCES_NAME = "purchase_reminders"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_REMINDERS = "reminders"
        private const val KEY_PRODUCT_ID = "product_id"
        private const val KEY_TITLE = "title"
        private const val KEY_QUANTITY = "quantity"
    }
}
