package com.ponsiv.core.model

import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatterUtils {
    private val priceFormatter: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale("es", "ES")).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
        }
    }

    private val orderDateFormatter: SimpleDateFormat by lazy {
        SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "ES"))
    }

    private val shortDateFormatter: SimpleDateFormat by lazy {
        SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES"))
    }

    private val timeFormatter: SimpleDateFormat by lazy {
        SimpleDateFormat("HH:mm", Locale("es", "ES"))
    }

    fun formatPrice(price: BigDecimal): String {
        return priceFormatter.format(price)
    }

    fun formatOrderDate(timestamp: Long): String {
        return orderDateFormatter.format(Date(timestamp))
    }

    fun formatShortDate(timestamp: Long): String {
        return shortDateFormatter.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        return timeFormatter.format(Date(timestamp))
    }

    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            days > 7 -> formatShortDate(timestamp)
            days > 0 -> "${days}d"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes}m"
            else -> "ahora"
        }
    }
}
