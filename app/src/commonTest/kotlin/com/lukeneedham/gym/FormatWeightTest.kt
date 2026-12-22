package com.lukeneedham.gym

import com.lukeneedham.gym.ui.format.formatWeight
import com.lukeneedham.gym.ui.format.parseDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FormatWeightTest {

    @Test
    fun aWholeWeightHasNoDecimals() {
        assertEquals("60", formatWeight(60.0))
    }

    @Test
    fun aHalfWeightKeepsItsDecimal() {
        assertEquals("62.5", formatWeight(62.5))
    }

    @Test
    fun aCommaIsADecimalPoint() {
        assertEquals(62.5, parseDecimal("62,5"))
    }

    @Test
    fun textThatIsNotANumberIsNull() {
        assertNull(parseDecimal("heavy"))
    }
}
