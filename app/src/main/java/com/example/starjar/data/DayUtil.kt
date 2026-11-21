package com.example.starjar.data

import java.util.TimeZone

/** Whole days since 1970 in the phone's own time zone, so it changes at local midnight. */
fun todayNumber(now: Long = System.currentTimeMillis(), zone: TimeZone = TimeZone.getDefault()): Long =
    Math.floorDiv(now + zone.getOffset(now), 86_400_000L)
