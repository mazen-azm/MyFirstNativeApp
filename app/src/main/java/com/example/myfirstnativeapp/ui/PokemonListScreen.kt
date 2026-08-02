package com.example.myfirstnativeapp.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstnativeapp.data.SampleData
import com.example.myfirstnativeapp.model.Pokemon
import com.example.myfirstnativeapp.model.PokemonType
import com.example.myfirstnativeapp.ui.components.PokemonCard
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme

/**
 * The grid of Pokémon, with a search field and type filter.
 *
 * This composable exists to **own state**. It computes what should be shown and
 * hands plain values to [PokemonListContent], which owns nothing.
 *
 * That split is the point. Week 2 replaces the three `remember` calls below with a
 * ViewModel and a StateFlow, and [PokemonListContent] — the part that actually
 * draws anything — does not change.
 */
@Composable
fun PokemonListScreen(
    pokemons: List<Pokemon>,
    onPokemonClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // `by` delegation lets you read and assign the value directly instead of
    // `query.value`. Flutter: ≈ a field plus setState — except Compose tracks
    // which composables *read* this, and recomposes only those.
    //
    // rememberSaveable, not remember: `remember` survives recomposition but dies
    // when the Activity is recreated — which rotation does. Typing a search term
    // and rotating the phone would clear it. Flutter has no direct equivalent
    // because it does not tear the whole screen down on rotation.
    var query by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf<PokemonType?>(null) }

    // Only the types actually present in the data — showing all 18 chips when
    // five Pokémon are loaded would be noise.
    val availableTypes = remember(pokemons) {
        pokemons.flatMap { it.types }.distinct().sortedBy { it.label }
    }

    // remember(keys) recomputes only when a key changes. Without the keys this
    // would filter on *every* recomposition — including ones caused by something
    // unrelated on screen.
    val visible = remember(pokemons, query, selectedType) {
        pokemons.filter { pokemon ->
            val matchesType = selectedType == null || selectedType in pokemon.types
            val matchesQuery = query.isBlank() ||
                pokemon.name.contains(query.trim(), ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    PokemonListContent(
        pokemons = visible,
        query = query,
        onQueryChange = { query = it },
        availableTypes = availableTypes,
        selectedType = selectedType,
        // Tapping the selected chip again clears the filter.
        onTypeClick = { type -> selectedType = if (selectedType == type) null else type },
        onPokemonClick = onPokemonClick,
        modifier = modifier,
    )
}

/**
 * Draws the list. Holds no state at all — every value arrives as a parameter and
 * every interaction leaves as a lambda.
 *
 * This is **state hoisting** (Flutter: ≈ lifting state up). The payoff is directly
 * below: previews can render this in any state, including states that are
 * awkward to reach by hand, such as "search matched nothing".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PokemonListContent(
    pokemons: List<Pokemon>,
    query: String,
    onQueryChange: (String) -> Unit,
    availableTypes: List<PokemonType>,
    selectedType: PokemonType?,
    onTypeClick: (PokemonType) -> Unit,
    onPokemonClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Pokédex") }) },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text("Search") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    // Only offer "clear" when there is something to clear.
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    // The chip row scrolls sideways rather than wrapping, so it
                    // stays one line however many types the data contains.
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                availableTypes.forEach { type ->
                    FilterChip(
                        selected = type == selectedType,
                        onClick = { onTypeClick(type) },
                        label = { Text(type.label) },
                    )
                }
            }

            if (pokemons.isEmpty()) {
                EmptyState(query = query)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = pokemons, key = { pokemon -> pokemon.id }) { pokemon ->
                        PokemonCard(
                            pokemon = pokemon,
                            onClick = { onPokemonClick(pokemon.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(query: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
    ) {
        Text(
            text = if (query.isBlank()) {
                "No Pokémon of that type."
            } else {
                "Nothing matches \"$query\"."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonListScreenPreview() {
    MyFirstNativeAppTheme {
        PokemonListScreen(pokemons = SampleData.pokemons, onPokemonClick = {})
    }
}

/**
 * The state hoisting payoff: rendering "filtered to Fire, searching for zz" takes
 * no interaction, because PokemonListContent has no state to drive.
 */
@Preview(showBackground = true)
@Composable
private fun PokemonListEmptyPreview() {
    MyFirstNativeAppTheme {
        PokemonListContent(
            pokemons = emptyList(),
            query = "zz",
            onQueryChange = {},
            availableTypes = listOf(PokemonType.FIRE, PokemonType.WATER),
            selectedType = PokemonType.FIRE,
            onTypeClick = {},
            onPokemonClick = {},
        )
    }
}
