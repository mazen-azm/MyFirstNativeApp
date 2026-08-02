package com.example.myfirstnativeapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstnativeapp.data.DataError
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxSize(),
    ) {
        CircularProgressIndicator()
    }
}

/**
 * A failure the user can act on.
 *
 * The message comes from the typed [DataError], not from an exception's text.
 * `HttpException: HTTP 404` means nothing to a user, and printing raw exception
 * messages is how internal detail leaks into a UI.
 *
 * Retry is a lambda rather than something this composable does itself — reloading
 * is the ViewModel's job, and keeping it out of here means this renders in a
 * preview.
 */
@Composable
fun ErrorView(
    error: DataError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
    ) {
        Text(
            // Exhaustive over the sealed interface: adding a DataError case stops
            // this compiling until it has a message.
            text = when (error) {
                DataError.Network ->
                    "No connection. Check your network and try again."
                is DataError.Http -> when (error.code) {
                    404 -> "That Pokémon doesn't exist."
                    in 500..599 -> "PokéAPI is having trouble. Try again shortly."
                    else -> "The server refused the request (${error.code})."
                }
                DataError.Unexpected ->
                    "Something went wrong."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text("Retry")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewNetworkPreview() {
    MyFirstNativeAppTheme {
        ErrorView(error = DataError.Network, onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewNotFoundPreview() {
    MyFirstNativeAppTheme {
        ErrorView(error = DataError.Http(404), onRetry = {})
    }
}
