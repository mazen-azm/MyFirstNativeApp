package com.example.myfirstnativeapp.data

import com.example.myfirstnativeapp.model.StatKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleDataTest {

    @Test
    fun `ids are unique`() {
        val ids = SampleData.pokemons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every pokemon has all six stats`() {
        SampleData.pokemons.forEach { pokemon ->
            assertEquals(
                "${pokemon.name} is missing stats",
                StatKind.entries.toSet(),
                pokemon.stats.map { it.kind }.toSet(),
            )
        }
    }

    @Test
    fun `the set covers both the one-type and two-type layouts`() {
        assertTrue(SampleData.pokemons.any { it.types.size == 1 })
        assertTrue(SampleData.pokemons.any { it.types.size == 2 })
    }

    @Test
    fun `findById returns the match or null`() {
        assertEquals("Pikachu", SampleData.findById(25)?.name)
        assertNotNull(SampleData.findById(1))
        assertNull(SampleData.findById(999))
    }
}
