package com.gesture.major1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gesture.major1.databinding.ActivityHistoryBinding
import com.gesture.major1.ml.GestureRepository
import com.gesture.major1.ml.HistoryEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var gestureRepository: GestureRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gestureRepository = GestureRepository(this)

        binding.btnBack.setOnClickListener { finish() }

        // Clear history button
        binding.btnClearHistory.setOnClickListener {
            clearHistory()
        }

        loadAndShowHistory()
    }

    private fun loadAndShowHistory() {
        val history = gestureRepository.loadHistory()

        // Update count
        binding.tvHistoryCount.text = "${history.size} recognitions"

        if (history.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvHistory.visibility = View.GONE
            binding.btnClearHistory.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvHistory.visibility = View.VISIBLE
            binding.btnClearHistory.visibility = View.VISIBLE
            binding.rvHistory.layoutManager = LinearLayoutManager(this)
            binding.rvHistory.adapter = HistoryAdapter(history)
        }
    }

    private fun clearHistory() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Clear History")
            .setMessage("Are you sure you want to clear all gesture history?")
            .setPositiveButton("Clear") { _, _ ->
                gestureRepository.clearHistory()
                loadAndShowHistory()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

class HistoryAdapter(
    private val entries: List<HistoryEntry>
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvHistoryLabel)
        val tvWord: TextView = view.findViewById(R.id.tvHistoryWord)
        val tvTime: TextView = view.findViewById(R.id.tvHistoryTime)
        val tvConfidence: TextView = view.findViewById(R.id.tvHistoryConfidence)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = entries[position]
        holder.tvLabel.text = entry.label.take(4)
        holder.tvWord.text = entry.label
        holder.tvConfidence.text = "${entry.confidence}%"
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        holder.tvTime.text = sdf.format(Date(entry.timestamp))
    }

    override fun getItemCount() = entries.size
}