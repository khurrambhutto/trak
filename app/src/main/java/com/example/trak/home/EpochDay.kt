package com.example.trak.home

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

fun currentEpochDay(): Long = LocalDate.now().toEpochDay()

fun millisUntilNextLocalMidnight(): Long {
    val now = ZonedDateTime.now()
    val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
    return Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
}
