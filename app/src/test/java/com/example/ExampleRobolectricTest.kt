package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches ML Launcher 1_0`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ML Launcher 1.0", appName)
    }

    @Test
    fun `math evaluator calculates arithmetic cleanly`() {
        assertEquals("360", MathEvaluator.evaluate("24 * 15"))
        assertEquals("14", MathEvaluator.evaluate("2 + 3 * 4"))
        assertEquals("20", MathEvaluator.evaluate("(2 + 3) * 4"))
        assertEquals("2.5", MathEvaluator.evaluate("5 / 2"))
        assertNull(MathEvaluator.evaluate("chrome"))
        assertNull(MathEvaluator.evaluate("10 / 0"))
    }
}
