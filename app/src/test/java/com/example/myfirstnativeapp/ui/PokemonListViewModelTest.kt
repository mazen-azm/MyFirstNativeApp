package com.example.myfirstnativeapp.ui

import com.example.myfirstnativeapp.data.DataError
import com.example.myfirstnativeapp.data.PokemonRepository
import com.example.myfirstnativeapp.data.remote.PokeApi
import com.example.myfirstnativeapp.data.remote.dto.NamedApiResourceDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonDetailDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonListItemDto
import com.example.myfirstnativeapp.data.remote.dto.PokemonListResponseDto
import com.example.myfirstnativeapp.data.remote.dto.StatSlotDto
import com.example.myfirstnativeapp.data.remote.dto.TypeSlotDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * The ViewModel is tested against a fake [PokeApi] — no network, no Android, no
 * emulator, milliseconds per test.
 *
 * That this is possible *is* the point of the repository boundary. If the ViewModel
 * knew about Retrofit, none of these could run without a server.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PokemonListViewModelTest {

    // viewModelScope runs on Dispatchers.Main, which does not exist in a JVM test —
    // there is no Android main looper. setMain swaps in a dispatcher the test
    // controls, so "when does the coroutine run" becomes deterministic instead of a
    // race. Flutter: ≈ pumping a FakeAsync clock rather than waiting on real time.
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    // ---- fakes ----

    private fun detail(id: Int, name: String) = PokemonDetailDto(
        id = id,
        name = name,
        height = 4,
        weight = 60,
        types = listOf(TypeSlotDto(1, NamedApiResourceDto("electric", ""))),
        stats = listOf(StatSlotDto(35, NamedApiResourceDto("hp", ""))),
        sprites = null,
    )

    private class FakeApi(
        private val onList: suspend () -> PokemonListResponseDto,
        private val onDetail: suspend (String) -> PokemonDetailDto,
    ) : PokeApi {
        override suspend fun getPokemonList(limit: Int, offset: Int) = onList()
        override suspend fun getPokemonDetail(idOrName: String) = onDetail(idOrName)
    }

    private fun okApi() = FakeApi(
        onList = {
            PokemonListResponseDto(
                count = 2,
                next = null,
                previous = null,
                results = listOf(
                    PokemonListItemDto("pikachu", "https://pokeapi.co/api/v2/pokemon/25/"),
                    PokemonListItemDto("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/"),
                ),
            )
        },
        onDetail = { id -> detail(id.toInt(), "poke$id") },
    )

    // ---- tests ----

    @Test
    fun `starts in Loading before anything resolves`() = runTest(dispatcher) {
        val viewModel = PokemonListViewModel(PokemonRepository(okApi()))
        // Nothing has been allowed to run yet.
        assertEquals(UiState.Loading, viewModel.state.value)
    }

    @Test
    fun `reaches Success with the mapped list, sorted by id`() = runTest(dispatcher) {
        val viewModel = PokemonListViewModel(PokemonRepository(okApi()))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue("expected Success, was $state", state is UiState.Success)
        val data = (state as UiState.Success).data
        // The list endpoint returned 25 then 1; the repository sorts.
        assertEquals(listOf(1, 25), data.map { it.id })
    }

    @Test
    fun `a transport failure becomes DataError_Network, not a crash`() = runTest(dispatcher) {
        val failing = FakeApi(
            onList = { throw IOException("airplane mode") },
            onDetail = { detail(1, "x") },
        )
        val viewModel = PokemonListViewModel(PokemonRepository(failing))
        advanceUntilIdle()

        assertEquals(UiState.Error(DataError.Network), viewModel.state.value)
    }

    @Test
    fun `an unexpected failure is classified as Unexpected`() = runTest(dispatcher) {
        val failing = FakeApi(
            onList = { throw IllegalStateException("boom") },
            onDetail = { detail(1, "x") },
        )
        val viewModel = PokemonListViewModel(PokemonRepository(failing))
        advanceUntilIdle()

        assertEquals(UiState.Error(DataError.Unexpected), viewModel.state.value)
    }

    @Test
    fun `retry goes back through Loading and can succeed after a failure`() = runTest(dispatcher) {
        var shouldFail = true
        val flaky = FakeApi(
            onList = {
                if (shouldFail) throw IOException("no connection")
                PokemonListResponseDto(
                    count = 1,
                    next = null,
                    previous = null,
                    results = listOf(
                        PokemonListItemDto("pikachu", "https://pokeapi.co/api/v2/pokemon/25/"),
                    ),
                )
            },
            onDetail = { id -> detail(id.toInt(), "pikachu") },
        )

        val viewModel = PokemonListViewModel(PokemonRepository(flaky))
        advanceUntilIdle()
        assertEquals(UiState.Error(DataError.Network), viewModel.state.value)

        shouldFail = false
        viewModel.load()
        // load() sets Loading synchronously, before the coroutine is dispatched.
        assertEquals(UiState.Loading, viewModel.state.value)

        advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue("expected Success, was $state", state is UiState.Success)
        assertEquals(listOf(25), (state as UiState.Success).data.map { it.id })
    }
}
