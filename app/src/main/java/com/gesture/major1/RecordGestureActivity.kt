package com.gesture.major1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.gesture.major1.camera.CameraManager
import com.gesture.major1.databinding.ActivityRecordGestureBinding
import com.gesture.major1.ml.FeatureExtractor
import com.gesture.major1.ml.GestureRepository

class RecordGestureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecordGestureBinding
    private lateinit var cameraManager: CameraManager
    private lateinit var gestureRepository: GestureRepository
    private lateinit var wordRepository: com.gesture.major1.ml.WordSequenceRepository

    private val recordedSamples = mutableListOf<FloatArray>()
    private val recordedWordFrames = mutableListOf<FloatArray>()
    private var wordRecordingMode = false
    private val wordLabels = listOf("HELLO","YES","NO","HELP","WATER","FOOD","PAIN","TOILET","MEDICINE","THANK YOU","SORRY","STOP","PLEASE","COME","GO","HOME","HOSPITAL","EMERGENCY","GOOD","BAD")
    private var isRecording = false
    private var currentLandmarks: List<Pair<Float, Float>> = emptyList()
    private val SAMPLES_NEEDED = 100

    companion object {
        private const val CAMERA_PERMISSION_CODE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordGestureBinding.inflate(layoutInflater)
        setContentView(binding.root)
        LanguageManager.localizeTree(this, binding.root)

        gestureRepository = GestureRepository(this)
        wordRepository = com.gesture.major1.ml.WordSequenceRepository(this)

        binding.btnBack.setOnClickListener { finish() }

        val islLabels = listOf(
            "A","B","C","D","E","F","G","H","I","J","K","L","M",
            "N","O","P","Q","R","S","T","U","V","W","X","Y","Z",
            "0","1","2","3","4","5","6","7","8","9","CUSTOM GESTURE"
        )
        val wordLabels = listOf(
            "HELLO","YES","NO","HELP","WATER","FOOD","PAIN","TOILET","MEDICINE","THANK YOU",
            "SORRY","STOP","PLEASE","COME","GO","HOME","HOSPITAL","EMERGENCY","GOOD","BAD",
            "CUSTOM WORD / PHRASE"
        )
        var currentLabels = islLabels

        fun setupLabelSpinner(labels: List<String>) {
            currentLabels = labels
            val displayLabels = labels.map { label ->
                if (label.length <= 2 && label.all { it.isLetterOrDigit() }) label
                else LanguageManager.translate(this, label)
            }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayLabels)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerIslLabel.adapter = adapter
        }

        setupLabelSpinner(islLabels)
        binding.spinnerIslLabel.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selected = currentLabels.getOrNull(position) ?: return
                if (selected == "CUSTOM GESTURE" || selected == "CUSTOM WORD / PHRASE") {
                    binding.etGestureName.text?.clear()
                    binding.etGestureName.hint = LanguageManager.translated(this@RecordGestureActivity, "Gesture meaning / word / phrase")
                    binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "Record the meaning you want the phone to speak.")
                } else {
                    binding.etGestureName.setText(selected)
                    binding.etGestureName.hint = LanguageManager.translated(this@RecordGestureActivity, "Gesture meaning / word / phrase")
                }
            }
        })

        binding.btnWordMode.setOnClickListener {
            wordRecordingMode = !wordRecordingMode
            setupLabelSpinner(if (wordRecordingMode) wordLabels else islLabels)
            binding.btnWordMode.text = LanguageManager.translated(
                this,
                if (wordRecordingMode) "🎬 Word Video Mode" else "🔤 Letter / Number Mode"
            )
            binding.tvStatus.text = LanguageManager.translated(
                this,
                if (wordRecordingMode) "Select a word or custom phrase, then record its full sign movement"
                else "Select an ISL sign or choose Custom Gesture and enter its meaning"
            )
        }

        binding.btnStartRecord.setOnClickListener {
            val name = binding.etGestureName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etGestureName.error = LanguageManager.translated(this, "Gesture meaning / word / phrase")
                return@setOnClickListener
            }
            if (!isRecording) {
                startCountdownAndRecord(name)
            }
        }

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

    private fun startCamera() {
        cameraManager = CameraManager(
            context = this,
            previewView = binding.previewView,
            onLandmarksDetected = { landmarks ->
                currentLandmarks = landmarks
                runOnUiThread {
                    binding.skeletonOverlay.updateLandmarks(landmarks)
                }
            }
        )
        cameraManager.startCamera()
    }

    private fun startCountdownAndRecord(gestureName: String) {
        isRecording = true
        recordedSamples.clear()
        binding.btnStartRecord.isEnabled = false
        binding.etGestureName.isEnabled = false

        var countdown = 3
        binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "Get ready") + ": $countdown"

        val countdownHandler = Handler(Looper.getMainLooper())
        val countdownRunnable = object : Runnable {
            override fun run() {
                countdown--
                if (countdown > 0) {
                    binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "Get ready") + ": $countdown"
                    countdownHandler.postDelayed(this, 1000)
                } else {
                    binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "HOLD YOUR GESTURE NOW!")
                    startSampling(gestureName)
                }
            }
        }
        countdownHandler.postDelayed(countdownRunnable, 1000)
    }

    private fun startSampling(gestureName: String) {
        if (wordRecordingMode) {
            startWordSampling(gestureName)
            return
        }
        val samplingHandler = Handler(Looper.getMainLooper())
        val samplingRunnable = object : Runnable {
            override fun run() {
                if (recordedSamples.size < SAMPLES_NEEDED) {
                    if (currentLandmarks.size >= 21) {
                        val features = FeatureExtractor.extract(currentLandmarks)
                        recordedSamples.add(features)

                        val progress = recordedSamples.size
                        val percent = (progress.toFloat() / SAMPLES_NEEDED * 100).toInt()
                        binding.progressRecording.progress = percent
                        binding.tvSampleCount.text = "$progress / $SAMPLES_NEEDED " + LanguageManager.translated(this@RecordGestureActivity, "samples")
                        binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "Recording") + "… $percent%"
                    }
                    samplingHandler.postDelayed(this, 50)
                } else {
                    finishRecording(gestureName)
                }
            }
        }
        samplingHandler.post(samplingRunnable)
    }

    private fun startWordSampling(gestureName: String) {
        recordedWordFrames.clear()
        val samplingHandler = Handler(Looper.getMainLooper())
        val start = System.currentTimeMillis()
        val samplingRunnable = object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - start
                if (elapsed < 3000) {
                    if (currentLandmarks.size >= 21) recordedWordFrames.add(FeatureExtractor.extract(currentLandmarks))
                    val percent = ((elapsed.toFloat() / 3000f) * 100f).toInt().coerceAtMost(100)
                    binding.progressRecording.progress = percent
                    binding.tvSampleCount.text = "${recordedWordFrames.size} " + LanguageManager.translated(this@RecordGestureActivity, "frames") + " / 3 sec"
                    binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "Perform the complete sign") + ": ${LanguageManager.translate(this@RecordGestureActivity, gestureName)}…"
                    samplingHandler.postDelayed(this, 67)
                } else {
                    if (recordedWordFrames.size >= 20) {
                        wordRepository.save(gestureName, recordedWordFrames)
                        binding.tvStatus.text = "✅ " + LanguageManager.translated(this@RecordGestureActivity, "Word saved") + ": ${LanguageManager.translate(this@RecordGestureActivity, gestureName)}"
                        binding.progressRecording.progress = 100
                        binding.tvSampleCount.text = "${recordedWordFrames.size} " + LanguageManager.translated(this@RecordGestureActivity, "frames saved")
                        Toast.makeText(this@RecordGestureActivity, LanguageManager.translated(this@RecordGestureActivity, "ISL word video template saved!"), Toast.LENGTH_LONG).show()
                    } else {
                        binding.tvStatus.text = "❌ " + LanguageManager.translated(this@RecordGestureActivity, "Not enough hand frames. Try again with your hand visible.")
                    }
                    isRecording = false
                    Handler(Looper.getMainLooper()).postDelayed({
                        binding.btnStartRecord.isEnabled = true
                        binding.etGestureName.isEnabled = true
                        binding.progressRecording.progress = 0
                        binding.tvSampleCount.text = "0 frames"
                        recordedWordFrames.clear()
                    }, 1800)
                }
            }
        }
        samplingHandler.post(samplingRunnable)
    }

    private fun finishRecording(gestureName: String) {
        isRecording = false
        gestureRepository.savePersonalGesture(gestureName, recordedSamples)
        binding.tvStatus.text = "✅ " + LanguageManager.translated(this@RecordGestureActivity, "Gesture saved") + ": ${LanguageManager.translate(this@RecordGestureActivity, gestureName)}"
        binding.progressRecording.progress = 100
        binding.tvSampleCount.text = "100 / 100 " + LanguageManager.translated(this@RecordGestureActivity, "samples")
        Toast.makeText(this, LanguageManager.translated(this, "Gesture saved successfully!"), Toast.LENGTH_LONG).show()

        Handler(Looper.getMainLooper()).postDelayed({
            binding.btnStartRecord.isEnabled = true
            binding.etGestureName.isEnabled = true
            binding.etGestureName.text?.clear()
            binding.progressRecording.progress = 0
            binding.tvSampleCount.text = "0 / 100 " + LanguageManager.translated(this@RecordGestureActivity, "samples")
            binding.tvStatus.text = LanguageManager.translated(this@RecordGestureActivity, "Select another ISL sign or choose Custom Gesture")
            recordedSamples.clear()
        }, 2000)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::cameraManager.isInitialized) cameraManager.shutdown()
    }

    override fun onResume() {
        super.onResume()
        LanguageManager.localizeTree(this, binding.root)
    }

}