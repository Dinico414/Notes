package com.xenonware.notes

import com.xenonware.notes.util.sketch.snapZoomToDetents
import org.junit.Assert.assertEquals
import org.junit.Test

class ZoomSnapTest {

    private val detents = listOf(1f)
    private val threshold = 0.06f
    private val min = 0.5f
    private val max = 4f

    private fun snap(raw: Float, current: Float) =
        snapZoomToDetents(
            rawScale = raw,
            currentScale = current,
            detents = detents,
            threshold = threshold,
            min = min,
            max = max
        )

    @Test
    fun `pinch approaching 100 percent from above sticks to it`() {
        assertEquals(1f, snap(raw = 1.04f, current = 1.2f), 0.0001f)
    }

    @Test
    fun `pinch approaching 100 percent from below sticks to it`() {
        assertEquals(1f, snap(raw = 0.96f, current = 0.8f), 0.0001f)
    }

    @Test
    fun `pinch far from 100 percent is left untouched`() {
        assertEquals(1.3f, snap(raw = 1.3f, current = 1.5f), 0.0001f)
        assertEquals(0.7f, snap(raw = 0.7f, current = 0.6f), 0.0001f)
    }

    @Test
    fun `a resting detent keeps the scale locked while the gesture stays near it`() {
        assertEquals(1f, snap(raw = 1.02f, current = 1f), 0.0001f)
        assertEquals(1f, snap(raw = 0.98f, current = 1f), 0.0001f)
    }

    @Test
    fun `a resting detent releases so the user can keep zooming in`() {
        assertEquals(1.4f, snap(raw = 1.4f, current = 1f), 0.0001f)
    }

    @Test
    fun `a resting detent releases so the user can keep zooming out`() {
        assertEquals(0.6f, snap(raw = 0.6f, current = 1f), 0.0001f)
    }

    @Test
    fun `snapped scale is still clamped to the zoom range`() {
        assertEquals(max, snap(raw = 9f, current = 1f), 0.0001f)
        assertEquals(min, snap(raw = 0.01f, current = 1f), 0.0001f)
    }

    @Test
    fun `detents outside the zoom range are ignored`() {
        val result = snapZoomToDetents(
            rawScale = 1.04f,
            currentScale = 1.2f,
            detents = listOf(2f),
            threshold = threshold,
            min = min,
            max = max
        )
        assertEquals(1.04f, result, 0.0001f)
    }

    @Test
    fun `snapping is disabled when no detents are supplied`() {
        val result = snapZoomToDetents(
            rawScale = 1.04f,
            currentScale = 1.2f,
            detents = emptyList(),
            threshold = threshold,
            min = min,
            max = max
        )
        assertEquals(1.04f, result, 0.0001f)
    }
}
