package com.devsstream.cafpos.core.common

import java.text.NumberFormat
import java.time.ZoneId
import java.util.Locale

object CafPosTime {
    val DHAKA_ZONE: ZoneId = ZoneId.of("Asia/Dhaka")
}

fun formatPoisha(poisha: Long): String {
    val isNegative = poisha < 0
    val abs = kotlin.math.abs(poisha)
    val whole = abs / 100L
    val frac = abs % 100L
    val wholeFormatted = NumberFormat.getIntegerInstance(Locale.US).format(whole)
    val prefix = if (isNegative) "-" else ""
    return "$prefix$wholeFormatted.${frac.toString().padStart(2, '0')}"
}

fun formatWholeBdt(poisha: Long): String {
    val whole = poisha / 100L
    return NumberFormat.getIntegerInstance(Locale.US).format(whole)
}
