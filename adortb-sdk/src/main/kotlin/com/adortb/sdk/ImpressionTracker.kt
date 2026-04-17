package com.adortb.sdk

import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver

class ImpressionTracker(
    private val view: View,
    private val visibilityThreshold: Float = 0.5f,
    private val durationMs: Long = 1000L,
    private val onViewable: () -> Unit
) {
    private var startTime: Long = 0L
    private var hasFired = false
    private val checkRect = Rect()
    private val visibleRect = Rect()

    private val drawListener = ViewTreeObserver.OnDrawListener {
        if (!hasFired) checkVisibility()
    }

    fun start() {
        view.viewTreeObserver.addOnDrawListener(drawListener)
    }

    fun stop() {
        try {
            view.viewTreeObserver.removeOnDrawListener(drawListener)
        } catch (_: Exception) {}
    }

    private fun checkVisibility() {
        if (!view.isShown) {
            startTime = 0L
            return
        }

        view.getDrawingRect(checkRect)
        val isVisible = view.getLocalVisibleRect(visibleRect)

        if (!isVisible) {
            startTime = 0L
            return
        }

        val totalArea = checkRect.width() * checkRect.height()
        if (totalArea == 0) return

        val visibleArea = visibleRect.width() * visibleRect.height()
        val ratio = visibleArea.toFloat() / totalArea

        if (ratio >= visibilityThreshold) {
            if (startTime == 0L) {
                startTime = System.currentTimeMillis()
            } else if (System.currentTimeMillis() - startTime >= durationMs) {
                hasFired = true
                stop()
                view.post { onViewable() }
            }
        } else {
            startTime = 0L
        }
    }
}
