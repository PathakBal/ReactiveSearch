package com.example.reactivesearch.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reactivesearch.data.repository.SearchRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repository: SearchRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")

    val query = _query.asStateFlow()


    // NEW: Retry event
    private val _retry = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1
    )

    // NEW: Merge query and retry events
    private val searchTrigger = merge(
        _query.debounce(300),
        _retry.map { _query.value }
    )

    val uiState: StateFlow<SearchUiState> = searchTrigger
        .flatMapLatest { query ->
            flow<SearchUiState> {

                if (query.isBlank()) {
                    emit(SearchUiState.Idle)
                } else {
                    emit(SearchUiState.Loading)

                    val users = repository.search(query)

                    if (users.isEmpty()) {
                        emit(SearchUiState.Empty)
                    } else {
                        emit(SearchUiState.Success(users))
                    }
                }
            }.catch { exception ->
                emit(
                    SearchUiState.Error(
                        exception.message ?: "Search failed"
                    )
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchUiState.Idle
        )

    fun onQueryChanged(query: String) {
        _query.value = query
    }


    // NEW: Retry callback
    fun retry() {
        _retry.tryEmit(Unit)
    }
}