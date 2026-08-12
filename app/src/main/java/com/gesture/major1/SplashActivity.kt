package com.gesture.major1

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.gesture.major1.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate elements appearing
        binding.tvEmoji.alpha = 0f
        binding.tvAppName.alpha = 0f
        binding.tvTagline.alpha = 0f
        binding.tvSubtitle.alpha = 0f

        binding.tvEmoji.animate().alpha(1f).setDuration(600).start()

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvAppName.animate().alpha(1f).setDuration(500).start()
        }, 400)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvTagline.animate().alpha(1f).setDuration(500).start()
        }, 700)

        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvSubtitle.animate().alpha(1f).setDuration(500).start()
        }, 900)

        // Progress bar animation
        animateProgress()

        // Go to Welcome screen after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }, 3000)
    }

    private fun animateProgress() {
        val handler = Handler(Looper.getMainLooper())
        var progress = 0
        val runnable = object : Runnable {
            override fun run() {
                if (progress <= 100) {
                    binding.progressBar.progress = progress
                    progress += 2
                    handler.postDelayed(this, 50)
                }
            }
        }
        handler.post(runnable)
    }
}