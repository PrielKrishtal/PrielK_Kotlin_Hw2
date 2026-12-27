package com.example.hw2_prielk.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hw2_prielk.R
import com.example.hw2_prielk.model.Score
import com.google.android.material.textview.MaterialTextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScoreAdapter(
    private val scores: List<Score>,
    private val onClick: (Score) -> Unit
) : RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val score = scores[position]
        val context = holder.itemView.context

        holder.score_LBL_rank.text = context.getString(R.string.rank_label, position + 1)
        holder.score_LBL_score.text = context.getString(R.string.score_label, score.score)
        holder.score_LBL_date.text = dateFormat.format(Date(score.timestamp))
        holder.score_LBL_pin.visibility = if (score.hasLocation) View.VISIBLE else View.INVISIBLE

        holder.itemView.setOnClickListener { onClick(score) }
    }

    override fun getItemCount(): Int = scores.size

    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val score_LBL_rank: MaterialTextView = itemView.findViewById(R.id.score_LBL_rank)
        val score_LBL_score: MaterialTextView = itemView.findViewById(R.id.score_LBL_score)
        val score_LBL_date: MaterialTextView = itemView.findViewById(R.id.score_LBL_date)
        val score_LBL_pin: MaterialTextView = itemView.findViewById(R.id.score_LBL_pin)
    }
}