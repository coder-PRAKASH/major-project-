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
            startActivity(Intent(this, CommunityActivity::class.java))
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }


            binding.btnEmergency.setOnClickListener {
                showEmergencyInfo()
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
        val total = gestureRepository.getGestureCount()
        val isl = gestureRepository.getISLCount()
        val personal = gestureRepository.getPersonalCount()
        binding.tvGestureCount.text = "$total"

        // Update subtitle if it exists
        if (personal > 0) {
            Toast.makeText(
                this,
                "$isl ISL + $personal Personal gestures loaded",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    private fun showEmergencyInfo() {
        val prefs = SettingsActivity.getPrefs(this)
        val number = prefs.getString(
            SettingsActivity.KEY_EMERGENCY_NUMBER, ""
        ) ?: ""

        if (number.isEmpty()) {
            android.app.AlertDialog.Builder(this)
                .setTitle("🚨 Emergency Alert")
                .setMessage(
                    "No emergency contact saved yet!\n\n" +
                            "Go to Settings and add an emergency " +
                            "phone number.\n\n" +
                            "When set up — hold the FIST gesture " +
                            "for 2 seconds in the camera screen " +
                            "to send an emergency SMS with your location."
                )
                .setPositiveButton("Go to Settings") { _, _ ->
                    startActivity(
                        android.content.Intent(
                            this, SettingsActivity::class.java
                        )
                    )
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else {
            android.app.AlertDialog.Builder(this)
                .setTitle("🚨 Emergency Alert")
                .setMessage(
                    "Emergency contact: $number\n\n" +
                            "Hold the FIST gesture (closed hand) " +
                            "for 2 seconds in the camera screen " +
                            "to send an emergency SMS with your location."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

}