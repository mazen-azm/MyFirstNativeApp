package com.example.myfirstnativeapp.data.mapper

import com.example.myfirstnativeapp.data.remote.dto.PokemonDetailDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonListItemDto
import com.example.myfirstnativeapp.model.Pokemon
import com.example.myfirstnativeapp.model.PokemonType
import com.example.myfirstnativeapp.model.Stat
import com.example.myfirstnativeapp.model.StatKind

/**
 * The boundary between "what the server sent" and "what the UI needs".
 *
 * Everything the API does awkwardly is absorbed here: nesting three levels deep,
 * snake_case type names, hectograms, and a list endpoint with no images. None of it
 * reaches a composable.
 *
 * Written as extension functions, which is the Kotlin idiom for mapping — a DTO
 * does not need to know about the domain, and the domain does not need a
 * constructor that takes a DTO. Flutter: ≈ a Dart `extension`, used far more here.
 */

/**
 * `https://pokeapi.co/api/v2/pokemon/25/` → `25`
 *
 * This is a deliberate trade. The list endpoint returns no image, so the choice is
 * one request per Pokémon (21 for a page of 20) or deriving the id locally from a
 * url. Deriving it is worth it — but it buys speed by depending on the *shape* of
 * someone else's url, so it lives in one tested function and returns null rather
 * than throwing when the shape surprises us.
 */
fun PokemonListItemDto.extractId(): Int? =
    url.trimEnd('/').substringAfterLast('/').toIntOrNull()

/**
 * PokéAPI's stat names → our enum. Unknown names return null and get dropped:
 * a stat we cannot render is better ignored than crashed on.
 */
private fun statKindOf(apiName: String): StatKind? = when (apiName) {
    "hp" -> StatKind.HP
    "attack" -> StatKind.ATTACK
    "defense" -> StatKind.DEFENSE
    "special-attack" -> StatKind.SPECIAL_ATTACK
    "special-defense" -> StatKind.SPECIAL_DEFENSE
    "speed" -> StatKind.SPEED
    else -> null
}

/**
 * `"electric"` → [PokemonType.ELECTRIC].
 *
 * `enumValueOf` would work but throws on anything unexpected. A new generation
 * introducing a 19th type should not crash a Pokédex, so this returns null and the
 * caller decides.
 */
private fun pokemonTypeOf(apiName: String): PokemonType? =
    PokemonType.entries.firstOrNull { it.name.equals(apiName, ignoreCase = true) }

/**
 * The full mapping. Returns null when the response cannot make a valid [Pokemon] —
 * which here means "no recognisable type", since the domain model requires one.
 *
 * That is the Step 1 decision paying out: because `primaryType` is non-null in the
 * model, the *mapper* is forced to deal with the missing case, once, instead of
 * every screen checking an empty list forever.
 */
fun PokemonDetailDto.toDomain(): Pokemon? {
    val parsedTypes = types
        .sortedBy { it.slot }
        .mapNotNull { pokemonTypeOf(it.type.name) }

    val primary = parsedTypes.firstOrNull() ?: return null

    return Pokemon(
        id = id,
        name = name.replaceFirstChar { it.uppercase() },
        primaryType = primary,
        secondaryType = parsedTypes.getOrNull(1),
        // The API speaks decimetres and hectograms. The model speaks metres and
        // kilograms, because that is what the screen shows. Converting here is the
        // whole reason the two types are separate.
        heightM = height / 10.0,
        weightKg = weight / 10.0,
        stats = stats.mapNotNull { slot ->
            statKindOf(slot.stat.name)?.let { kind -> Stat(kind, slot.baseStat) }
        },
    )
}
