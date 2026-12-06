package com.griffith.gas.ui.screen

import androidx.lifecycle.ViewModel

// Sample data class
data class Sample(val second: Int, val speedMs: Float, val totalDistanceM: Float)

class SessionViewModel : ViewModel() {
    // List of samples
    val samples = mutableListOf<Sample>()
    // Change of direction with gyroscope
    var changeOfDirection: Int = 0
    // Steps count with step sensor
    var steps: Int = 0
    // Boolean to check if a session has been saved
    var savedThisSession = false

    // Add a new sample to the list
    fun addSample(sample: Sample) {
        samples.add(sample)
    }

    // Reset the list of samples, turns and steps
    fun reset() {
        samples.clear()
        changeOfDirection = 0
        steps = 0
        savedThisSession = false
    }
}
