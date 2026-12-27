package com.example.hw2_prielk

import com.example.hw2_prielk.logic.CellType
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
import com.google.android.material.textview.MaterialTextView
import com.example.hw2_prielk.utilities.SignalManager
import android.content.Intent
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.hw2_prielk.model.Score
import com.example.hw2_prielk.utilities.LocationProvider
import com.example.hw2_prielk.utilities.ScoreRepository
import kotlin.math.abs

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var gameManager: GameManager

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_riders: Array<AppCompatImageView>
    private lateinit var main_IMG_obstacles: Array<Array<AppCompatImageView>>
    private lateinit var main_FAB_left: FloatingActionButton
    private lateinit var main_FAB_right: FloatingActionButton

    private lateinit var main_LBL_score: MaterialTextView
    private lateinit var main_LBL_distance: MaterialTextView

    private val handler: Handler = Handler(Looper.getMainLooper())
    private var delay: Long = Constants.Timer.SLOW_DELAY
    private var isSensorMode: Boolean = false

    private lateinit var sensorManager: SensorManager
    private var accSensor: Sensor? = null
    private var isTiltReady: Boolean = true

    private lateinit var locationProvider: LocationProvider
    private lateinit var scoreRepository: ScoreRepository

    private val runnable = object : Runnable {
        override fun run() {
            val crashed = gameManager.tick()
            if (crashed) onCrash()
            refreshUI()
            if (!gameManager.isGameOver) handler.postDelayed(this, delay)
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
        readMenuChoice()
        initSensors()
        locationProvider = LocationProvider(this)
        scoreRepository = ScoreRepository(this)
        gameManager = GameManager(main_IMG_hearts.size)
        savedInstanceState?.let { restoreInstanceState(it) }
        initViews()
        if (gameManager.isGameOver) onGameOver()   // rebuilt while saving: save again
    }


    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(Constants.StateKeys.RIDER_LANE, gameManager.riderLane)
        outState.putInt(Constants.StateKeys.CRASHES, gameManager.crashes)
        outState.putInt(Constants.StateKeys.DISTANCE, gameManager.distance)
        outState.putInt(Constants.StateKeys.COINS, gameManager.coins)
    }

    private fun restoreInstanceState(savedInstanceState: Bundle) {
        gameManager.restore(
            riderLane = savedInstanceState.getInt(Constants.StateKeys.RIDER_LANE),
            crashes = savedInstanceState.getInt(Constants.StateKeys.CRASHES),
            distance = savedInstanceState.getInt(Constants.StateKeys.DISTANCE),
            coins = savedInstanceState.getInt(Constants.StateKeys.COINS)
        )
    }

    private fun readMenuChoice() {
        val bundle: Bundle? = intent.extras
        isSensorMode = bundle?.getBoolean(Constants.BundleKeys.SENSOR_MODE) ?: false
        val speedType = bundle?.getString(Constants.BundleKeys.SPEED_TYPE)
            ?: Constants.SpeedType.SLOW

        delay = if (speedType == Constants.SpeedType.FAST) Constants.Timer.FAST_DELAY
        else Constants.Timer.SLOW_DELAY

        if (isSensorMode) {
            main_FAB_left.visibility = View.INVISIBLE
            main_FAB_right.visibility = View.INVISIBLE
        }
    }

    private fun initSensors() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        handleLaneTilt(event.values[0])     // x: left / right
        handleSpeedTilt(event.values[1])    // y: forward / back
    }


    private fun handleLaneTilt(x: Float) {
        if (abs(x) < Constants.Tilt.NEUTRAL_THRESHOLD) {
            isTiltReady = true
        } else if (isTiltReady && abs(x) > Constants.Tilt.MOVE_THRESHOLD) {
            if (x > 0) gameManager.moveLeft() else gameManager.moveRight()
            isTiltReady = false
            refreshUI()
        }
    }

    private fun handleSpeedTilt(y: Float) {
        if (y > Constants.Tilt.SPEED_THRESHOLD) delay = Constants.Timer.SLOW_DELAY
        else if (y < -Constants.Tilt.SPEED_THRESHOLD) delay = Constants.Timer.FAST_DELAY
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun findViews() {
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_riders = arrayOf(
            findViewById(R.id.main_IMG_rider0),
            findViewById(R.id.main_IMG_rider1),
            findViewById(R.id.main_IMG_rider2),
            findViewById(R.id.main_IMG_rider3),
            findViewById(R.id.main_IMG_rider4)
        )
        main_IMG_obstacles = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_0_0),
                findViewById(R.id.main_IMG_obstacle_0_1),
                findViewById(R.id.main_IMG_obstacle_0_2),
                findViewById(R.id.main_IMG_obstacle_0_3),
                findViewById(R.id.main_IMG_obstacle_0_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_1_0),
                findViewById(R.id.main_IMG_obstacle_1_1),
                findViewById(R.id.main_IMG_obstacle_1_2),
                findViewById(R.id.main_IMG_obstacle_1_3),
                findViewById(R.id.main_IMG_obstacle_1_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_2_0),
                findViewById(R.id.main_IMG_obstacle_2_1),
                findViewById(R.id.main_IMG_obstacle_2_2),
                findViewById(R.id.main_IMG_obstacle_2_3),
                findViewById(R.id.main_IMG_obstacle_2_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_3_0),
                findViewById(R.id.main_IMG_obstacle_3_1),
                findViewById(R.id.main_IMG_obstacle_3_2),
                findViewById(R.id.main_IMG_obstacle_3_3),
                findViewById(R.id.main_IMG_obstacle_3_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_4_0),
                findViewById(R.id.main_IMG_obstacle_4_1),
                findViewById(R.id.main_IMG_obstacle_4_2),
                findViewById(R.id.main_IMG_obstacle_4_3),
                findViewById(R.id.main_IMG_obstacle_4_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_5_0),
                findViewById(R.id.main_IMG_obstacle_5_1),
                findViewById(R.id.main_IMG_obstacle_5_2),
                findViewById(R.id.main_IMG_obstacle_5_3),
                findViewById(R.id.main_IMG_obstacle_5_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_6_0),
                findViewById(R.id.main_IMG_obstacle_6_1),
                findViewById(R.id.main_IMG_obstacle_6_2),
                findViewById(R.id.main_IMG_obstacle_6_3),
                findViewById(R.id.main_IMG_obstacle_6_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_7_0),
                findViewById(R.id.main_IMG_obstacle_7_1),
                findViewById(R.id.main_IMG_obstacle_7_2),
                findViewById(R.id.main_IMG_obstacle_7_3),
                findViewById(R.id.main_IMG_obstacle_7_4)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_obstacle_8_0),
                findViewById(R.id.main_IMG_obstacle_8_1),
                findViewById(R.id.main_IMG_obstacle_8_2),
                findViewById(R.id.main_IMG_obstacle_8_3),
                findViewById(R.id.main_IMG_obstacle_8_4)
            )
        )
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
        main_LBL_score = findViewById(R.id.main_LBL_score)
        main_LBL_distance = findViewById(R.id.main_LBL_distance)
    }

    override fun onStart() {
        super.onStart()
        startTicking()
    }

    override fun onStop() {
        super.onStop()
        stopTicking()
    }

    override fun onResume() {
        super.onResume()
        if (isSensorMode) {
            accSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    private fun startTicking() {
        if (gameManager.isGameOver) return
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
                val image = main_IMG_obstacles[row][lane]
                when (gameManager.cells[row][lane]) {
                    CellType.EMPTY -> image.visibility = View.INVISIBLE
                    CellType.CAR -> {
                        image.setImageResource(R.drawable.ic_car)
                        image.visibility = View.VISIBLE
                    }
                    CellType.COIN -> {
                        image.setImageResource(R.drawable.ic_coin)
                        image.visibility = View.VISIBLE
                    }
                }
            }
        }


        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.livesLeft) View.VISIBLE else View.INVISIBLE
        }

        main_LBL_score.text = getString(R.string.score_label, gameManager.score)
        main_LBL_distance.text = getString(R.string.distance_label, gameManager.distance)
    }

    private fun onCrash() {
        val message =
            if (gameManager.isGameOver) R.string.game_over_message
            else R.string.crash_message

        SignalManager
            .getInstance()
            .toast(getString(message), SignalManager.ToastLength.SHORT)
        SignalManager
            .getInstance()
            .vibrate()
        SignalManager
            .getInstance()
            .playCrashSound()

        if (gameManager.isGameOver) onGameOver()
    }

    private fun onGameOver() {
        locationProvider.getLocation { location ->
            if (isDestroyed) return@getLocation   // the rebuilt screen saves instead
            val record = Score(
                score = gameManager.score,
                timestamp = System.currentTimeMillis(),
                lat = location?.latitude,
                lng = location?.longitude
            )
            scoreRepository.add(record)
            changeActivity()
        }
    }

    private fun changeActivity() {
        val intent = Intent(this, HighScoresActivity::class.java)
        startActivity(intent)
        finish()
    }
}