package com.daytoday.cartmuse.data

import java.math.BigDecimal

const val MAX_PAISE = 10_00_00_000_00L // ₹10 crore

private val currencyNoise = Regex("(?i)₹|rs\\.?|inr|,|\\s")
private val amount = Regex("\\d{1,12}(\\.\\d{1,2})?")

/** Rupee text to paise; null if it is not a plain amount within range. Zero is allowed. */
fun parsePaise(text: String): Long? {
    val clean = text.replace(currencyNoise, "")
    if (!amount.matches(clean)) return null
    return BigDecimal(clean).movePointRight(2).longValueExact().takeIf { it <= MAX_PAISE }
}

/** 12999900 -> "₹1,29,999" (Indian grouping; paise only when present). */
fun rupees(paise: Long): String {
    val whole = (paise / 100).toString()
    var head = whole.dropLast(3)
    val groups = mutableListOf(whole.takeLast(3))
    while (head.isNotEmpty()) {
        groups.add(0, head.takeLast(2))
        head = head.dropLast(2)
    }
    val cents = paise % 100
    return "₹" + groups.joinToString(",") + if (cents == 0L) "" else "." + cents.toString().padStart(2, '0')
}

/** Editable text for a stored amount, readable by [parsePaise]. */
fun amountText(paise: Long): String = rupees(paise).removePrefix("₹").replace(",", "")

/** Returns an http(s) link with a host, "" for blank input, or null if unusable. */
fun cleanUrl(text: String): String? {
    val raw = text.trim()
    if (raw.isEmpty()) return ""
    if (raw.any { it.isWhitespace() }) return null
    val full = if ("://" in raw) raw else "https://$raw"
    val m = Regex("(?i)^https?://([^/?#]+)").find(full) ?: return null
    val host = m.groupValues[1].substringAfterLast('@').substringBefore(':')
    return full.takeIf { '.' in host }
}

data class Shared(val name: String, val url: String)

/** Splits text from the share sheet into a name and the first web link. */
fun parseShared(text: String, subject: String? = null): Shared {
    val match = Regex("(?i)https?://\\S+").find(text)
    val url = match?.value?.trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '"', '\'').orEmpty()
    val rest = if (match == null) text else text.removeRange(match.range)
    val name = subject?.takeIf { it.isNotBlank() }
        ?: rest.lineSequence().map { it.trim().trimEnd(':', '-', '|').trim() }.firstOrNull { it.isNotEmpty() }.orEmpty()
    return Shared(name.trim().take(120), url)
}

val WishItem.targetPaise: Long get() = savingsTargetPaise ?: pricePaise

fun WishItem.progress(): Float =
    if (targetPaise <= 0) 0f else (savedPaise.toDouble() / targetPaise).toFloat().coerceIn(0f, 1f)

fun List<WishItem>.total(): Long = sumOf { it.pricePaise }

/** Things still being considered, soonest target date first, undated last. */
fun List<WishItem>.considering(): List<WishItem> =
    filter { it.status == Status.CONSIDERING }.sortedBy { it.targetDay ?: Long.MAX_VALUE }
