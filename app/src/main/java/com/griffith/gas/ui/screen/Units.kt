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
// Speed Metric
fun speedValue(speedMs: Float, useMph: Boolean): Float {
    if (useMph) {
        return speedMs * 2.23694f
    } else {
        return speedMs * 3.6f
    }
}
// Distance metric
fun distanceValue(meters: Float, useMph: Boolean): Float {
    if (useMph) {
        return meters / 1609.34f
    } else {
        return meters / 1000f
    }
}
// Distance label
fun distanceLabel(useMph: Boolean): String {
    if (useMph) {
        return "mi"
    } else {
        return "km"
    }
}
// Speed Label
fun speedLabel(useMph: Boolean): String {
    if (useMph) {
        return "mph"
    } else {
        return "km/h"
    }
}