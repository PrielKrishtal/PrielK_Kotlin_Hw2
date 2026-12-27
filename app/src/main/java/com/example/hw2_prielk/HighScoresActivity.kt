package com.example.hw2_prielk

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hw2_prielk.interfaces.ScoreCallback
import com.example.hw2_prielk.model.Score
import com.example.hw2_prielk.ui.MapFragment
import com.example.hw2_prielk.ui.ScoreListFragment
import com.example.hw2_prielk.utilities.SignalManager
import com.google.android.material.button.MaterialButton

class HighScoresActivity : AppCompatActivity() {

    private lateinit var high_scores_BTN_menu: MaterialButton

    private lateinit var listFragment: ScoreListFragment
    private lateinit var mapFragment: MapFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_high_scores)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        initViews()
        initFragments()
    }

    private fun findViews() {
        high_scores_BTN_menu = findViewById(R.id.high_scores_BTN_menu)
    }

    private fun initViews() {
        high_scores_BTN_menu.setOnClickListener { changeActivity() }
        onBackPressedDispatcher.addCallback(this) { changeActivity() }   // phone's Back button
    }

    private fun initFragments() {
        listFragment = ScoreListFragment()
        mapFragment = MapFragment()

        listFragment.callback = object : ScoreCallback {
            override fun onScoreClicked(score: Score) {
                showOnMap(score)
            }
        }

        // replace and not add, so a rebuilt screen doesn't get duplicate fragments
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.high_scores_FRAME_list, listFragment)
            .replace(R.id.high_scores_FRAME_map, mapFragment)
            .commit()
    }

    private fun showOnMap(score: Score) {
        val lat = score.lat
        val lng = score.lng
        if (lat != null && lng != null) {
            mapFragment.zoomTo(lat, lng)
        } else {
            SignalManager
                .getInstance()
                .toast(getString(R.string.no_location), SignalManager.ToastLength.SHORT)
        }
    }

    private fun changeActivity() {
        val intent = Intent(this, MenuActivity::class.java)
        startActivity(intent)
        finish()
    }
}