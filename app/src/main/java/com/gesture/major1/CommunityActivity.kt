package com.gesture.major1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gesture.major1.databinding.ActivityCommunityBinding
import com.gesture.major1.ml.GestureRepository
import com.gesture.major1.ml.GestureSample

class CommunityActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCommunityBinding
    private lateinit var gestureRepository: GestureRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommunityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gestureRepository = GestureRepository(this)
        gestureRepository.loadAllGestures()

        binding.btnBack.setOnClickListener { finish() }

        // ISL Gestures list
        val islGestures = gestureRepository.getISLGestures()
        binding.rvIslGestures.layoutManager = LinearLayoutManager(this)
        binding.rvIslGestures.adapter = CommunityGestureAdapter(islGestures) { gesture ->
            Toast.makeText(
                this,
                "✅ ${gesture.label} is already loaded in your app!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Personal Gestures list
        val personalGestures = gestureRepository.getPersonalGestures()
        if (personalGestures.isEmpty()) {
            binding.tvNoPersonal.visibility = View.VISIBLE
            binding.rvPersonalGestures.visibility = View.GONE
        } else {
            binding.tvNoPersonal.visibility = View.GONE
            binding.rvPersonalGestures.visibility = View.VISIBLE
            binding.rvPersonalGestures.layoutManager = LinearLayoutManager(this)
            binding.rvPersonalGestures.adapter = CommunityGestureAdapter(
                personalGestures
            ) { gesture ->
                Toast.makeText(
                    this,
                    "👤 ${gesture.label} — Your personal gesture",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Stats
        binding.tvIslCount.text = "${islGestures.size} ISL Gestures"
        binding.tvPersonalCount.text = "${personalGestures.size} Personal Gestures"
    }
}

class CommunityGestureAdapter(
    private val gestures: List<GestureSample>,
    private val onClick: (GestureSample) -> Unit
) : RecyclerView.Adapter<CommunityGestureAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvGestureLabel)
        val tvName: TextView = view.findViewById(R.id.tvGestureName)
        val tvSamples: TextView = view.findViewById(R.id.tvSampleCount)
        val tvSource: TextView = view.findViewById(R.id.tvSource)
        val btnDelete: TextView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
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
            "isl_default" -> "ISL DEFAULT"
            "personal"    -> "PERSONAL"
            "community"   -> "COMMUNITY"
            else          -> gesture.source.uppercase()
        }
        holder.tvSource.setTextColor(
            when (gesture.source) {
                "isl_default" ->
                    android.graphics.Color.parseColor("#FFB547")
                "personal"    ->
                    android.graphics.Color.parseColor("#00F5C4")
                else          ->
                    android.graphics.Color.parseColor("#5B8DEF")
            }
        )
        holder.btnDelete.visibility = View.GONE
        holder.itemView.setOnClickListener { onClick(gesture) }
    }

    override fun getItemCount() = gestures.size
}