package com.example.myfirstnativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstnativeapp.model.PokemonType
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme
import com.example.myfirstnativeapp.ui.theme.color
import com.example.myfirstnativeapp.ui.theme.onColor

/**
 * "Grass" on a rounded chip in that type's colour.
 *
 * A `@Composable` function *is* the widget — there is no class, no `build()`, no
 * `StatelessWidget` to extend. Flutter: this whole file is one small widget.
 *
 * `modifier: Modifier = Modifier` as the last parameter is the Compose convention,
 * and it matters: it lets the caller position this pill without the pill knowing
 * anything about where it sits. A widget that decides its own outer padding cannot
 * be reused.
 */
@Composable
fun TypePill(
    type: PokemonType,
    modifier: Modifier = Modifier,
    // Defaults to the type's own colours, which is right on a neutral surface
    // like a card. On the detail header — which is *itself* painted in the
    // primary type's colour — the primary pill would be colour-on-colour and
    // vanish. That screen overrides these instead of the pill guessing.
    containerColor: Color = type.color,
    contentColor: Color = type.onColor,
) {
    Text(
        text = type.label,
        color = contentColor,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            // ORDER MATTERS, and this is the single biggest trap coming from
            // Flutter. Modifiers apply outside-in: background paints first, then
            // padding is applied *inside* it — so the colour extends past the text.
            //
            // Swap these two lines and the padding lands outside the background,
            // giving a chip that hugs the text with a transparent gap around it.
            //
            // In Flutter this ordering is visible in the tree —
            // Container(color:) wrapping Padding() is obviously different from the
            // reverse. Here both orders are one chained call, and both compile.
            .background(color = containerColor, shape = RoundedCornerShape(percent = 50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Preview
@Composable
private fun TypePillPreview() {
    MyFirstNativeAppTheme {
        TypePill(type = PokemonType.GRASS)
    }
}

/** Electric is the case that proves onColor works — pale yellow needs black text. */
@Preview
@Composable
private fun TypePillElectricPreview() {
    MyFirstNativeAppTheme {
        TypePill(type = PokemonType.ELECTRIC)
    }
}
