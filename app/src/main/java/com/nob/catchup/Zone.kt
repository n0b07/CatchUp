package com.nob.catchup

enum class Zone(val label: String) {
    Hot("HOT"),
    Warm("WARM"),
    Cold("COLD");

    companion object {
        const val HOT_UNDER_M = 100.0
        const val WARM_UP_TO_M = 500.0

        fun forDistance(meters: Double): Zone = when {
            meters < HOT_UNDER_M -> Hot
            meters <= WARM_UP_TO_M -> Warm
            else -> Cold
        }
    }
}
