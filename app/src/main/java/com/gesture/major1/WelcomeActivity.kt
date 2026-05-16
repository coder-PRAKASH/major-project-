package com.gesture.major1

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.gesture.major1.databinding.ActivityWelcomeBinding
import com.gesture.major1.ml.GestureRepository

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding
    private lateinit var gestureRepository: GestureRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gestureRepository = GestureRepository(this)
        gestureRepository.loadAllGestures()

        val count = gestureRepository.getGestureCount()
        binding.tvGestureCount.text = "$count"

        animateCards()

        binding.cardUseGesture.setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }

        binding.cardRecordGesture.setOnClickListener {
            startActivity(Intent(this, RecordGestureActivity::class.java))
        }

        binding.cardViewGestures.setOnClickListener {
            startActivity(Intent(this, ViewGesturesActivity::class.java))
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.btnEmergency.setOnClickListener {
            Toast.makeText(
                this,
                "🚨 Hold FIST gesture for 2 seconds to trigger emergency alert",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun animateCards() {
        val views = listOf(
            binding.heroCard,
            binding.cardUseGesture,
            binding.cardRecordGesture,
            binding.cardViewGestures,
            binding.btnHistory,
            binding.btnEmergency
        )

        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 50f
            Handler(Looper.getMainLooper()).postDelayed({
                view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setInterpolator(
                        android.view.animation.DecelerateInterpolator()
                    )
                    .start()
            }, (index * 80).toLong())
        }
    }

    override fun onResume() {
        super.onResume()
        gestureRepository.loadAllGestures()
        val count = gestureRepository.getGestureCount()
        binding.tvGestureCount.text = "$count"
    }
}