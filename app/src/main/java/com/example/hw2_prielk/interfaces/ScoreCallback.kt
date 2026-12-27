package com.example.hw2_prielk.interfaces

import com.example.hw2_prielk.model.Score

interface ScoreCallback {
    fun onScoreClicked(score: Score)
}