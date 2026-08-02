package com.example.myfirstnativeapp.model

/**
 * The 18 Pokémon types.
 *
 * Flutter: ≈ a Dart `enum` plus an `extension` that adds a `label` getter.
 * Kotlin lets an enum take constructor parameters, so both live in one place.
 *
 * Note there is no colour here, and no Compose import. This is the domain layer —
 * it must stay usable without a UI. The colour for each type is added in the UI
 * layer (ui/theme), where colours belong.
 */
enum class PokemonType(val label: String) {
    NORMAL("Normal"),
    FIRE("Fire"),
    WATER("Water"),
    ELECTRIC("Electric"),
    GRASS("Grass"),
    ICE("Ice"),
    FIGHTING("Fighting"),
    POISON("Poison"),
    GROUND("Ground"),
    FLYING("Flying"),
    PSYCHIC("Psychic"),
    BUG("Bug"),
    ROCK("Rock"),
    GHOST("Ghost"),
    DRAGON("Dragon"),
    DARK("Dark"),
    STEEL("Steel"),
    FAIRY("Fairy"),
}
