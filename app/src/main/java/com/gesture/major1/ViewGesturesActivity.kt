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

        setupRecyclerView()
        updateEmptyState()
    }

    private fun setupRecyclerView() {
        val allGestures = gestureRepository.getAllGestures()

        adapter = GestureAdapter(
            allGestures.toMutableList()
        ) { gesture ->
            // Only allow delete for personal gestures
            if (gesture.source == "personal") {
                AlertDialog.Builder(this)
                    .setTitle("Delete Gesture")
                    .setMessage(
                        "Delete '${gesture.label}'?\n" +
                                "This cannot be undone."
                    )
                    .setPositiveButton("Delete") { _, _ ->
                        gestureRepository.deleteGesture(gesture.label)
                        gestureRepository.loadAllGestures()
                        adapter.updateList(
                            gestureRepository.getAllGestures()
                        )
                        updateEmptyState()
                        Toast.makeText(
                            this,
                            "Deleted ${gesture.label}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            } else {
                Toast.makeText(
                    this,
                    "ISL default gestures cannot be deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.rvGestures.layoutManager = LinearLayoutManager(this)
        binding.rvGestures.adapter = adapter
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

    override fun onResume() {
        super.onResume()
        gestureRepository.loadAllGestures()
        adapter.updateList(gestureRepository.getAllGestures())
        updateEmptyState()
    }
}

class GestureAdapter(
    private var gestures: MutableList<GestureSample>,
    private val onDelete: (GestureSample) -> Unit
) : RecyclerView.Adapter<GestureAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvGestureLabel)
        val tvName: TextView = view.findViewById(R.id.tvGestureName)
        val tvSamples: TextView = view.findViewById(R.id.tvSampleCount)
        val tvSource: TextView = view.findViewById(R.id.tvSource)
        val btnDelete: TextView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gesture, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val gesture = gestures[position]

        holder.tvLabel.text = gesture.label.take(4)
        holder.tvName.text = gesture.label
        holder.tvSamples.text = "${gesture.samples.size} samples"

        holder.tvSource.text = when (gesture.source) {
            "personal"    -> "PERSONAL"
            "isl_default" -> "ISL DEFAULT"
            "community"   -> "COMMUNITY"
            else          -> gesture.source.uppercase()
        }

        holder.tvSource.setTextColor(
            when (gesture.source) {
                "personal"    ->
                    android.graphics.Color.parseColor("#00F5C4")
                "isl_default" ->
                    android.graphics.Color.parseColor("#FFB547")
                "community"   ->
                    android.graphics.Color.parseColor("#5B8DEF")
                else ->
                    android.graphics.Color.parseColor("#8B95B0")
            }
        )

        // Show delete only for personal gestures
        holder.btnDelete.visibility = if (gesture.source == "personal") {
            View.VISIBLE
        } else {
            View.GONE
        }

        holder.btnDelete.setOnClickListener { onDelete(gesture) }
    }

    override fun getItemCount() = gestures.size

    fun updateList(newList: List<GestureSample>) {
        gestures.clear()
        gestures.addAll(newList)
        notifyDataSetChanged()
    }
}