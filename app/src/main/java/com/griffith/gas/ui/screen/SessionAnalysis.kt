package com.griffith.gas.ui.screen

// Calculate high speed distance (High Distance Running)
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

// Divide fatigue (high speed distance) in blocks of seconds (Fatigue)
fun highSpeedPerBlock(samples: List<Sample>, blocksOfSeconds: Int, threshold: Int): List<Float> {
    val thresholdMs = threshold / 3.6f
    val totals = mutableListOf<Float>()
    for (i in 1 until samples.size) {
        val current = samples[i]
        val previous = samples[i - 1]
        val block = (current.second - 1) / blocksOfSeconds
        while (totals.size <= block) {
            totals.add(0f)
        }
        if (current.speedMs >= thresholdMs) {
            totals[block] += current.totalDistanceM - previous.totalDistanceM
        }
    }
    return totals
}

// Calculate fatigue drops from blocks using the fatigue function (Fatigue)
fun blockDropCalculation(blocks: List<Float>): List<Float> {
    val best = blocks.maxOrNull() ?: 0f
    val drops = mutableListOf<Float>()
    for (block in blocks) {
        if (best > 0f) {
            drops.add((1 - block / best) * 100)
        } else {
            drops.add(0f)
        }
    }
    return drops
}

// Calculate fatigue percentage of last third of blocks (Fatigue)
fun fatiguePercentage(drops: List<Float>): Float {
    // Last third of blocks analyzed (this can change)
    val lateDivisor = 3
    if (drops.isEmpty()) {
        return 0f
    }
    val lateBlockCount = maxOf(1, drops.size / lateDivisor)
    val lateDrops = drops.takeLast(lateBlockCount)
    return lateDrops.sum() / lateDrops.size
}

// Calculate what block your performance dropped (Fatigue)
fun fatigueBlockIndex(blocks: List<Float>): Int {
    val best = blocks.maxOrNull() ?: 0f
    val bestIndex = blocks.indexOf(best)
    // A block below 80% of the best block counts as fatigue (my chosen limit)
    val fadeLimit = 0.8f
    if (blocks.isEmpty()) {
        return -1
    }
    if (best <= 0f) {
        return -1
    }
    for (i in bestIndex + 1 until blocks.size) {
        if (blocks[i] < best * fadeLimit) {
            return i
        }
    }
    return -1
}

// Calculate sprints based on speed and threshold (Sprints )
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