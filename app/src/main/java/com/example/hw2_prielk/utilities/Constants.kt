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
        const val SLOW_DELAY: Long = 800L
        const val FAST_DELAY: Long = 500L
    }

    object SpeedType {
        const val SLOW: String = "SLOW"
        const val FAST: String = "FAST"
    }

    object BundleKeys {
        const val SENSOR_MODE: String = "SENSOR_MODE"
        const val SPEED_TYPE: String = "SPEED_TYPE"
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

    object Tilt {
        const val MOVE_THRESHOLD: Float = 3.0f
        const val NEUTRAL_THRESHOLD: Float = 1.5f
        const val SPEED_THRESHOLD: Float = 3.0f
    }
}