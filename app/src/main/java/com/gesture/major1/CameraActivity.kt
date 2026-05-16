package com.gesture.major1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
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

    // Sentence building
    private val sentenceBuffer = StringBuilder()

    // Hold to confirm logic
    private var lastDetectedLabel = ""
    private var holdFrameCount = 0
    private val HOLD_FRAMES_NEEDED = 40 // ~1.5 seconds at 30fps

    // Cooldown so same word doesn't repeat immediately
    private var isCooldown = false
    private val COOLDOWN_MS = 2000L

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup back button
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Setup speak button
        binding.btnSpeak.setOnClickListener {
            val text = sentenceBuffer.toString().trim()
            if (text.isNotEmpty()) {
                speechEngine.speak(text)
            } else {
                Toast.makeText(this, "Nothing to speak yet", Toast.LENGTH_SHORT).show()
            }
        }

        // Setup clear button
        binding.btnClear.setOnClickListener {
            sentenceBuffer.clear()
            binding.tvSentence.text = ""
            binding.tvGesture.text = "Show your hand"
            binding.progressConfidence.progress = 0
            binding.tvConfidence.text = "Confidence: 0%"
        }

        // Load gestures and train KNN
        setupML()

        // Setup speech engine
        speechEngine = SpeechEngine(this)

        // Request camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        }
    }

    private fun setupML() {
        gestureRepository = GestureRepository(this)
        gestureRepository.loadAllGestures()

        knnClassifier = KNNClassifier(k = 5)
        val samples = gestureRepository.getAllSamples()
        knnClassifier.train(samples)

        // Show how many gestures are loaded
        val count = gestureRepository.getGestureCount()
        if (count == 0) {
            binding.tvStatus.text = "No gestures saved yet — go record some first!"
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

        // Update skeleton overlay
        if (landmarks.isEmpty()) {
            binding.skeletonOverlay.clear()
            binding.tvGesture.text = "Show your hand"
            binding.progressConfidence.progress = 0
            binding.tvConfidence.text = "Confidence: 0%"
            holdFrameCount = 0
            lastDetectedLabel = ""
            return
        }

        // Draw skeleton on screen
        binding.skeletonOverlay.updateLandmarks(landmarks)

        // If KNN has no data skip recognition
        if (knnClassifier.isEmpty()) return

        // Extract features and predict
        val features = FeatureExtractor.extract(landmarks)
        val result = knnClassifier.predict(features)

        // Update UI with current prediction
        binding.tvGesture.text = result.label
        binding.tvConfidence.text = "Confidence: ${result.confidence}%"
        binding.progressConfidence.progress = result.confidence

        // Change confidence bar color based on level
        if (result.confidence >= 70) {
            binding.tvConfidence.setTextColor(
                ContextCompat.getColor(this, R.color.accent)
            )
        } else {
            binding.tvConfidence.setTextColor(
                ContextCompat.getColor(this, R.color.text_secondary)
            )
        }

        // Hold to confirm logic
        if (result.confidence >= 60) {
            if (result.label == lastDetectedLabel) {
                holdFrameCount++

                // Show hold progress to user
                val holdPercent = ((holdFrameCount.toFloat() / HOLD_FRAMES_NEEDED) * 100).toInt()
                binding.progressHold.progress = holdPercent.coerceAtMost(100)

                // Confirmed!
                if (holdFrameCount >= HOLD_FRAMES_NEEDED && !isCooldown) {
                    confirmGesture(result.label, result.confidence)
                }
            } else {
                // New gesture detected — reset hold
                lastDetectedLabel = result.label
                holdFrameCount = 0
                binding.progressHold.progress = 0
            }
        } else {
            // Low confidence — reset
            holdFrameCount = 0
            lastDetectedLabel = ""
            binding.progressHold.progress = 0
        }
    }

    private fun confirmGesture(label: String, confidence: Int) {
        // Start cooldown so word doesn't repeat
        isCooldown = true
        holdFrameCount = 0
        binding.progressHold.progress = 0

        // Add word to sentence
        sentenceBuffer.append("$label ")
        binding.tvSentence.text = sentenceBuffer.toString()

        // Speak it
        speechEngine.speak(label)

        // Flash effect on gesture label
        binding.tvGesture.setTextColor(
            ContextCompat.getColor(this, R.color.accent)
        )

        // Save to history
        gestureRepository.saveToHistory(label, confidence)

        // Show toast
        Toast.makeText(this, "✅ $label", Toast.LENGTH_SHORT).show()

        // End cooldown after 2 seconds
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
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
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
        cameraManager.shutdown()
        speechEngine.shutdown()
    }
}