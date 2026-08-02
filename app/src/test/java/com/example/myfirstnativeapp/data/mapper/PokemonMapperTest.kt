package com.example.myfirstnativeapp.data.mapper

import com.example.myfirstnativeapp.data.remote.dto.NamedApiResourceDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonDetailDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonListItemDto
import com.example.myfirstnativeapp.data.remote.dto.StatSlotDto
import com.example.myfirstnativeapp.data.remote.dto.TypeSlotDto
import com.example.myfirstnativeapp.model.PokemonType
import com.example.myfirstnativeapp.model.StatKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The mapper is where silent bugs live: a wrong unit conversion or a mis-parsed id
 * produces a screen that looks completely normal and is wrong. These run on the JVM
 * with no network.
 *
 * Pikachu's real API values are used as the fixture — height 4, weight 60 — which
 * the Week 1 hardcoded data independently says are 0.4 m and 6.0 kg. Two sources
 * agreeing is the actual check here.
 */
class PokemonMapperTest {

    private fun named(name: String) = NamedApiResourceDto(name = name, url = "")

    private val pikachuDto = PokemonDetailDto(
        id = 25,
        name = "pikachu",
        height = 4,
        weight = 60,
        types = listOf(TypeSlotDto(slot = 1, type = named("electric"))),
        stats = listOf(
            StatSlotDto(baseStat = 35, stat = named("hp")),
            StatSlotDto(baseStat = 55, stat = named("attack")),
            StatSlotDto(baseStat = 90, stat = named("speed")),
        ),
        sprites = null,
    )

    // ---- id extraction ----

    @Test
    fun `extractId reads the id from a trailing-slash url`() {
        val item = PokemonListItemDto("pikachu", "https://pokeapi.co/api/v2/pokemon/25/")
        assertEquals(25, item.extractId())
    }

    @Test
    fun `extractId reads the id without a trailing slash`() {
        val item = PokemonListItemDto("pikachu", "https://pokeapi.co/api/v2/pokemon/25")
        assertEquals(25, item.extractId())
    }

    @Test
    fun `extractId returns null rather than throwing on an unexpected url`() {
        assertNull(PokemonListItemDto("x", "https://pokeapi.co/api/v2/pokemon/abc/").extractId())
        assertNull(PokemonListItemDto("x", "").extractId())
    }

    // ---- units ----

    @Test
    fun `decimetres and hectograms become metres and kilograms`() {
        val pokemon = pikachuDto.toDomain()!!
        assertEquals(0.4, pokemon.heightM, 0.001)
        assertEquals(6.0, pokemon.weightKg, 0.001)
    }

    // ---- types ----

    @Test
    fun `type slots map in order, primary first`() {
        val charizard = pikachuDto.copy(
            id = 6,
            name = "charizard",
            types = listOf(
                // Deliberately out of order — the API is not guaranteed to sort.
                TypeSlotDto(slot = 2, type = named("flying")),
                TypeSlotDto(slot = 1, type = named("fire")),
            ),
        )
        val pokemon = charizard.toDomain()!!
        assertEquals(PokemonType.FIRE, pokemon.primaryType)
        assertEquals(PokemonType.FLYING, pokemon.secondaryType)
    }

    @Test
    fun `an unknown type is dropped rather than crashing`() {
        val withJunk = pikachuDto.copy(
            types = listOf(
                TypeSlotDto(slot = 1, type = named("electric")),
                TypeSlotDto(slot = 2, type = named("quantum")),
            ),
        )
        val pokemon = withJunk.toDomain()!!
        assertEquals(PokemonType.ELECTRIC, pokemon.primaryType)
        assertNull(pokemon.secondaryType)
    }

    @Test
    fun `no recognisable type means no Pokemon`() {
        val typeless = pikachuDto.copy(types = emptyList())
        assertNull(typeless.toDomain())
    }

    // ---- stats and naming ----

    @Test
    fun `stat names map to the enum`() {
        val stats = pikachuDto.toDomain()!!.stats
        assertEquals(listOf(StatKind.HP, StatKind.ATTACK, StatKind.SPEED), stats.map { it.kind })
        assertEquals(90, stats.first { it.kind == StatKind.SPEED }.value)
    }

    @Test
    fun `an unknown stat is dropped`() {
        val withJunk = pikachuDto.copy(
            stats = pikachuDto.stats + StatSlotDto(baseStat = 1, stat = named("luck")),
        )
        assertEquals(3, withJunk.toDomain()!!.stats.size)
    }

    @Test
    fun `the api's lowercase name is capitalised for display`() {
        assertEquals("Pikachu", pikachuDto.toDomain()!!.name)
    }

    /** The domain model builds its own artwork url, so sprites being null is fine. */
    @Test
    fun `imageUrl is derived from the id even with no sprites`() {
        assertEquals(
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png",
            pikachuDto.toDomain()!!.imageUrl,
        )
    }
}
