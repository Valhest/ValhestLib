package org.valhest.lib.extensions

import kotlin.math.roundToInt

const val TICKS_PER_SECOND = 20

val Int.seconds: Int get() = this * TICKS_PER_SECOND

val Int.minutes: Int get() = (this * 60).seconds

val Int.hours: Int get() = (this * 60).minutes

val Int.ticksToSeconds: Float get() = this.toFloat() / TICKS_PER_SECOND

val Double.seconds: Int get() = (this * TICKS_PER_SECOND).roundToInt()

val Double.minutes: Int get() = (this * 60).seconds

val Double.hours: Int get() = (this * 60).minutes
