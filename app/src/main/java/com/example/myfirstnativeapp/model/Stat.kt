package com.example.myfirstnativeapp.model

/**
 * One base stat — "Attack: 84".
 *
 * Flutter: ≈ what `freezed` would generate for you. `data class` is built into
 * the language: equals/hashCode/toString/copy/destructuring come for free.
 */
data class Stat(
    val kind: StatKind,
    val value: Int,
) {
    /**
     * How full the bar should be, 0f..1f — the detail screen draws this directly.
     *
     * It lives here rather than in the composable because it is a fact about the
     * stat, not about how the stat is drawn. The screen decides colour and size;
     * the model decides what the number means.
     */
    val fraction: Float
        get() = (value.toFloat() / MAX_BASE_STAT).coerceIn(0f, 1f)

    companion object {
        /** The highest base stat any Pokémon has (Blissey's HP). */
        const val MAX_BASE_STAT = 255
    }
}

enum class StatKind(val label: String) {
    HP("HP"),
    ATTACK("Attack"),
    DEFENSE("Defense"),
    SPECIAL_ATTACK("Sp. Atk"),
    SPECIAL_DEFENSE("Sp. Def"),
    SPEED("Speed"),
}
