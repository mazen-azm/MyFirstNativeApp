package com.example.myfirstnativeapp.model

import java.util.Locale

/**
 * A Pokémon, shaped for the UI — not for any API.
 *
 * Flutter: ≈ your model class, but `data class` generates equals/hashCode/
 * toString/copy/destructuring, so there is no `freezed` and no code generation.
 *
 * Every field is `val` (Dart's `final`). An instance never changes; you make a
 * changed copy with `copy(name = "…")`. Compose relies on this: it compares old
 * and new values to decide what to redraw, and a mutable object breaks that
 * comparison.
 *
 * Units are kg and metres — what the screen shows. PokéAPI actually returns
 * hectograms and decimetres; converting them is the mapper's job in Week 2, not
 * this class's. An API's quirks must not leak into the domain model.
 */
data class Pokemon(
    val id: Int,
    val name: String,
    /**
     * A Pokémon always has one type and sometimes a second. Modelling it as
     * `primaryType` + a nullable `secondaryType` — rather than `List<PokemonType>`
     * — means "a Pokémon with no type" cannot be constructed at all. The compiler
     * enforces it, so the card and the header never need an empty-list check.
     */
    val primaryType: PokemonType,
    val secondaryType: PokemonType? = null,
    val heightM: Double,
    val weightKg: Double,
    val stats: List<Stat>,
) {
    /** One or two types, ready to render. `listOfNotNull` drops the null. */
    val types: List<PokemonType>
        get() = listOfNotNull(primaryType, secondaryType)

    /**
     * "#001" — a computed property (Dart: a `get` with no backing field).
     *
     * `Locale.ROOT` is not optional here: `format` defaults to the device locale,
     * and on an Arabic device that renders 001 as ٠٠١. A Pokédex number is an
     * identifier, not a quantity, so it must always use Latin digits.
     */
    val number: String
        get() = "#%03d".format(Locale.ROOT, id)

    /**
     * Built from the id rather than stored.
     *
     * This is a real design decision, not a shortcut: PokéAPI's list endpoint
     * returns names and urls but no images. Deriving the url locally turns
     * 21 network requests into 1. See PROJECT_PLAN.md.
     */
    val imageUrl: String
        get() = "$ARTWORK_BASE_URL/$id.png"

    private companion object {
        const val ARTWORK_BASE_URL =
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"
    }
}
