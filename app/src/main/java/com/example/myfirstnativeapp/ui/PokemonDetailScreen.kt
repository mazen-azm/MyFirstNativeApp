package com.example.myfirstnativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myfirstnativeapp.data.SampleData
import com.example.myfirstnativeapp.model.Pokemon
import com.example.myfirstnativeapp.ui.components.StatBar
import com.example.myfirstnativeapp.ui.components.TypePill
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme
import com.example.myfirstnativeapp.ui.theme.color
import com.example.myfirstnativeapp.ui.theme.onColor

/**
 * Detail for one Pokémon: coloured header, artwork overhanging its lower edge,
 * physical stats, base-stat bars.
 *
 * Takes a [Pokemon] and an [onBack] lambda — no NavController, same reason as
 * PokemonCard. In Step 6 the navigation layer resolves an id into this object.
 */
@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = pokemon.primaryType.color

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            // The stat list runs past the fold on small screens. Flutter:
            // ≈ wrapping the body in SingleChildScrollView.
            .verticalScroll(rememberScrollState()),
    ) {
        Header(pokemon = pokemon, onBack = onBack)

        // Room for the half of the artwork that hangs below the header.
        Spacer(modifier = Modifier.height(ARTWORK_OVERHANG + 8.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            PhysicalStats(pokemon = pokemon)

            HorizontalDivider()

            Text(
                text = "Base Stats",
                style = MaterialTheme.typography.titleMedium,
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pokemon.stats.forEach { stat ->
                    StatBar(stat = stat, color = accent)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun Header(
    pokemon: Pokemon,
    onBack: () -> Unit,
) {
    val accent = pokemon.primaryType.color
    val onAccent = pokemon.primaryType.onColor

    // Box stacks its children — Flutter: ≈ Stack. Note it does NOT clip by
    // default, which is exactly what lets the artwork below draw outside it.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HEADER_HEIGHT)
            .background(
                color = accent,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            ),
    ) {
        Column(
            modifier = Modifier
                // enableEdgeToEdge() lets the app draw under the status bar, so
                // the colour reaches the top of the screen. This pushes the
                // *content* clear of the clock and battery — the colour stays.
                .statusBarsPadding()
                .padding(horizontal = 8.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    // AutoMirrored: the arrow flips automatically in a
                    // right-to-left locale. The manifest already sets
                    // supportsRtl="true", so on an Arabic device this points the
                    // correct way with no work from us.
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = onAccent,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp),
            ) {
                Text(
                    text = pokemon.number,
                    style = MaterialTheme.typography.titleMedium,
                    color = onAccent.copy(alpha = 0.75f),
                )
                Text(
                    text = pokemon.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = onAccent,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.types.forEach { type ->
                        // Translucent chips of the header's own text colour, not
                        // the type colours: the primary type's pill would
                        // otherwise be invisible against a header painted in that
                        // exact colour. Uniform chips also stop the two pills
                        // looking like one is highlighted.
                        TypePill(
                            type = type,
                            containerColor = onAccent.copy(alpha = 0.22f),
                            contentColor = onAccent,
                        )
                    }
                }
            }
        }

        AsyncImage(
            model = pokemon.imageUrl,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                // offset moves the drawing without changing the layout slot —
                // Flutter: ≈ Transform.translate, not Positioned. The Spacer in
                // the parent Column is what reserves the space it moves into.
                .offset(y = ARTWORK_OVERHANG)
                .size(ARTWORK_SIZE),
        )
    }
}

@Composable
private fun PhysicalStats(pokemon: Pokemon) {
    Row(modifier = Modifier.fillMaxWidth()) {
        LabelledValue(
            label = "Height",
            value = "%.1f m".format(pokemon.heightM),
            modifier = Modifier.weight(1f),
        )
        LabelledValue(
            label = "Weight",
            value = "%.1f kg".format(pokemon.weightKg),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LabelledValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

private val HEADER_HEIGHT = 260.dp
private val ARTWORK_SIZE = 180.dp
private val ARTWORK_OVERHANG = 56.dp

@Preview(showBackground = true)
@Composable
private fun PokemonDetailScreenPreview() {
    MyFirstNativeAppTheme {
        PokemonDetailScreen(pokemon = SampleData.pokemons.first(), onBack = {})
    }
}

/** Charizard — two type pills, and the largest numbers in the sample set. */
@Preview(showBackground = true)
@Composable
private fun PokemonDetailScreenTwoTypesPreview() {
    MyFirstNativeAppTheme {
        PokemonDetailScreen(pokemon = SampleData.findById(6)!!, onBack = {})
    }
}
