package com.example.hw2_prielk.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hw2_prielk.R
import com.example.hw2_prielk.interfaces.ScoreCallback
import com.example.hw2_prielk.utilities.ScoreRepository
import com.google.android.material.textview.MaterialTextView

class ScoreListFragment : Fragment() {

    var callback: ScoreCallback? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_score_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val scores = ScoreRepository(requireContext()).getAll()

        val list_RV_scores: RecyclerView = view.findViewById(R.id.list_RV_scores)
        list_RV_scores.layoutManager = LinearLayoutManager(requireContext())
        list_RV_scores.adapter = ScoreAdapter(scores) { score -> callback?.onScoreClicked(score) }

        val list_LBL_empty: MaterialTextView = view.findViewById(R.id.list_LBL_empty)
        list_LBL_empty.visibility = if (scores.isEmpty()) View.VISIBLE else View.INVISIBLE
    }
}