package com.example.myfirstnativeapp.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * `GET /pokemon?limit=20&offset=0`
 *
 * ```json
 * { "count": 1302,
 *   "next": "…?offset=20&limit=20",
 *   "previous": null,
 *   "results": [ { "name": "bulbasaur", "url": "…/pokemon/1/" } ] }
 * ```
 *
 * A DTO is a faithful record of what the server sent — nothing more. It is not the
 * model the UI uses; see the mapper for the crossing point.
 *
 * `next` and `previous` are nullable because the API genuinely sends `null` at the
 * ends of the list. Kotlin makes that impossible to forget: drop the `?` and Moshi
 * throws at runtime on the last page. Flutter: ≈ your `fromJson` model, with
 * `@Json` playing the part of `@JsonKey`.
 */
@JsonClass(generateAdapter = false)
data class PokemonListResponseDto(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonListItemDto>,
)

/**
 * One entry in the list response.
 *
 * Note what is **not** here: an image, a type, a stat. The list endpoint returns a
 * name and a url and nothing else — the architectural fact `PROJECT_PLAN.md` calls
 * out. The id is extracted from [url] and the artwork URL built locally, which is
 * what turns 21 requests into 1.
 */
@JsonClass(generateAdapter = false)
data class PokemonListItemDto(
    val name: String,
    val url: String,
)

/**
 * `GET /pokemon/{id}`
 *
 * Only the fields this app uses are declared. Moshi ignores the rest of the
 * response — and the rest is large: abilities, moves, game indices, held items,
 * a dozen sprite variants. Mirroring all of it would be work that buys nothing.
 */
@JsonClass(generateAdapter = false)
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    /** Decimetres. 4 means 0.4 m — converting is the mapper's job, not this class's. */
    val height: Int,
    /** Hectograms. 60 means 6.0 kg. */
    val weight: Int,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>,
    val sprites: SpritesDto?,
)

/** `{ "slot": 1, "type": { "name": "electric", "url": "…" } }` */
@JsonClass(generateAdapter = false)
data class TypeSlotDto(
    val slot: Int,
    val type: NamedApiResourceDto,
)

/** `{ "base_stat": 35, "effort": 0, "stat": { "name": "hp", "url": "…" } }` */
@JsonClass(generateAdapter = false)
data class StatSlotDto(
    // The API is snake_case; Kotlin is camelCase. @Json bridges the two rather than
    // letting the server's naming convention leak into the codebase.
    @Json(name = "base_stat") val baseStat: Int,
    val stat: NamedApiResourceDto,
)

/**
 * PokéAPI's universal "a thing with a name and a link" shape. It appears in dozens
 * of places, which is exactly why it earns its own type.
 */
@JsonClass(generateAdapter = false)
data class NamedApiResourceDto(
    val name: String,
    val url: String,
)

/**
 * Sprites are deeply nested and almost entirely null.
 *
 * We read them defensively but do not depend on them: [PokemonDetailDto] still
 * carries an `id`, and the mapper builds the artwork URL from that. This is here
 * as a fallback, not as the source of truth.
 */
@JsonClass(generateAdapter = false)
data class SpritesDto(
    val other: OtherSpritesDto?,
)

@JsonClass(generateAdapter = false)
data class OtherSpritesDto(
    @Json(name = "official-artwork") val officialArtwork: OfficialArtworkDto?,
)

@JsonClass(generateAdapter = false)
data class OfficialArtworkDto(
    @Json(name = "front_default") val frontDefault: String?,
)
