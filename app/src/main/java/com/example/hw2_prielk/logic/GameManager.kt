package com.example.hw2_prielk.logic

import com.example.hw2_prielk.utilities.Constants
import kotlin.random.Random

class GameManager(private val lifeCount: Int = 3) {
    val rows: Int = Constants.GameLogic.ROWS
    val lanes: Int = Constants.GameLogic.LANES

    // obstacles[row][lane] == true → there's a car in that cell
    val obstacles: Array<BooleanArray> = Array(rows) { BooleanArray(lanes) }

    var riderLane: Int = lanes / 2 //starting in middle lane 1
        private set

    var crashes: Int = 0
        private set

    val livesLeft: Int
        get() = lifeCount - crashes

    private var ticksSinceSpawn: Int = 0

    fun moveLeft() {
        if (riderLane > 0) riderLane--
    }

    fun moveRight() {
        if (riderLane < lanes - 1) riderLane++
    }

    // Moves the road one step down. Returns true if the rider crashed.
    fun tick(): Boolean {
        val crashed = obstacles[rows - 1][riderLane]

        // shift every row down one (from the bottom up, so nothing gets overwritten)
        for (row in rows - 1 downTo 1) {
            for (lane in 0 until lanes) {
                obstacles[row][lane] = obstacles[row - 1][lane]
            }
        }

        //empty top row after shifting down
        obstacles[0].fill(false)
        ticksSinceSpawn++
        if (ticksSinceSpawn >= Constants.GameLogic.SPAWN_INTERVAL) {
            obstacles[0][Random.nextInt(lanes)] = true
            ticksSinceSpawn = 0
        }

        if (crashed) onCrash()

        return crashed
    }

    private fun onCrash() {
        crashes++
        if (crashes >= lifeCount) resetRound()
    }

    private fun resetRound() {
        crashes = 0
        obstacles.forEach { row -> row.fill(false) }
        riderLane = lanes / 2
        ticksSinceSpawn = 0
    }

}