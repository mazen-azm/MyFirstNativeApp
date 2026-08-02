package com.example.myfirstnativeapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfirstnativeapp.data.SampleData
import com.example.myfirstnativeapp.ui.PokemonDetailScreen
import com.example.myfirstnativeapp.ui.PokemonListScreen

/**
 * Route names in one place, so a typo is a compile error rather than a screen
 * that silently never opens.
 */
private object Routes {
    const val LIST = "list"
    const val ARG_POKEMON_ID = "pokemonId"
    const val DETAIL = "detail/{$ARG_POKEMON_ID}"

    /** Builds the concrete route for a given id: "detail/25". */
    fun detail(pokemonId: Int) = "detail/$pokemonId"
}

/**
 * The whole navigation graph.
 *
 * Flutter: NavHost ≈ MaterialApp.routes or a GoRouter; navigate() ≈
 * Navigator.pushNamed; popBackStack() ≈ Navigator.pop.
 *
 * This is the only file that knows both screens exist, and the only file that
 * knows where the data comes from. Both screens take plain values and emit plain
 * lambdas — which is what makes them previewable, testable, and untouched by
 * Week 2.
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LIST,
    ) {
        composable(route = Routes.LIST) {
            PokemonListScreen(
                pokemons = SampleData.pokemons,
                onPokemonClick = { pokemonId ->
                    navController.navigate(Routes.detail(pokemonId))
                },
            )
        }

        composable(
            route = Routes.DETAIL,
            // Declaring the type means the framework parses "25" into an Int for
            // us, and refuses to match the route at all if it is not a number.
            arguments = listOf(
                navArgument(Routes.ARG_POKEMON_ID) { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            val pokemonId = backStackEntry.arguments?.getInt(Routes.ARG_POKEMON_ID)

            // WHY AN ID AND NOT A Pokemon OBJECT
            //
            // In Flutter you would hand the whole object to the next page and
            // think nothing of it. Android navigation arguments are primitives
            // (or Parcelable, which costs boilerplate), so the idiom is: pass the
            // id, let the destination resolve it.
            //
            // That constraint is a gift here. This lookup is the *only* line that
            // knows where a Pokemon comes from. In Week 2 it becomes a ViewModel
            // fetching from the API, and the detail screen above it does not
            // change at all — because it already receives a resolved object.
            val pokemon = pokemonId?.let(SampleData::findById)

            if (pokemon == null) {
                // Unreachable with hardcoded data — the ids come from the list we
                // just rendered. Week 2 replaces this with a real error state,
                // because then the id can come from a deep link or a failed fetch.
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                PokemonDetailScreen(
                    pokemon = pokemon,
                    // The system back gesture is handled by NavHost already; this
                    // is for the arrow in the header.
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
