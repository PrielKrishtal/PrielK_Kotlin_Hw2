package com.example.hw2_prielk

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw2_prielk.utilities.Constants
import com.example.hw2_prielk.utilities.hasLocationPermission
import com.google.android.material.button.MaterialButton

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_BTN_slow: MaterialButton
    private lateinit var menu_BTN_fast: MaterialButton
    private lateinit var menu_BTN_sensor: MaterialButton
    private lateinit var menu_BTN_scores: MaterialButton

    private var isSensorMode: Boolean = false
    private var speedType: String = Constants.SpeedType.SLOW

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { changeActivity() }   // allowed or refused, the game starts

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        initViews()
    }

    private fun findViews() {
        menu_BTN_slow = findViewById(R.id.menu_BTN_slow)
        menu_BTN_fast = findViewById(R.id.menu_BTN_fast)
        menu_BTN_sensor = findViewById(R.id.menu_BTN_sensor)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }

    private fun initViews() {
        menu_BTN_slow.setOnClickListener { onStartClicked(false, Constants.SpeedType.SLOW) }
        menu_BTN_fast.setOnClickListener { onStartClicked(false, Constants.SpeedType.FAST) }
        menu_BTN_sensor.setOnClickListener { onStartClicked(true, Constants.SpeedType.SLOW) }
        menu_BTN_scores.setOnClickListener { openHighScores() }
    }

    private fun onStartClicked(isSensorMode: Boolean, speedType: String) {
        this.isSensorMode = isSensorMode
        this.speedType = speedType

        if (hasLocationPermission()) {
            changeActivity()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun changeActivity() {
        val intent = Intent(this, MainActivity::class.java)
        val bundle = Bundle()
        bundle.putBoolean(Constants.BundleKeys.SENSOR_MODE, isSensorMode)
        bundle.putString(Constants.BundleKeys.SPEED_TYPE, speedType)
        intent.putExtras(bundle)
        startActivity(intent)
        finish()
    }

    private fun openHighScores() {
        val intent = Intent(this, HighScoresActivity::class.java)
        startActivity(intent)
        finish()
    }
}