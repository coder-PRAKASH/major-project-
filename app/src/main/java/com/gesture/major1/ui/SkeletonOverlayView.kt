package com.gesture.major1.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class SkeletonOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var landmarks: List<Pair<Float, Float>> = emptyList()

    private val dotPaint = Paint().apply {
        color = Color.parseColor("#00F5C4")
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val linePaint = Paint().apply {
        color = Color.parseColor("#8800F5C4")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }

    private val tipPaint = Paint().apply {
        color = Color.parseColor("#FFB547")
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val connections = listOf(
        0 to 1, 1 to 2, 2 to 3, 3 to 4,
        0 to 5, 5 to 6, 6 to 7, 7 to 8,
        0 to 9, 9 to 10, 10 to 11, 11 to 12,
        0 to 13, 13 to 14, 14 to 15, 15 to 16,
        0 to 17, 17 to 18, 18 to 19, 19 to 20,
        5 to 9, 9 to 13, 13 to 17
    )

    private val tipIndices = setOf(4, 8, 12, 16, 20)

    fun updateLandmarks(newLandmarks: List<Pair<Float, Float>>) {
        landmarks = newLandmarks
        invalidate()
    }

    fun clear() {
        landmarks = emptyList()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (landmarks.isEmpty()) return

        val w = width.toFloat()
        val h = height.toFloat()

        fun getX(lm: Pair<Float, Float>) = (1f - lm.first) * w
        fun getY(lm: Pair<Float, Float>) = lm.second * h

        for ((start, end) in connections) {
            if (start < landmarks.size && end < landmarks.size) {
                canvas.drawLine(
                    getX(landmarks[start]), getY(landmarks[start]),
                    getX(landmarks[end]), getY(landmarks[end]),
                    linePaint
                )
            }
        }

        for (i in landmarks.indices) {
            val x = getX(landmarks[i])
            val y = getY(landmarks[i])
            if (i in tipIndices) {
                canvas.drawCircle(x, y, 12f, tipPaint)
            } else {
                canvas.drawCircle(x, y, 8f, dotPaint)
            }
        }
    }
}