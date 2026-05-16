package com.gesture.major1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gesture.major1.databinding.ActivityViewGesturesBinding
import com.gesture.major1.ml.GestureRepository
import com.gesture.major1.ml.GestureSample

class ViewGesturesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewGesturesBinding
    private lateinit var gestureRepository: GestureRepository
    private lateinit var adapter: GestureAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewGesturesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gestureRepository = GestureRepository(this)
        gestureRepository.loadAllGestures()

        binding.btnBack.setOnClickListener { finish() }

        adapter = GestureAdapter(gestureRepository.getAllGestures().toMutableList()) { gesture ->
            AlertDialog.Builder(this)
                .setTitle("Delete Gesture")
                .setMessage("Delete '${gesture.label}'?")
                .setPositiveButton("Delete") { _, _ ->
                    gestureRepository.deleteGesture(gesture.label)
                    gestureRepository.loadAllGestures()
                    adapter.updateList(gestureRepository.getAllGestures())
                    Toast.makeText(this, "Deleted ${gesture.label}", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.rvGestures.layoutManager = LinearLayoutManager(this)
        binding.rvGestures.adapter = adapter

        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (gestureRepository.getGestureCount() == 0) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvGestures.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvGestures.visibility = View.VISIBLE
        }
    }
}

class GestureAdapter(
    private var gestures: MutableList<GestureSample>,
    private val onDelete: (GestureSample) -> Unit
) : RecyclerView.Adapter<GestureAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvGestureLabel)
        val tvSamples: TextView = view.findViewById(R.id.tvSampleCount)
        val tvSource: TextView = view.findViewById(R.id.tvSource)
        val btnDelete: TextView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gesture, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val gesture = gestures[position]
        holder.tvLabel.text = gesture.label
        holder.tvSamples.text = "${gesture.samples.size} samples"
        holder.tvSource.text = gesture.source.uppercase()
        holder.btnDelete.setOnClickListener { onDelete(gesture) }
    }

    override fun getItemCount() = gestures.size

    fun updateList(newList: List<GestureSample>) {
        gestures.clear()
        gestures.addAll(newList)
        notifyDataSetChanged()
    }
}