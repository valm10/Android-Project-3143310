package com.griffith.gas.ui.screen

import androidx.lifecycle.ViewModel

// Sample data class
data class Sample(val second: Int, val speedMs: Float, val totalDistanceM: Float)

class SessionViewModel : ViewModel() {
    val samples = mutableListOf<Sample>()
    var steps: Int = 0

    // Add a new sample to the list
    fun addSample(sample: Sample) {
        samples.add(sample)
    }

    // Reset the list of samples
    fun reset() {
        samples.clear()
        steps = 0
    }
}
