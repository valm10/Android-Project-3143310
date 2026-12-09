package com.griffith.gas.ui.screen

// This code respond to switch on settings for kilometers or miles
fun speedText(speedMs: Float, useMph: Boolean): String {
    if (useMph) {
        return "%.1f mph".format(speedMs * 2.23694f)
    } else {
        return "%.1f km/h".format(speedMs * 3.6f)
    }
}

fun distanceText(meters: Float, useMph: Boolean): String {
    if (useMph) {
        return "%.2f mi".format(meters / 1609.34f)
    } else {
        return "%.2f km".format(meters / 1000)
    }
}