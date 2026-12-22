package com.example.hw2_prielk


import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.os.Handler
import android.os.Looper
import com.example.hw2_prielk.utilities.Constants
import android.view.View
import androidx.appcompat.widget.AppCompatImageView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.hw2_prielk.logic.GameManager
import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager
import android.widget.Toast
import android.os.Build
import android.os.Vibrator

class MainActivity : AppCompatActivity() {
    private lateinit var gameManager: GameManager

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_riders: Array<AppCompatImageView>
    private lateinit var main_IMG_obstacles: Array<Array<AppCompatImageView>>
    private lateinit var main_FAB_left: FloatingActionButton
    private lateinit var main_FAB_right: FloatingActionButton

    private val handler: Handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {
            val crashed = gameManager.tick()
            if (crashed) onCrash()
            refreshUI()
            handler.postDelayed(this, Constants.Timer.DELAY)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        gameManager = GameManager(main_IMG_hearts.size)
        initViews()
    }

    private fun findViews() {
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_riders = arrayOf(
            findViewById(R.id.main_IMG_rider0),
            findViewById(R.id.main_IMG_rider1),
            findViewById(R.id.main_IMG_rider2)
        )
        main_IMG_obstacles = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_0_0),
                findViewById(R.id.main_IMG_obstacle_0_1),
                findViewById(R.id.main_IMG_obstacle_0_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_1_0),
                findViewById(R.id.main_IMG_obstacle_1_1),
                findViewById(R.id.main_IMG_obstacle_1_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_2_0),
                findViewById(R.id.main_IMG_obstacle_2_1),
                findViewById(R.id.main_IMG_obstacle_2_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_3_0),
                findViewById(R.id.main_IMG_obstacle_3_1),
                findViewById(R.id.main_IMG_obstacle_3_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_4_0),
                findViewById(R.id.main_IMG_obstacle_4_1),
                findViewById(R.id.main_IMG_obstacle_4_2)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_5_0),
                findViewById(R.id.main_IMG_obstacle_5_1),
                findViewById(R.id.main_IMG_obstacle_5_2)
            )
        )
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
    }

    override fun onStart() {
        super.onStart()
        startTicking()
    }

    override fun onStop() {
        super.onStop()
        stopTicking()
    }

    private fun startTicking() {
        handler.removeCallbacks(runnable)
        handler.post(runnable)
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }


    private fun initViews() {
        main_FAB_left.setOnClickListener {
            gameManager.moveLeft()
            refreshUI()
        }
        main_FAB_right.setOnClickListener {
            gameManager.moveRight()
            refreshUI()
        }
        refreshUI()
    }

    private fun refreshUI() {

        main_IMG_riders.forEachIndexed { lane, rider ->
            rider.visibility = if (lane == gameManager.riderLane) View.VISIBLE else View.INVISIBLE
        }


        for (row in 0 until gameManager.rows) {
            for (lane in 0 until gameManager.lanes) {
                main_IMG_obstacles[row][lane].visibility =
                    if (gameManager.obstacles[row][lane]) View.VISIBLE else View.INVISIBLE
            }
        }

        // hearts: show as many as lives left (same pattern as the lecturer)
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.livesLeft) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun onCrash() {
        val message =
            if (gameManager.crashes == 0) R.string.game_over_message   // just reset → game over
            else R.string.crash_message
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        vibrate()
    }

    private fun vibrate() {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager =
                    getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

        vibrator.vibrate(
            VibrationEffect.createOneShot(
                Constants.Signal.VIBRATION_DURATION,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    }
}