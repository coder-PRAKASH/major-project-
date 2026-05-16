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
import com.gesture.major1.databinding.ActivityRecordGestureBinding
import com.gesture.major1.ml.FeatureExtractor
import com.gesture.major1.ml.GestureRepository

class RecordGestureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecordGestureBinding
    private lateinit var cameraManager: CameraManager
    private lateinit var gestureRepository: GestureRepository

    private val recordedSamples = mutableListOf<FloatArray>()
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

        gestureRepository = GestureRepository(this)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnStartRecord.setOnClickListener {
            val name = binding.etGestureName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etGestureName.error = "Please enter gesture name"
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
        binding.tvStatus.text = "Get ready: $countdown"

        val countdownHandler = Handler(Looper.getMainLooper())
        val countdownRunnable = object : Runnable {
            override fun run() {
                countdown--
                if (countdown > 0) {
                    binding.tvStatus.text = "Get ready: $countdown"
                    countdownHandler.postDelayed(this, 1000)
                } else {
                    binding.tvStatus.text = "HOLD YOUR GESTURE NOW!"
                    startSampling(gestureName)
                }
            }
        }
        countdownHandler.postDelayed(countdownRunnable, 1000)
    }

    private fun startSampling(gestureName: String) {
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
                        binding.tvSampleCount.text = "$progress / $SAMPLES_NEEDED samples"
                        binding.tvStatus.text = "Recording… $percent%"
                    }
                    samplingHandler.postDelayed(this, 50)
                } else {
                    finishRecording(gestureName)
                }
            }
        }
        samplingHandler.post(samplingRunnable)
    }

    private fun finishRecording(gestureName: String) {
        isRecording = false
        gestureRepository.savePersonalGesture(gestureName, recordedSamples)
        binding.tvStatus.text = "✅ Gesture '${gestureName.uppercase()}' saved!"
        binding.progressRecording.progress = 100
        binding.tvSampleCount.text = "100 / 100 samples"
        Toast.makeText(this, "Gesture saved successfully!", Toast.LENGTH_LONG).show()

        Handler(Looper.getMainLooper()).postDelayed({
            binding.btnStartRecord.isEnabled = true
            binding.etGestureName.isEnabled = true
            binding.etGestureName.text?.clear()
            binding.progressRecording.progress = 0
            binding.tvSampleCount.text = "0 / 100 samples"
            binding.tvStatus.text = "Ready to record another"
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
}