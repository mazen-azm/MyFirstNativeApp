package com.example.myfirstnativeapp.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.myfirstnativeapp.model.PokemonType

/**
 * Brand colours for the 18 types.
 *
 * These live in the UI layer, not on the PokemonType enum, so the model stays free
 * of Compose. The link between the two is an *extension property* — Kotlin lets the
 * UI layer add behaviour to a type it does not own, without touching that type.
 * Flutter: ≈ `extension PokemonTypeX on PokemonType { Color get color => ... }`.
 *
 * They are hardcoded rather than taken from MaterialTheme.colorScheme on purpose:
 * a Fire Pokémon must read orange in light mode and in dark mode. Brand colours are
 * exactly the case where following the theme is wrong.
 */

// 0xFF is the alpha byte, and it is not optional. Color(0xEE8130) would be
// transparent — Compose reads the value as ARGB, so an omitted alpha means zero.
private val TypeNormal = Color(0xFFA8A77A)
private val TypeFire = Color(0xFFEE8130)
private val TypeWater = Color(0xFF6390F0)
private val TypeElectric = Color(0xFFF7D02C)
private val TypeGrass = Color(0xFF7AC74C)
private val TypeIce = Color(0xFF96D9D6)
private val TypeFighting = Color(0xFFC22E28)
private val TypePoison = Color(0xFFA33EA1)
private val TypeGround = Color(0xFFE2BF65)
private val TypeFlying = Color(0xFFA98FF3)
private val TypePsychic = Color(0xFFF95587)
private val TypeBug = Color(0xFFA6B91A)
private val TypeRock = Color(0xFFB6A136)
private val TypeGhost = Color(0xFF735797)
private val TypeDragon = Color(0xFF6F35FC)
private val TypeDark = Color(0xFF705746)
private val TypeSteel = Color(0xFFB7B7CE)
private val TypeFairy = Color(0xFFD685AD)

/**
 * The type's brand colour.
 *
 * No `else` branch: `when` over an enum is *exhaustive*, so the compiler proves
 * every type is handled. Add a 19th type and this stops compiling — which is the
 * point. Dart's exhaustive switch on enums does the same thing.
 */
val PokemonType.color: Color
    get() = when (this) {
        PokemonType.NORMAL -> TypeNormal
        PokemonType.FIRE -> TypeFire
        PokemonType.WATER -> TypeWater
        PokemonType.ELECTRIC -> TypeElectric
        PokemonType.GRASS -> TypeGrass
        PokemonType.ICE -> TypeIce
        PokemonType.FIGHTING -> TypeFighting
        PokemonType.POISON -> TypePoison
        PokemonType.GROUND -> TypeGround
        PokemonType.FLYING -> TypeFlying
        PokemonType.PSYCHIC -> TypePsychic
        PokemonType.BUG -> TypeBug
        PokemonType.ROCK -> TypeRock
        PokemonType.GHOST -> TypeGhost
        PokemonType.DRAGON -> TypeDragon
        PokemonType.DARK -> TypeDark
        PokemonType.STEEL -> TypeSteel
        PokemonType.FAIRY -> TypeFairy
    }

/**
 * Black or white text, whichever is actually more readable on [color].
 *
 * Picking white for everything would fail on Electric and Ice, which are pale.
 * The first attempt here was `luminance() > 0.5f`, and a test caught it: Steel
 * (#B7B7CE) sits at 0.48, so a pale lavender-grey got white text.
 *
 * Guessing a threshold was the mistake. This uses the WCAG contrast-ratio formula
 * instead — (lighter + 0.05) / (darker + 0.05) — and simply keeps the winner. No
 * magic number, and it is guaranteed to clear 4.5:1 for *any* colour, because the
 * worst case (luminance 0.179, where the two are equal) still scores 4.58:1.
 */
val PokemonType.onColor: Color
    get() {
        val luminance = color.luminance()
        val againstBlack = (luminance + CONTRAST_OFFSET) / CONTRAST_OFFSET
        val againstWhite = (1f + CONTRAST_OFFSET) / (luminance + CONTRAST_OFFSET)
        return if (againstBlack >= againstWhite) Color.Black else Color.White
    }

/**
 * A subtle wash of the type colour, for the card background behind the artwork.
 *
 * Expressed as alpha over whatever is underneath rather than as a fixed light
 * shade, so it works in both light and dark mode without a second palette.
 */
val PokemonType.cardTint: Color
    get() = color.copy(alpha = CARD_TINT_ALPHA)

/** The 0.05 in the WCAG contrast formula, which keeps pure black from dividing by zero. */
private const val CONTRAST_OFFSET = 0.05f
private const val CARD_TINT_ALPHA = 0.22f
