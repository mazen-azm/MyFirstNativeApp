package com.example.myfirstnativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myfirstnativeapp.data.SampleData
import com.example.myfirstnativeapp.ui.PokemonListScreen
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme

/**
 * The entry point — but note the app does not choose it. AndroidManifest.xml does,
 * via the MAIN/LAUNCHER intent-filter. Flutter: ≈ main.dart, except `main()` is
 * found by the toolchain rather than declared in a manifest.
 *
 * Kept deliberately thin: set the theme, show a screen. Anything more belongs in a
 * composable, where it can be previewed.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirstNativeAppTheme {
                PokemonListScreen(
                    pokemons = SampleData.pokemons,
                    // Wired up in Step 6, when navigation exists.
                    onPokemonClick = { },
                )
            }
        }
    }
}
