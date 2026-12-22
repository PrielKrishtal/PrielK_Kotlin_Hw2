package com.example.hw2_prielk.logic

import com.example.hw2_prielk.utilities.Constants
import kotlin.random.Random

class GameManager(private val lifeCount: Int = 3) {
    val rows: Int = Constants.GameLogic.ROWS
    val lanes: Int = Constants.GameLogic.LANES


    val cells: Array<Array<CellType>> = Array(rows) { Array(lanes) { CellType.EMPTY } }

    var riderLane: Int = lanes / 2
        private set

    var crashes: Int = 0
        private set

    var score: Int = 0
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
        val reached = cells[rows - 1][riderLane]  //the obj before the rider
        val crashed = reached == CellType.CAR //if it's a car its true
        if (reached == CellType.COIN) score += Constants.GameLogic.COIN_SCORE

        // shift every row down one (from the bottom up, so nothing gets overwritten)
        for (row in rows - 1 downTo 1) {
            for (lane in 0 until lanes) {
                cells[row][lane] = cells[row - 1][lane]
            }
        }

        //empty top row after shifting down
        cells[0].fill(CellType.EMPTY)
        ticksSinceSpawn++
        if (ticksSinceSpawn >= Constants.GameLogic.SPAWN_INTERVAL) {
            cells[0][Random.nextInt(lanes)] = CellType.CAR
            ticksSinceSpawn = 0
        } else if (Random.nextInt(Constants.GameLogic.COIN_CHANCE) == 0) {
            cells[0][Random.nextInt(lanes)] = CellType.COIN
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
        score = 0
        cells.forEach { row -> row.fill(CellType.EMPTY) }
        riderLane = lanes / 2
        ticksSinceSpawn = 0
    }

}