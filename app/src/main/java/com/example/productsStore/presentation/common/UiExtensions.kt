package com.example.productsstore.presentation.common

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

fun TextView.bold() {
    typeface = Typeface.DEFAULT_BOLD
}

fun View.show(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

fun Double.asUsd(): String = NumberFormat.getCurrencyInstance(Locale.US).format(this)
