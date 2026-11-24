package com.griffith.gas.ui.screen

// Calculate high speed distance
fun highSpeedDistance(samples: List<Sample>, threshold: Int): Float {
    val thresholdMs = threshold / 3.6f
    var total = 0f
    // Loop through samples and add distance if speed is above threshold
    for (i in 1 until samples.size) {
        val current = samples[i]
        val previous = samples[i - 1]
        if (current.speedMs >= thresholdMs) {
            total += current.totalDistanceM - previous.totalDistanceM
        }
    }
    return total
}

// Calculate sprints based on speed and threshold
fun countSprints(samples: List<Sample>, threshold: Int): Int {
    val thresholdMsSprint = (threshold + 5) / 3.6f
    var sprints = 0
    var streak = 0
    // Loop through samples
    for (sample in samples) {
        if (sample.speedMs >= thresholdMsSprint) {
            streak++
            if (streak == 2) {
                sprints++
            }
        } else {
            streak = 0
        }
    }
    return sprints
}