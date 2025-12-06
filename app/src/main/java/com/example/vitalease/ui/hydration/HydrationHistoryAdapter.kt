package com.example.vitalease.ui.hydration

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.models.HydrationLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HydrationHistoryAdapter(
    private val logs: List<HydrationLog>
) : RecyclerView.Adapter<HydrationHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAmount: TextView = view.findViewById(R.id.tv_amount)
        val tvDate: TextView = view.findViewById(R.id.tv_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hydration_log, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val log = logs[position]

        holder.tvAmount.text = "${log.amount} ml 💧"

        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        holder.tvDate.text = sdf.format(Date(log.timestamp))
    }

    override fun getItemCount(): Int = logs.size
}