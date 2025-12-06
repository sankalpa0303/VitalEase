// HydrationHistoryFragment.kt
package com.example.vitalease.ui.hydration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager

class HydrationHistoryFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_hydration_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_history)
        val tvEmpty = view.findViewById<TextView>(R.id.tv_empty)

        val logs = sharedPrefManager.getHydrationLogs()

        if (logs.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE

            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = HydrationHistoryAdapter(logs)
        }
    }
}