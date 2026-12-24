package com.example.hw2_prielk

import android.app.Application
import com.example.hw2_prielk.utilities.SignalManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SignalManager.init(this)
    }
}