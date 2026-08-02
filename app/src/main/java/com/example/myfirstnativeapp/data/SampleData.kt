package com.example.myfirstnativeapp.data

import com.example.myfirstnativeapp.model.Pokemon
import com.example.myfirstnativeapp.model.PokemonType
import com.example.myfirstnativeapp.model.Stat
import com.example.myfirstnativeapp.model.StatKind

/**
 * Hardcoded data for Week 1 — real base stats, no network.
 *
 * `object` declares a singleton. Kotlin has no `static`; a single instance of a
 * named object is how you get one. Flutter: ≈ a class with only static members,
 * or a top-level `const` list.
 *
 * TEMPORARY. In Week 2 this is replaced by PokemonRepository backed by PokéAPI.
 * The screens must not care which one they are talking to — that swap is the whole
 * point of the two-week split, so keep the shape of `findById` in mind: it is
 * already the question the API will answer.
 */
object SampleData {

    val pokemons: List<Pokemon> = listOf(
        Pokemon(
            id = 1,
            name = "Bulbasaur",
            primaryType = PokemonType.GRASS,
            secondaryType = PokemonType.POISON,
            heightM = 0.7,
            weightKg = 6.9,
            stats = statsOf(hp = 45, attack = 49, defense = 49, spAtk = 65, spDef = 65, speed = 45),
        ),
        Pokemon(
            id = 4,
            name = "Charmander",
            primaryType = PokemonType.FIRE,
            heightM = 0.6,
            weightKg = 8.5,
            stats = statsOf(hp = 39, attack = 52, defense = 43, spAtk = 60, spDef = 50, speed = 65),
        ),
        Pokemon(
            id = 6,
            name = "Charizard",
            primaryType = PokemonType.FIRE,
            secondaryType = PokemonType.FLYING,
            heightM = 1.7,
            weightKg = 90.5,
            stats = statsOf(hp = 78, attack = 84, defense = 78, spAtk = 109, spDef = 85, speed = 100),
        ),
        Pokemon(
            id = 7,
            name = "Squirtle",
            primaryType = PokemonType.WATER,
            heightM = 0.5,
            weightKg = 9.0,
            stats = statsOf(hp = 44, attack = 48, defense = 65, spAtk = 50, spDef = 64, speed = 43),
        ),
        Pokemon(
            id = 25,
            name = "Pikachu",
            primaryType = PokemonType.ELECTRIC,
            heightM = 0.4,
            weightKg = 6.0,
            stats = statsOf(hp = 35, attack = 55, defense = 40, spAtk = 50, spDef = 50, speed = 90),
        ),
    )

    /**
     * The detail screen receives an id, not a Pokemon — see AppNavigation in Step 6.
     * In Week 2 the body becomes a network call and this signature stays put.
     */
    fun findById(id: Int): Pokemon? = pokemons.find { it.id == id }

    /**
     * A private helper so each entry above reads as data, not as boilerplate.
     * Named arguments at the call site make the six numbers self-describing —
     * Kotlin has them for the same reason Dart does.
     */
    private fun statsOf(
        hp: Int,
        attack: Int,
        defense: Int,
        spAtk: Int,
        spDef: Int,
        speed: Int,
    ): List<Stat> = listOf(
        Stat(StatKind.HP, hp),
        Stat(StatKind.ATTACK, attack),
        Stat(StatKind.DEFENSE, defense),
        Stat(StatKind.SPECIAL_ATTACK, spAtk),
        Stat(StatKind.SPECIAL_DEFENSE, spDef),
        Stat(StatKind.SPEED, speed),
    )
}
