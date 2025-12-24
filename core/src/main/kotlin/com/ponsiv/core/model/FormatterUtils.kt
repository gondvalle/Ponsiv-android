package com.ponsiv.core.model

import kotlinx.datetime.Instant
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs
import kotlinx.datetime.Clock

object FormatterUtils {
    private val priceFormatter: DecimalFormat by lazy {
        val symbols = DecimalFormatSymbols(Locale("en", "GB")).apply {
            decimalSeparator = '.'
        }
        DecimalFormat("0.00", symbols)
    }

    private val orderDateFormatter: SimpleDateFormat by lazy {
        SimpleDateFormat("d MMMM yyyy", Locale("es", "ES"))
    }

    fun formatPrice(price: BigDecimal): String {
        return "${priceFormatter.format(price)} €"
    }

    fun formatOrderDate(date: Instant): String {
        return orderDateFormatter.format(java.util.Date(date.toEpochMilliseconds()))
    }

    fun truncate(text: String, maxLength: Int): String {
        if (maxLength <= 0 || text.length <= maxLength) return text
        return text.take(maxLength).trim() + "…"
    }

    fun formatRelativeDate(date: Instant): String {
        val now = Clock.System.now()
        val diffSeconds = (now.epochSeconds - date.epochSeconds).toInt()
        val seconds = abs(diffSeconds)
        return when {
            seconds < 60 -> "Ahora"
            seconds < 3600 -> "Hace ${seconds / 60} min"
            seconds < 86400 -> "Hace ${seconds / 3600} h"
            seconds < 2592000 -> "Hace ${seconds / 86400} d"
            else -> orderDateFormatter.format(java.util.Date(date.toEpochMilliseconds()))
        }
    }
}
