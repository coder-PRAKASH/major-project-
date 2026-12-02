package com.gesture.major1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.util.ArrayDeque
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
    private val HOLD_FRAMES_NEEDED = 32

    // Temporal smoothing: do not let a single noisy frame change the gesture.
    private val predictionHistory = ArrayDeque<String>()
    private val SMOOTHING_WINDOW = 7
    private val SMOOTHING_REQUIRED = 5
    private val MIN_MARGIN = 12

    // Cooldown
    private var isCooldown = false
    private var confidenceThreshold = 60
    private var ttsSpeed = 1.0f
    private var numberMode = false
    private var wordMode = false
    private lateinit var wordRepository: com.gesture.major1.ml.WordSequenceRepository
    private lateinit var wordRecognizer: com.gesture.major1.ml.WordSequenceRecognizer
    private val wordFrameBuffer = ArrayDeque<FloatArray>()
    private var lastWordPrediction = ""
    private var wordStableCount = 0
    private val COOLDOWN_MS = 2000L

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)
        LanguageManager.localizeTree(this, binding.root)

        // Setup speech engine first
        speechEngine = SpeechEngine(this)
        speechEngine.setLanguage(LanguageManager.localeFor(this))

        // Setup ML and settings
        setupML()
        wordRepository = com.gesture.major1.ml.WordSequenceRepository(this)
        wordRecognizer = com.gesture.major1.ml.WordSequenceRecognizer(wordRepository)

        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }

        // ISL digit 0 uses the same O-shaped handshape as the letter O.
        // A static 21-landmark classifier cannot distinguish O from 0, so
        // Number Mode interprets that same handshape as the digit 0.
        binding.btnMode.setOnClickListener {
            when {
                !wordMode && !numberMode -> { numberMode = true; binding.btnMode.text = LanguageManager.translated(this, "🔢 Numbers") }
                !wordMode && numberMode -> { numberMode = false; wordMode = true; binding.btnMode.text = LanguageManager.translated(this, "👐 Words") }
                else -> { wordMode = false; numberMode = false; binding.btnMode.text = LanguageManager.translated(this, "🔤 Letters") }
            }
            predictionHistory.clear(); wordFrameBuffer.clear(); holdFrameCount = 0; lastDetectedLabel = ""; lastWordPrediction = ""; wordStableCount = 0
            binding.progressHold.progress = 0; binding.progressConfidence.progress = 0; binding.tvConfidence.text = LanguageManager.translated(this, "Confidence") + ": 0%"
            binding.tvGesture.text = LanguageManager.translated(this, when { wordMode -> "Show an ISL word"; numberMode -> "Show a number"; else -> "Show a letter" })
        }

        // Speak button
        binding.btnSpeak.setOnClickListener {
            val text = sentenceBuffer.toString().trim()
            if (text.isNotEmpty()) {
                speechEngine.speak(text)
            } else {
                Toast.makeText(
                    this,
                    LanguageManager.translated(this, "Nothing to speak yet"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Clear button
        binding.btnClear.setOnClickListener {
            sentenceBuffer.clear()
            predictionHistory.clear()
            holdFrameCount = 0
            lastDetectedLabel = ""
            binding.progressHold.progress = 0
            binding.tvSentence.text = ""
            binding.tvGesture.text = LanguageManager.translated(this, "Show your hand")
            binding.progressConfidence.progress = 0
            binding.tvConfidence.text = LanguageManager.translated(this, "Confidence") + ": 0%"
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

        knnClassifier = KNNClassifier(k = 9)
        val samples = gestureRepository.getAllSamples()
        knnClassifier.train(samples)

        val count = gestureRepository.getGestureCount()
        val trained = gestureRepository.getTrainedGestureCount()
        if (trained == 0) {
            binding.tvStatus.text = LanguageManager.translated(this, "No trained gestures found")
        } else {
            binding.tvStatus.text = "$trained trained / $count " + LanguageManager.translated(this, "gestures")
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
            binding.tvGesture.text = LanguageManager.translated(this, "Show your hand")
            binding.progressConfidence.progress = 0
            binding.tvConfidence.text = LanguageManager.translated(this, "Confidence") + ": 0%"
            holdFrameCount = 0
            lastDetectedLabel = ""
            predictionHistory.clear()
            binding.progressHold.progress = 0
            return
        }

        binding.skeletonOverlay.updateLandmarks(landmarks)

        if (wordMode) {
            processWordFrame(FeatureExtractor.extract(landmarks))
            return
        }

        if (knnClassifier.isEmpty()) return

        val features = FeatureExtractor.extract(landmarks)
        val rawResult = knnClassifier.predict(features)

        // Only feed reasonably confident predictions into the temporal filter.
        val candidateLabel = if (
            rawResult.confidence >= confidenceThreshold &&
            rawResult.margin >= MIN_MARGIN
        ) {
            rawResult.label
        } else {
            "?"
        }

        val modeAwareCandidate = if (numberMode && candidateLabel.equals("O", ignoreCase = true)) {
            "0"
        } else {
            candidateLabel
        }

        if (modeAwareCandidate != "?") {
            predictionHistory.addLast(modeAwareCandidate)
            while (predictionHistory.size > SMOOTHING_WINDOW) {
                predictionHistory.removeFirst()
            }
        } else {
            // A weak frame should not instantly erase a good history, but it
            // should stop confirmation from progressing on this frame.
        }

        val stableLabel = getStableLabel()
        val displayResult = if (stableLabel != null) {
            rawResult.copy(label = stableLabel)
        } else {
            rawResult.copy(label = if (rawResult.confidence >= confidenceThreshold) "Hold steady" else "?")
        }

        binding.tvGesture.text = LanguageManager.translate(this, displayResult.label)
        binding.tvConfidence.text = LanguageManager.translated(this, "Confidence") + ": ${rawResult.confidence}%"
        binding.progressConfidence.progress = rawResult.confidence

        if (rawResult.confidence >= 70) {
            binding.tvConfidence.setTextColor(
                ContextCompat.getColor(this, R.color.accent)
            )
        } else {
            binding.tvConfidence.setTextColor(
                ContextCompat.getColor(this, R.color.text_secondary)
            )
        }

        if (
            rawResult.confidence >= confidenceThreshold &&
            rawResult.margin >= MIN_MARGIN &&
            stableLabel != null
        ) {
            if (stableLabel == lastDetectedLabel) {
                holdFrameCount++

                val holdPercent = ((holdFrameCount.toFloat() /
                        HOLD_FRAMES_NEEDED) * 100).toInt()
                binding.progressHold.progress =
                    holdPercent.coerceAtMost(100)

                if (holdFrameCount >= HOLD_FRAMES_NEEDED && !isCooldown) {
                    confirmGesture(stableLabel, rawResult.confidence)
                }
            } else {
                lastDetectedLabel = stableLabel
                holdFrameCount = 0
                binding.progressHold.progress = 0
            }
        } else {
            holdFrameCount = 0
            lastDetectedLabel = ""
            binding.progressHold.progress = 0
        }
    }

    private fun processWordFrame(features: FloatArray) {
        wordFrameBuffer.addLast(features)
        while (wordFrameBuffer.size > 45) wordFrameBuffer.removeFirst()
        if (wordFrameBuffer.size < 30) {
            binding.tvGesture.text = LanguageManager.translated(this, "Show the word…")
            binding.tvConfidence.text = LanguageManager.translated(this, "Recording movement") + ": ${wordFrameBuffer.size}/45"
            return
        }
        val result = wordRecognizer.predict(wordFrameBuffer.toList()) ?: run {
            binding.tvGesture.text = LanguageManager.translated(this, "Record a word first")
            binding.tvConfidence.text = LanguageManager.translated(this, "No word samples saved")
            return
        }
        binding.tvGesture.text = LanguageManager.translate(this, result.label)
        binding.tvConfidence.text = LanguageManager.translated(this, "Word confidence") + ": ${result.confidence}%"
        binding.progressConfidence.progress = result.confidence
        if (result.label == lastWordPrediction) wordStableCount++ else { lastWordPrediction = result.label; wordStableCount = 0 }
        if (wordStableCount >= 12 && result.confidence >= 60 && !isCooldown) {
            confirmGesture(result.label, result.confidence)
            wordStableCount = 0
            wordFrameBuffer.clear()
        }
    }

    private fun getStableLabel(): String? {
        if (predictionHistory.size < SMOOTHING_REQUIRED) return null

        val counts = predictionHistory.groupingBy { it }.eachCount()
        val best = counts.maxByOrNull { it.value } ?: return null
        return if (best.value >= SMOOTHING_REQUIRED) best.key else null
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

        // Add translated output to the sentence. Keep the original label for analytics/history.
        val outputLabel = LanguageManager.translate(this, label)
        sentenceBuffer.append(outputLabel).append(" ")
        binding.tvSentence.text = sentenceBuffer.toString().trim()

        // Speak in the selected language
        speechEngine.setLanguage(LanguageManager.localeFor(this))
        speechEngine.speak(outputLabel)

        // Flash green
        binding.tvGesture.setTextColor(
            ContextCompat.getColor(this, R.color.accent)
        )

        // Save to history
        gestureRepository.saveToHistory(label, confidence)

        // Toast
        Toast.makeText(this, "✅ ${LanguageManager.translate(this, label)}", Toast.LENGTH_SHORT).show()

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
                    LanguageManager.translated(this, "Camera permission is required"),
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

    override fun onResume() {
        super.onResume()
        LanguageManager.localizeTree(this, binding.root)
    }

}