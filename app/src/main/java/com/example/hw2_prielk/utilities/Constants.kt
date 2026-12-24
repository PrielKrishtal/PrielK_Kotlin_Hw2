package com.example.hw2_prielk.utilities

object Constants {
    object GameLogic {
        const val ROWS: Int = 9
        const val LANES: Int = 5
        const val SPAWN_INTERVAL: Int = 2
        const val COIN_SCORE: Int = 10
        const val COIN_CHANCE: Int = 8
    }

    object Timer {
        const val DELAY: Long = 800L
    }


    object Signal {
        const val VIBRATION_DURATION: Long = 300L   // ms
    }

    object StateKeys {
        const val RIDER_LANE: String = "RIDER_LANE"
        const val CRASHES: String = "CRASHES"
        const val DISTANCE: String = "DISTANCE"
        const val COINS: String = "COINS"
    }
}