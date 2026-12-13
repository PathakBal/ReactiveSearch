package com.example.reactivesearch.ui.search

import com.example.reactivesearch.data.model.User

sealed interface SearchUiState {

    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data object Empty : SearchUiState

    data class Success(
        val users: List<User>
    ) : SearchUiState

    data class Error(
        val message: String
    ) : SearchUiState
}