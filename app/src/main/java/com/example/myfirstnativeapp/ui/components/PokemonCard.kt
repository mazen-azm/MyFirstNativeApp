package com.example.myfirstnativeapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myfirstnativeapp.data.SampleData
import com.example.myfirstnativeapp.model.Pokemon
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme
import com.example.myfirstnativeapp.ui.theme.cardTint

/**
 * One Pokémon in the grid: number, name, type pills, artwork, tinted by type.
 *
 * Note what this does NOT take: a NavController. It emits [onClick] and lets the
 * caller decide what that means. A card that navigates by itself cannot be
 * previewed, cannot be tested, and cannot be reused on another screen — the same
 * reason you would not pass a BuildContext down into a leaf widget.
 */
@Composable
fun PokemonCard(
    pokemon: Pokemon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = pokemon.primaryType.cardTint),
    ) {
        // Box stacks children on top of each other — Flutter: ≈ Stack.
        // Alignment on a child is ≈ Align; there is no Positioned equivalent
        // needed here because we only want corners.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(CARD_HEIGHT),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = pokemon.number,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = pokemon.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // A plain forEach — no `builder`, no `.toList()`, no spread.
                    // Composables emit into the layout as they are called.
                    pokemon.types.forEach { type -> TypePill(type = type) }
                }
            }

            AsyncImage(
                model = pokemon.imageUrl,
                // Null because the name is already written next to it — announcing
                // the picture again would just make a screen reader repeat itself.
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(ARTWORK_SIZE),
            )
        }
    }
}

private val CARD_HEIGHT = 150.dp
private val ARTWORK_SIZE = 76.dp

/**
 * Previews render inside Android Studio without building or launching the app —
 * this is your fast iteration loop here, standing in for hot reload.
 *
 * Note the preview can construct a card at all *because* PokemonCard takes a
 * lambda instead of a NavController. Design for previewability and you get
 * testability for free.
 */
@Preview(showBackground = true, widthDp = 200)
@Composable
private fun PokemonCardPreview() {
    MyFirstNativeAppTheme {
        PokemonCard(pokemon = SampleData.pokemons.first(), onClick = {})
    }
}

/** Charizard — the two-type case that breaks a layout built for one. */
@Preview(showBackground = true, widthDp = 200)
@Composable
private fun PokemonCardTwoTypesPreview() {
    MyFirstNativeAppTheme {
        PokemonCard(pokemon = SampleData.findById(6)!!, onClick = {})
    }
}
