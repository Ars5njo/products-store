package com.example.productsstore.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.productsstore.R
import com.example.productsstore.presentation.detail.ProductDetailActivity

object PurchaseReminderNotifier {
    private const val CHANNEL_ID = "cart_purchase_reminders"
    private const val CHANNEL_NAME = "Напоминания о покупках"
    private const val NOTIFICATION_ID_OFFSET = 42_000
    private const val DETAILS_REQUEST_CODE_OFFSET = 84_000

    @SuppressLint("MissingPermission")
    fun show(context: Context, reminder: PurchaseReminder) {
        if (!canPostNotifications(context)) return

        createChannel(context)

        val detailsPendingIntent = PendingIntent.getActivity(
            context,
            DETAILS_REQUEST_CODE_OFFSET + reminder.productId,
            Intent(context, ProductDetailActivity::class.java)
                .putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, reminder.productId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val contentText = "В вашей корзине: ${reminder.quantity}!"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.outline_book_24)
            .setContentTitle(reminder.title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${reminder.title}\n$contentText"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(detailsPendingIntent)
            .addAction(R.drawable.outline_book_24, "Открыть детали", detailsPendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_OFFSET + reminder.productId, notification)
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        notificationManager.createNotificationChannel(channel)
    }
}
