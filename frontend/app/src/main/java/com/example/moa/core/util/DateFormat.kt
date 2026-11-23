package com.example.moa.core.util

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Moa works in Korean time (the backend and bank use Asia/Seoul). */
val SeoulZone: ZoneId = ZoneId.of("Asia/Seoul")

private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
private val DateFormat = DateTimeFormatter.ofPattern("MMM d", Locale.US)

/** Today → "14:05", otherwise → "Nov 27". */
fun OffsetDateTime.formatShort(now: OffsetDateTime = OffsetDateTime.now(SeoulZone)): String {
    val local = atZoneSameInstant(SeoulZone)
    return if (local.toLocalDate() == now.atZoneSameInstant(SeoulZone).toLocalDate()) {
        local.format(TimeFormat)
    } else {
        local.format(DateFormat)
    }
}
