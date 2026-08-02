package com.example.myfirstnativeapp.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.myfirstnativeapp.model.PokemonType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/**
 * Colour here is pure maths — no Android framework — so these run on the JVM like
 * the model tests.
 *
 * The contrast rule is the part worth pinning. It is computed rather than chosen
 * per type, so a palette tweak could silently make label text unreadable, and
 * nothing on screen would look obviously broken.
 */
class TypeColorTest {

    @Test
    fun `every type has an opaque colour`() {
        PokemonType.entries.forEach { type ->
            assertEquals("${type.label} is not fully opaque", 1f, type.color.alpha, 0.0001f)
        }
    }

    /** The real requirement — WCAG AA for normal text. */
    @Test
    fun `every type label meets 4_5 to 1 contrast`() {
        PokemonType.entries.forEach { type ->
            val ratio = contrastRatio(type.onColor, type.color)
            assertTrue(
                "${type.label}: contrast is %.2f:1, below 4.5:1".format(ratio),
                ratio >= 4.5f,
            )
        }
    }

    /**
     * Regression guard. Steel is the pale lavender-grey that a naive
     * `luminance() > 0.5` threshold got wrong; Dark is comfortably dark.
     */
    @Test
    fun `pale types get black text and dark types get white`() {
        listOf(PokemonType.ELECTRIC, PokemonType.ICE, PokemonType.STEEL).forEach {
            assertEquals("${it.label} should use black text", Color.Black, it.onColor)
        }
        listOf(PokemonType.DARK, PokemonType.DRAGON, PokemonType.FIGHTING).forEach {
            assertEquals("${it.label} should use white text", Color.White, it.onColor)
        }
    }

    @Test
    fun `card tint is translucent so it works on light and dark surfaces`() {
        PokemonType.entries.forEach { type ->
            assertTrue("${type.label} tint should be translucent", type.cardTint.alpha < 1f)
        }
    }

    private fun contrastRatio(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
    }
}
