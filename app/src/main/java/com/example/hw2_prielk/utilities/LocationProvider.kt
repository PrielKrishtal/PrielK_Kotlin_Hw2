package com.example.hw2_prielk.utilities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

class LocationProvider(context: Context) {
    private val context: Context = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(this.context)

    @SuppressLint("MissingPermission")
    fun getLocation(onResult: (Location?) -> Unit) {
        if (!context.hasLocationPermission()) {
            onResult(null)
            return
        }

        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(60_000)   // a location from the last minute is fine
            .setDurationMillis(10_000)       // don't wait more than 10 seconds
            .build()

        client.getCurrentLocation(request, CancellationTokenSource().token)
            .addOnSuccessListener { location -> onResult(location) }   // location can be null
            .addOnFailureListener { onResult(null) }
    }
}