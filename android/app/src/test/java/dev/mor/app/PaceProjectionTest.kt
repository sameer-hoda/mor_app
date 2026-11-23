package dev.mor.app

import dev.mor.app.ui.paceProjectedKg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Section 4.3: 3 paces x lose/gain, on the 90-day horizon. */
class PaceProjectionTest {

    private val rates = listOf(0.18f, 0.36f, 0.54f)
    private val weeks = 90f / 7f

    @Test
    fun `three paces move the weight by the expected 90-day amount`() {
        for (rate in rates) {
            assertEquals(73f - rate * weeks, paceProjectedKg(73f, "lose", rate), 0.0001f)
        }
    }

    @Test
    fun `loss is gradual to faster and gain mirrors it`() {
        val loss = rates.map { paceProjectedKg(73f, "lose", it) }
        val gain = rates.map { paceProjectedKg(73f, "gain", it) }
        assertTrue(loss[0] > loss[1] && loss[1] > loss[2])
        assertTrue(gain[0] < gain[1] && gain[1] < gain[2])
        assertEquals(73f, loss.zip(gain).map { (a, b) -> (a + b) / 2f }.average().toFloat(), 0.0001f)
    }
}
