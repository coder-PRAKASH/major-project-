package com.gesture.major1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.gesture.major1.camera.CameraManager
import com.gesture.major1.databinding.ActivityCameraBinding
import com.gesture.major1.ml.FeatureExtractor
import com.gesture.major1.ml.GestureRepository
import com.gesture.major1.ml.KNNClassifier
import com.gesture.major1.tts.SpeechEngine

class CameraActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCameraBinding
    private lateinit var cameraManager: CameraManager
    private lateinit var knnClassifier: KNNClassifier
    private lateinit var gestureRepository: GestureRepository
    private lateinit var speechEngine: SpeechEngine
    private lateinit var emergencyManager: EmergencyManager

    // Sentence building
    private val sentenceBuffer = StringBuilder()

    // Hold to confirm logic
    private var lastDetectedLabel = ""
    private var holdFrameCount = 0
    private val HOLD_FRAMES_NEEDED = 40

    // Cooldown
    private var isCooldown = false
    private var confidenceThreshold = 60
    private var ttsSpeed = 1.0f
    private val COOLDOWN_MS = 2000L

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup speech engine first
        speechEngine = SpeechEngine(this)

        // Setup ML and settings
        setupML()

        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Speak button
        binding.btnSpeak.setOnClickListener {
            val text = sentenceBuffer.toString().trim()
            if (text.isNotEmpty()) {
                speechEngine.speak(text)
            } else {
                Toast.makeText(
                    this,
                    "Nothing to speak yet",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Clear button
        binding.btnClear.setOnClickListener {
            sentenceBuffer.clear()
            binding.tvSentence.text = ""
            binding.tvGesture.text = "Show your hand"
            binding.progressConfidence.progress = 0
            binding.tvConfidence.text = "Confidence: 0%"
        }

        // Request permissions
        requestAllPermissions()
    }

    private fun requestAllPermissions() {
        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.CAMERA)
        }

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.SEND_SMS)
        }

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (permissions.isEmpty()) {
            // All permissions granted — start camera
            startCamera()
        } else {
            ActivityCompat.requestPermissions(
                this,
                permissions.toTypedArray(),
                CAMERA_PERMISSION_CODE
            )
        }
    }

    private fun setupML() {
        // Load settings
        val prefs = SettingsActivity.getPrefs(this)
        confidenceThreshold = prefs.getInt(SettingsActivity.KEY_CONFIDENCE, 60)
        ttsSpeed = 0.5f + (prefs.getInt(
            SettingsActivity.KEY_TTS_SPEED, 33
        ) / 100f) * 1.5f
        speechEngine.setSpeechRate(ttsSpeed)

        // Setup emergency manager
        emergencyManager = EmergencyManager(this)

        // Load gestures and train KNN
        gestureRepository = GestureRepository(this)
        gestureRepository.loadAllGestures()

        knnClassifier = KNNClassifier(k = 5)
        val samples = gestureRepository.getAllSamples()
        knnClassifier.train(samples)

        val count = gestureRepository.getGestureCount()
        if (count == 0) {
            binding.tvStatus.text = "No gestures saved yet!"
        } else {
            binding.tvStatus.text = "$count gestures loaded"
        }
    }

    private fun startCamera() {
        cameraManager = CameraManager(
            context = this,
            previewView = binding.previewView,
            onLandmarksDetected = { landmarks ->
                runOnUiThread {
                    processLandmarks(landmarks)
                }
            }
        )
        cameraManager.startCamera()
    }

    private fun processLandmarks(landmarks: List<Pair<Float, Float>>) {
        if (landmarks.isEmpty()) {
            binding.skeletonOverlay.clear()
            binding.tvGesture.text = "Show your hand"
            binding.progressConfidence.progress = 0
            binding.tvConfidence.text = "Confidence: 0%"
            holdFrameCount = 0
            lastDetectedLabel = ""
            return
        }

        binding.skeletonOverlay.updateLandmarks(landmarks)

        if (knnClassifier.isEmpty()) return

        val features = FeatureExtractor.extract(landmarks)
        val result = knnClassifier.predict(features)

        binding.tvGesture.text = result.label
        binding.tvConfidence.text = "Confidence: ${result.confidence}%"
        binding.progressConfidence.progress = result.confidence

        if (result.confidence >= 70) {
            binding.tvConfidence.setTextColor(
                ContextCompat.getColor(this, R.color.accent)
            )
        } else {
            binding.tvConfidence.setTextColor(
                ContextCompat.getColor(this, R.color.text_secondary)
            )
        }

        if (result.confidence >= confidenceThreshold) {
            if (result.label == lastDetectedLabel) {
                holdFrameCount++

                val holdPercent = ((holdFrameCount.toFloat() /
                        HOLD_FRAMES_NEEDED) * 100).toInt()
                binding.progressHold.progress =
                    holdPercent.coerceAtMost(100)

                if (holdFrameCount >= HOLD_FRAMES_NEEDED && !isCooldown) {
                    confirmGesture(result.label, result.confidence)
                }
            } else {
                lastDetectedLabel = result.label
                holdFrameCount = 0
                binding.progressHold.progress = 0
            }
        } else {
            holdFrameCount = 0
            lastDetectedLabel = ""
            binding.progressHold.progress = 0
        }
    }

    private fun confirmGesture(label: String, confidence: Int) {
        isCooldown = true
        holdFrameCount = 0
        binding.progressHold.progress = 0

        // Emergency gesture check
        if (label == "EMERGENCY") {
            emergencyManager.triggerEmergency()
            Handler(Looper.getMainLooper()).postDelayed({
                isCooldown = false
            }, COOLDOWN_MS)
            return
        }

        // Add to sentence
        sentenceBuffer.append("$label ")
        binding.tvSentence.text = sentenceBuffer.toString()

        // Speak
        speechEngine.speak(label)

        // Flash green
        binding.tvGesture.setTextColor(
            ContextCompat.getColor(this, R.color.accent)
        )

        // Save to history
        gestureRepository.saveToHistory(label, confidence)

        // Toast
        Toast.makeText(this, "✅ $label", Toast.LENGTH_SHORT).show()

        // End cooldown
        Handler(Looper.getMainLooper()).postDelayed({
            isCooldown = false
            binding.tvGesture.setTextColor(
                ContextCompat.getColor(this, R.color.text_primary)
            )
        }, COOLDOWN_MS)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                startCamera()
            } else {
                Toast.makeText(
                    this,
                    "Camera permission is required",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::cameraManager.isInitialized) cameraManager.shutdown()
        speechEngine.shutdown()
    }
}