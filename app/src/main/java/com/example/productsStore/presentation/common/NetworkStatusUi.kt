@file:Suppress("DEPRECATION")

package com.example.productsstore.presentation.common

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.Gravity
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.productsstore.R

class NetworkStateReceiver(
    private val onNetworkStateChanged: (Boolean) -> Unit,
) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ConnectivityManager.CONNECTIVITY_ACTION) {
            onNetworkStateChanged(NetworkStatusChecker.isOnline(context))
        }
    }
}

class OfflineBannerController(
    private val context: Context,
    private val banner: TextView,
) {
    private val receiver = NetworkStateReceiver { isOnline ->
        banner.show(!isOnline)
    }
    private var isRegistered = false

    fun start() {
        banner.show(!NetworkStatusChecker.isOnline(context))
        if (isRegistered) return

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION),
            ContextCompat.RECEIVER_EXPORTED,
        )
        isRegistered = true
    }

    fun stop() {
        if (!isRegistered) return

        context.unregisterReceiver(receiver)
        isRegistered = false
    }
}

object NetworkStatusChecker {
    fun isOnline(context: Context): Boolean {
        return runCatching {
            val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
            val activeNetwork = connectivityManager.activeNetwork ?: return@runCatching false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return@runCatching false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }
}

fun Context.createOfflineBanner(): TextView {
    return TextView(this).apply {
        id = R.id.network_offline_banner
        text = "Оффлайн-режим"
        textSize = 14f
        bold()
        gravity = Gravity.CENTER
        setTextColor(Color.rgb(82, 58, 0))
        setBackgroundColor(Color.rgb(255, 242, 204))
        setPadding(dp(16), dp(8), dp(16), dp(8))
        show(false)
    }
}
