package com.example.myfirstnativeapp.data

import com.example.myfirstnativeapp.data.mapper.extractId
import com.example.myfirstnativeapp.data.mapper.toDomain
import com.example.myfirstnativeapp.data.remote.NetworkModule
import com.example.myfirstnativeapp.data.remote.PokeApi
import com.example.myfirstnativeapp.model.Pokemon
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.io.IOException

/**
 * Why a failure happened, in terms the UI can act on.
 *
 * A `sealed interface` gives an exhaustive `when` — add a case and every screen
 * that handles errors stops compiling until it is dealt with. Flutter: ≈ a Dart 3
 * sealed class, or a `freezed` union.
 *
 * The point of naming these is that they lead to different UI. "No connection" is
 * worth a retry button; "not found" is not.
 */
sealed interface DataError {
    /** No connection, DNS failure, timeout — retrying may work. */
    data object Network : DataError

    /** The server answered, but with a failure. */
    data class Http(val code: Int) : DataError

    /** We reached the server and could not make sense of the answer. */
    data object Unexpected : DataError
}

/**
 * The only place in the app that knows PokéAPI exists.
 *
 * Every function returns `Result<T>`: Kotlin's built-in success-or-failure wrapper.
 * Nothing above this layer sees an exception, an HTTP code, or a DTO. That is what
 * makes the ViewModel testable against a fake — and it is the same repository
 * boundary you already draw in Flutter.
 */
class PokemonRepository(
    private val api: PokeApi = NetworkModule.pokeApi,
) {

    /**
     * One page of Pokémon, fully populated.
     *
     * The list endpoint returns names and urls only, so each entry still needs its
     * detail fetched. The twenty requests run **concurrently** inside
     * `coroutineScope`, not one after another — sequential would be twenty round
     * trips end to end. Flutter: ≈ `Future.wait`, but if one fails or the caller
     * cancels, the scope tears the rest down automatically.
     */
    suspend fun getPokemonPage(
        limit: Int = PokeApi.DEFAULT_PAGE_SIZE,
        offset: Int = 0,
    ): Result<List<Pokemon>> = runCatchingNetwork {
        val listResponse = api.getPokemonList(limit = limit, offset = offset)

        val ids = listResponse.results.mapNotNull { it.extractId() }

        coroutineScope {
            ids
                .map { id -> async { api.getPokemonDetail(id.toString()).toDomain() } }
                .awaitAll()
                // Drop anything that failed to map rather than failing the page —
                // one unrecognisable Pokémon should not blank the whole screen.
                .filterNotNull()
                .sortedBy { it.id }
        }
    }

    /** A single Pokémon by id — what the detail screen needs. */
    suspend fun getPokemon(id: Int): Result<Pokemon> = runCatchingNetwork {
        api.getPokemonDetail(id.toString()).toDomain()
            ?: throw IllegalStateException("Pokemon $id has no recognisable type")
    }

    /**
     * Turns exceptions into typed failures, in one place.
     *
     * This belongs here rather than in the ViewModel: translating transport
     * problems is the data layer's job, and doing it once means no caller ever has
     * to know what `HttpException` is.
     */
    private inline fun <T> runCatchingNetwork(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: IOException) {
        Result.failure(DataErrorException(DataError.Network, e))
    } catch (e: HttpException) {
        Result.failure(DataErrorException(DataError.Http(e.code()), e))
    } catch (e: Exception) {
        Result.failure(DataErrorException(DataError.Unexpected, e))
    }
}

/**
 * Carries a [DataError] through `Result.failure`, which requires a Throwable.
 */
class DataErrorException(
    val error: DataError,
    cause: Throwable? = null,
) : Exception(cause)

/** Pulls the typed error back out, defaulting to [DataError.Unexpected]. */
fun Throwable.asDataError(): DataError =
    (this as? DataErrorException)?.error ?: DataError.Unexpected
