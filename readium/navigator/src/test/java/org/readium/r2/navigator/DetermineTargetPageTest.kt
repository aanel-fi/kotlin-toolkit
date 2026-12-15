/*
 * Copyright 2026 Readium Foundation. All rights reserved.
 * Use of this source code is governed by the BSD-style license
 * available in the top-level LICENSE file of the project.
 */

package org.readium.r2.navigator

import kotlin.test.assertEquals
import org.junit.Test

class DetermineTargetPageTest {

    // A 1080 px wide page at density 2.625: 25 dp and 400 dp/s.
    private val width = 1080
    private val flingDistance = 65
    private val minimumVelocity = 1050

    private fun target(initialVelocity: Int, currentVelocity: Int, deltaX: Int, pageWidth: Int = width) =
        determineTargetPage(
            currentPage = 5,
            initialVelocity = initialVelocity,
            currentVelocity = currentVelocity,
            deltaX = deltaX,
            flingDistance = flingDistance,
            minimumVelocity = minimumVelocity,
            pageWidth = pageWidth
        )

    @Test
    fun `a drag past half the page that ends with no velocity turns in the drag direction`() {
        assertEquals(4, target(initialVelocity = 2159, currentVelocity = 0, deltaX = 648))
        assertEquals(4, target(initialVelocity = 2160, currentVelocity = 0, deltaX = 648))
        assertEquals(6, target(initialVelocity = -2159, currentVelocity = 0, deltaX = -648))
    }

    @Test
    fun `a drag with no velocity at all turns when it passes half the page`() {
        assertEquals(4, target(initialVelocity = 0, currentVelocity = 0, deltaX = 541))
        assertEquals(5, target(initialVelocity = 0, currentVelocity = 0, deltaX = 540))
        assertEquals(4, target(initialVelocity = 0, currentVelocity = 500, deltaX = 648))
        assertEquals(5, target(initialVelocity = 0, currentVelocity = 500, deltaX = 300))
    }

    @Test
    fun `a flick back after a drag past half the page stays on the page`() {
        assertEquals(5, target(initialVelocity = 0, currentVelocity = -2000, deltaX = 648))
        assertEquals(5, target(initialVelocity = 0, currentVelocity = 2000, deltaX = -648))
    }

    @Test
    fun `a slow movement back at the release does not cancel a drag past half the page`() {
        assertEquals(4, target(initialVelocity = 0, currentVelocity = -300, deltaX = 648))
        assertEquals(4, target(initialVelocity = 0, currentVelocity = -1050, deltaX = 648))
        assertEquals(5, target(initialVelocity = 0, currentVelocity = -1051, deltaX = 648))
    }

    @Test
    fun `a fling turns in the direction of the release velocity`() {
        assertEquals(4, target(initialVelocity = 2159, currentVelocity = 2160, deltaX = 648))
        assertEquals(6, target(initialVelocity = -2000, currentVelocity = -2000, deltaX = -100))
    }

    @Test
    fun `a reversed drag stays on the page, however far it went`() {
        assertEquals(5, target(initialVelocity = 2159, currentVelocity = -1500, deltaX = 648))
        assertEquals(5, target(initialVelocity = -2159, currentVelocity = 300, deltaX = -900))
    }

    @Test
    fun `a short drag that is not a fling stays on the page`() {
        assertEquals(5, target(initialVelocity = 2159, currentVelocity = 0, deltaX = 300))
        assertEquals(5, target(initialVelocity = 2159, currentVelocity = 500, deltaX = 300))
        assertEquals(5, target(initialVelocity = 2159, currentVelocity = 2160, deltaX = 60))
    }

    @Test
    fun `with no page width only a fling turns`() {
        assertEquals(5, target(initialVelocity = 2159, currentVelocity = 0, deltaX = 648, pageWidth = 0))
        assertEquals(4, target(initialVelocity = 2159, currentVelocity = 2160, deltaX = 648, pageWidth = 0))
    }
}
