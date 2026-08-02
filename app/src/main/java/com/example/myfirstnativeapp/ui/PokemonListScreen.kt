package com.example.myfirstnativeapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstnativeapp.data.SampleData
import com.example.myfirstnativeapp.model.Pokemon
import com.example.myfirstnativeapp.ui.components.PokemonCard
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme

/**
 * The grid of Pokémon.
 *
 * It takes a plain `List<Pokemon>` and emits ids. It does not know where the list
 * came from and does not know what a tap leads to — which is exactly why Week 2
 * can replace SampleData with a network call without touching this file.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    pokemons: List<Pokemon>,
    onPokemonClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Pokédex") }) },
    ) { innerPadding ->
        LazyVerticalGrid(
            // Flutter: ≈ GridView.builder with a
            // SliverGridDelegateWithFixedCrossAxisCount(crossAxisCount: 2).
            // "Lazy" is the same idea as `.builder` — only visible cells exist.
            columns = GridCells.Fixed(2),

            // contentPadding pads the *scrolling content*, not the viewport, so
            // the first row starts below the bar but still scrolls under it.
            // Modifier.padding() here would instead shrink the scroll area and
            // clip the content at its edge — the difference is visible the moment
            // you scroll.
            contentPadding = PaddingValues(16.dp),

            // Gaps between cells. Doing this with per-cell padding would double up
            // between neighbours and halve at the edges.
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),

            modifier = Modifier.padding(innerPadding),
        ) {
            items(
                items = pokemons,
                // Without a stable key, Compose identifies items by position. Once
                // the list can reorder or grow — Week 2's pagination — that means
                // recycled cells show the wrong data. Flutter: ≈ ValueKey.
                key = { pokemon -> pokemon.id },
            ) { pokemon ->
                PokemonCard(
                    pokemon = pokemon,
                    onClick = { onPokemonClick(pokemon.id) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonListScreenPreview() {
    MyFirstNativeAppTheme {
        PokemonListScreen(
            pokemons = SampleData.pokemons,
            onPokemonClick = {},
        )
    }
}
