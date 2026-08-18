package com.example.myfirstnativeapp.data.remote

import com.example.myfirstnativeapp.data.remote.dto.PokemonDetailDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * The PokéAPI surface this app uses.
 *
 * You write the interface; Retrofit generates the implementation from the
 * annotations. Flutter: ≈ `dio`, except the endpoints are declared as typed
 * functions instead of assembled as strings at each call site — a wrong path or a
 * missing query parameter is visible here rather than three layers down.
 *
 * `suspend` is the Kotlin equivalent of `async`, with one real difference: it
 * returns `PokemonDetailDto`, not `Future<PokemonDetailDto>`. There is no wrapper
 * type to unwrap, and cancellation propagates down the whole call tree
 * automatically — in Dart you would be threading a CancelToken by hand.
 */
interface PokeApi {

    /**
     * Returns names and urls only — no images, no types, no stats.
     * That is the API's shape, not an oversight, and the mapper works around it.
     */
    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int = DEFAULT_PAGE_SIZE,
        @Query("offset") offset: Int = 0,
    ): PokemonListResponseDto

    /** Accepts either an id (`25`) or a name (`pikachu`). */
    @GET("pokemon/{idOrName}")
    suspend fun getPokemonDetail(
        @Path("idOrName") idOrName: String,
    ): PokemonDetailDto

    companion object {
        /**
         * Our own API, running on the development machine.
         *
         * 10.0.2.2 is how the Android emulator addresses the host — not localhost,
         * which from inside the emulator means the emulator itself.
         *
         * PokeApi.BASE_URL was https://pokeapi.co/api/v2/ and the app worked against
         * it unchanged in principle: our API publishes the same response shapes, so
         * this constant is the only thing that had to move.
         */
        const val BASE_URL = "http://10.0.2.2:3000/api/"
        const val DEFAULT_PAGE_SIZE = 20
    }
}
