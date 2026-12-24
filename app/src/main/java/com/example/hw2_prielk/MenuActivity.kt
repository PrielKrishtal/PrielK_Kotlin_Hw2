package com.example.hw2_prielk

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw2_prielk.utilities.Constants
import com.google.android.material.button.MaterialButton

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_BTN_slow: MaterialButton
    private lateinit var menu_BTN_fast: MaterialButton
    private lateinit var menu_BTN_sensor: MaterialButton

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
    }

    private fun initViews() {
        menu_BTN_slow.setOnClickListener { changeActivity(false, Constants.SpeedType.SLOW) }
        menu_BTN_fast.setOnClickListener { changeActivity(false, Constants.SpeedType.FAST) }
        menu_BTN_sensor.setOnClickListener { changeActivity(true, Constants.SpeedType.SLOW) }
    }

    private fun changeActivity(isSensorMode: Boolean, speedType: String) {
        val intent = Intent(this, MainActivity::class.java)
        val bundle = Bundle()
        bundle.putBoolean(Constants.BundleKeys.SENSOR_MODE, isSensorMode)
        bundle.putString(Constants.BundleKeys.SPEED_TYPE, speedType)
        intent.putExtras(bundle)
        startActivity(intent)
        finish()
    }
}