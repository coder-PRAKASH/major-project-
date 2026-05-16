package com.gesture.major1.mediapipe

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker.HandLandmarkerOptions

class HandLandmarkProcessor(
    context: Context,
    private val onLandmarksDetected: (List<Pair<Float, Float>>) -> Unit
) {
    private val handLandmarker: HandLandmarker

    init {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("hand_landmarker.task")
            .build()

        val options = HandLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.5f)
            .setMinHandPresenceConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setRunningMode(RunningMode.IMAGE)
            .build()

        handLandmarker = HandLandmarker.createFromOptions(context, options)
    }

    fun processFrame(imageProxy: ImageProxy) {
        try {
            val bitmap = imageProxy.toBitmap()
            val rotated = rotateBitmap(
                bitmap,
                imageProxy.imageInfo.rotationDegrees.toFloat()
            )
            val mpImage = BitmapImageBuilder(rotated).build()
            val result = handLandmarker.detect(mpImage)

            if (result.landmarks().isNotEmpty()) {
                val landmarks = result.landmarks()[0].map { lm ->
                    Pair(lm.x(), lm.y())
                }
                onLandmarksDetected(landmarks)
            } else {
                onLandmarksDetected(emptyList())
            }
        } catch (e: Exception) {
            onLandmarksDetected(emptyList())
        } finally {
            imageProxy.close()
        }
    }

    private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(
            bitmap, 0, 0,
            bitmap.width, bitmap.height,
            matrix, true
        )
    }

    fun close() {
        handLandmarker.close()
    }
}