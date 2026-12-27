package com.example.hw2_prielk.utilities

import android.content.Context
import com.example.hw2_prielk.model.Score
import org.json.JSONArray
import org.json.JSONObject

class ScoreRepository(context: Context) {
    private val prefs = context.getSharedPreferences("high_scores", Context.MODE_PRIVATE)

    fun getAll(): List<Score> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i -> fromJson(arr.getJSONObject(i)) }
    }

    fun add(score: Score) {
        val top = (getAll() + score)
            .sortedByDescending { it.score }
            .take(MAX)
        val arr = JSONArray()
        top.forEach { arr.put(toJson(it)) }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun toJson(s: Score) = JSONObject().apply {
        put("score", s.score)
        put("time", s.timestamp)
        s.lat?.let { put("lat", it) }     // written only if there is a value
        s.lng?.let { put("lng", it) }
    }

    private fun fromJson(o: JSONObject) = Score(
        score = o.getInt("score"),
        timestamp = o.getLong("time"),
        lat = if (o.has("lat")) o.getDouble("lat") else null,
        lng = if (o.has("lng")) o.getDouble("lng") else null
    )

    companion object {
        private const val KEY = "scores"
        const val MAX = 10
    }
}