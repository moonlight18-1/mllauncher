package com.example

import com.example.model.AppItem
import com.example.model.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun mathEvaluator_calculatesArithmeticCorrectly() {
        assertEquals("360", MathEvaluator.evaluate("24 * 15"))
        assertEquals("14", MathEvaluator.evaluate("2 + 3 * 4"))
        assertEquals("20", MathEvaluator.evaluate("(2 + 3) * 4"))
        assertEquals("2.5", MathEvaluator.evaluate("5 / 2"))
        assertEquals("2", MathEvaluator.evaluate("17 % 5"))
        assertNull(MathEvaluator.evaluate("chrome"))
        assertNull(MathEvaluator.evaluate("10 / 0"))
        assertNull(MathEvaluator.evaluate(""))
    }

    @Test
    fun appItem_usesCustomLabelAndIndexChar() {
        val item = AppItem(
            packageName = "com.example.notes",
            activityName = "com.example.notes.Main",
            label = "Notes",
            customLabel = "Work Pad"
        )
        assertEquals("Work Pad", item.displayName)
        assertEquals('W', item.indexChar)

        val numericItem = AppItem(
            packageName = "com.example.one",
            activityName = "com.example.one.Main",
            label = "1Password"
        )
        assertEquals('#', numericItem.indexChar)
    }
}
