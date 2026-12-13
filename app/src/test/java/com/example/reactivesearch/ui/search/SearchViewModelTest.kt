package com.example.reactivesearch.ui.search

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private lateinit var repository: TestSearchRepository
    private lateinit var viewModel: SearchViewModel

    private lateinit var dispatcher: TestDispatcher

    @Before
    fun setup() {
        dispatcher = StandardTestDispatcher()

        Dispatchers.setMain(dispatcher)

        repository = TestSearchRepository()
        viewModel = SearchViewModel(repository)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateIsIdle() = runTest {
        assertEquals(
            SearchUiState.Idle,
            viewModel.uiState.value
        )
    }

    @Test
    fun successfulSearch() = runTest {

        observeUiState()

        viewModel.onQueryChanged("Alex")

        advanceTimeBy(300)
        runCurrent()

        assertEquals(
            SearchUiState.Loading,
            viewModel.uiState.value
        )

        advanceTimeBy(2000)
        runCurrent()

        assertEquals(
            SearchUiState.Success(repository.response),
            viewModel.uiState.value
        )
    }

    @Test
    fun emptySearchResults() = runTest {

        repository.response = emptyList()

        observeUiState()

        viewModel.onQueryChanged("XYZ")

        advanceTimeBy(2300)
        runCurrent()

        assertEquals(
            SearchUiState.Empty,
            viewModel.uiState.value
        )
    }

    @Test
    fun debouncePreventsUnnecessaryRequests() = runTest {

        observeUiState()

        viewModel.onQueryChanged("A")
        advanceTimeBy(100)

        viewModel.onQueryChanged("Al")
        advanceTimeBy(100)

        viewModel.onQueryChanged("Ale")
        advanceTimeBy(100)

        viewModel.onQueryChanged("Alex")

        advanceTimeBy(300)
        runCurrent()

        assertEquals(
            listOf("Alex"),
            repository.searchCalls
        )
    }

    @Test
    fun previousSearchIsCancelled() = runTest {

        observeUiState()

        viewModel.onQueryChanged("Alex")

        advanceTimeBy(300)
        runCurrent()

        assertEquals(
            listOf("Alex"),
            repository.searchCalls
        )

        viewModel.onQueryChanged("John")

        advanceTimeBy(300)
        runCurrent()

        assertEquals(
            listOf("Alex"),
            repository.cancelledCalls
        )

        assertEquals(
            listOf("Alex", "John"),
            repository.searchCalls
        )
    }

    @Test
    fun networkFailureProducesErrorState() = runTest {

        repository.shouldFail = true

        observeUiState()

        viewModel.onQueryChanged("Alex")

        advanceTimeBy(2300)
        runCurrent()

        assertEquals(
            SearchUiState.Error("Network error"),
            viewModel.uiState.value
        )
    }

    @Test
    fun retryAfterNetworkFailure() = runTest {

        repository.shouldFail = true

        observeUiState()

        viewModel.onQueryChanged("Alex")

        advanceTimeBy(2300)
        runCurrent()

        assertEquals(
            SearchUiState.Error("Network error"),
            viewModel.uiState.value
        )

        // Network connection restored
        repository.shouldFail = false

        viewModel.retry()

        runCurrent()

        assertEquals(
            SearchUiState.Loading,
            viewModel.uiState.value
        )

        advanceTimeBy(2000)
        runCurrent()

        assertEquals(
            SearchUiState.Success(repository.response),
            viewModel.uiState.value
        )

        assertEquals(
            listOf("Alex", "Alex"),
            repository.searchCalls
        )
    }

    private fun TestScope.observeUiState() {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.uiState.collect {}
        }

        runCurrent()
    }
}