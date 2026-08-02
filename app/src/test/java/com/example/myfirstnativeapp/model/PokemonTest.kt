package com.example.myfirstnativeapp.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

/**
 * Runs on the JVM (src/test), not on a device — Flutter: ≈ `test/`, not
 * `integration_test/`. Milliseconds, no emulator.
 */
class PokemonTest {

    private val bulbasaur = Pokemon(
        id = 1,
        name = "Bulbasaur",
        primaryType = PokemonType.GRASS,
        secondaryType = PokemonType.POISON,
        heightM = 0.7,
        weightKg = 6.9,
        stats = listOf(Stat(StatKind.HP, 45), Stat(StatKind.SPEED, 45)),
    )

    private val charmander = bulbasaur.copy(
        id = 4,
        name = "Charmander",
        primaryType = PokemonType.FIRE,
        secondaryType = null,
    )

    @Test
    fun `number is zero-padded to three digits`() {
        assertEquals("#001", bulbasaur.number)
        assertEquals("#004", charmander.number)
    }

    @Test
    fun `number uses Latin digits even on a non-Latin default locale`() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG"))
            assertEquals("#001", bulbasaur.number)
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun `types drops a null secondary type`() {
        assertEquals(listOf(PokemonType.GRASS, PokemonType.POISON), bulbasaur.types)
        assertEquals(listOf(PokemonType.FIRE), charmander.types)
    }

    @Test
    fun `imageUrl is derived from the id`() {
        assertEquals(
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png",
            bulbasaur.imageUrl,
        )
    }

    @Test
    fun `stat fraction is the value over the maximum base stat`() {
        assertEquals(45f / 255f, Stat(StatKind.HP, 45).fraction, 0.0001f)
        assertEquals(1f, Stat(StatKind.HP, 999).fraction, 0.0001f)
    }
}
