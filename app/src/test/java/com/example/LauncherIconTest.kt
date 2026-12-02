package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LauncherIconTest {
    @Test
    fun shieldHasClearanceInsideAdaptiveIcon() {
        val app = RuntimeEnvironment.getApplication()
        val visibleSize = 72
        val minMargin = 9

        for (resource in listOf(R.mipmap.ic_launcher, R.mipmap.ic_launcher_round)) {
            val icon = app.getDrawable(resource) as AdaptiveIconDrawable
            val bitmap = Bitmap.createBitmap(visibleSize, visibleSize, Bitmap.Config.ARGB_8888)
            icon.setBounds(0, 0, visibleSize, visibleSize)
            icon.draw(Canvas(bitmap))

            val crest = Rect()
            for (y in 0 until visibleSize) {
                for (x in 0 until visibleSize) {
                    val pixel = bitmap.getPixel(x, y)
                    if (Color.alpha(pixel) > 220 && Color.red(pixel) > 160 &&
                        Color.green(pixel) > 160 && Color.blue(pixel) > 160
                    ) {
                        crest.union(x, y, x + 1, y + 1)
                    }
                }
            }
            assertTrue("The shield must be visible", crest.height() >= (visibleSize * .6).roundToInt())
            assertTrue("Keep the shield away from the launcher mask: $crest",
                crest.left >= minMargin && crest.top >= minMargin &&
                    crest.right <= visibleSize - minMargin && crest.bottom <= visibleSize - minMargin)
            bitmap.recycle()
        }
    }
}
