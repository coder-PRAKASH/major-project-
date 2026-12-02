package com.gesture.major1

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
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
        LanguageManager.localizeTree(this, binding.root)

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
                triggerSosFromHome()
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
        LanguageManager.localizeTree(this, binding.root)
        gestureRepository.loadAllGestures()
        val total = gestureRepository.getGestureCount()
        val isl = gestureRepository.getISLCount()
        val personal = gestureRepository.getPersonalCount()
        binding.tvGestureCount.text = "$total"

        // Update subtitle if it exists
        if (personal > 0) {
            Toast.makeText(
                this,
                "$isl ISL + $personal " + LanguageManager.translated(this, "Personal Gestures") + " " + LanguageManager.translated(this, "gestures") + " " + LanguageManager.translated(this, "loaded"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    private fun triggerSosFromHome() {
        val prefs = SettingsActivity.getPrefs(this)
        val number = prefs.getString(SettingsActivity.KEY_EMERGENCY_NUMBER, "") ?: ""
        if (number.isBlank()) {
            android.app.AlertDialog.Builder(this)
                .setTitle("🚨 " + LanguageManager.translated(this, "SOS not configured"))
                .setMessage(LanguageManager.translated(this, "Add an emergency phone number in Settings first. The SOS button sends an SMS with the current/last known location."))
                .setPositiveButton(LanguageManager.translated(this, "Settings")) { _, _ -> startActivity(Intent(this, SettingsActivity::class.java)) }
                .setNegativeButton(LanguageManager.translated(this, "Cancel"), null).show()
            return
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("🚨 " + LanguageManager.translated(this, "Send SOS?"))
            .setMessage(LanguageManager.translated(this, "Send an emergency SMS with your current/last known location") + " $number?")
            .setNegativeButton(LanguageManager.translated(this, "Cancel"), null)
            .setPositiveButton(LanguageManager.translated(this, "SEND SOS")) { _, _ -> requestSosPermissionsAndSend() }
            .show()
    }

    private fun requestSosPermissionsAndSend() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.SEND_SMS)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 700)
        } else {
            EmergencyManager(this).triggerEmergency()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 700) {
            val smsOk = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
            if (smsOk) EmergencyManager(this).triggerEmergency()
            else Toast.makeText(this, LanguageManager.translated(this, "SMS permission is required to send SOS."), Toast.LENGTH_LONG).show()
        }
    }

}