package com.mpdacey.android.agesignal.signals

import org.godotengine.godot.plugin.SignalInfo

fun getSignals(): MutableSet<SignalInfo> = mutableSetOf(
    AgeSignals.ageRequestResponded,
    AgeSignals.printInfo
)

object AgeSignals {
    val ageRequestResponded = SignalInfo("ageRequestResponded", String::class.javaObjectType, Int::class.javaObjectType, Int::class.javaObjectType)
    val printInfo = SignalInfo("printInfo", String::class.javaObjectType)
}