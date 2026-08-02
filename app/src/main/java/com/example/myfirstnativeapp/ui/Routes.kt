package com.example.myfirstnativeapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myfirstnativeapp.ui.components.ErrorView
import com.example.myfirstnativeapp.ui.components.LoadingView

/**
 * The layer that connects a ViewModel to a screen — and the reason Week 1's screens
 * did not have to change.
 *
 * [PokemonListScreen] still takes a plain `List<Pokemon>`. [PokemonDetailScreen]
 * still takes a plain `Pokemon`. Neither knows a network exists. Everything about
 * *where* the data comes from and *what happens while it is missing* lives here,
 * in files that did not exist a week ago.
 *
 * That is the whole two-week bet, and it is settled in this file.
 */

@Composable
fun PokemonListRoute(
    onPokemonClick: (Int) -> Unit,
    viewModel: PokemonListViewModel = viewModel(),
) {
    // collectAsStateWithLifecycle, not collectAsState: the former stops collecting
    // when the screen goes to the background. collectAsState keeps collecting
    // behind a locked screen — a battery drain with no visible symptom.
    // Flutter: ≈ ref.watch on an async provider, plus lifecycle awareness that
    // Flutter leaves to you.
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        UiState.Loading -> LoadingView()

        is UiState.Error -> ErrorView(
            error = current.error,
            onRetry = viewModel::load,
        )

        // Unchanged from Week 1 — same signature, same file, same behaviour.
        is UiState.Success -> PokemonListScreen(
            pokemons = current.data,
            onPokemonClick = onPokemonClick,
        )
    }
}

@Composable
fun PokemonDetailRoute(
    pokemonId: Int,
    onBack: () -> Unit,
) {
    // A ViewModel that needs a constructor argument needs a factory. `key` scopes
    // one instance per Pokémon id, so navigating from #1 to #25 gets a fresh
    // ViewModel rather than reusing the first one's state.
    val viewModel: PokemonDetailViewModel = viewModel(
        key = "detail-$pokemonId",
        factory = viewModelFactory {
            initializer { PokemonDetailViewModel(pokemonId = pokemonId) }
        },
    )

    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        UiState.Loading -> LoadingView()

        is UiState.Error -> ErrorView(
            error = current.error,
            onRetry = viewModel::load,
        )

        // Unchanged from Week 1.
        is UiState.Success -> PokemonDetailScreen(
            pokemon = current.data,
            onBack = onBack,
        )
    }
}
