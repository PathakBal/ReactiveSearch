package com.example.reactivesearch.ui.search

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.reactivesearch.data.repository.FakeSearchRepository

val searchViewModelFactory = viewModelFactory {
    initializer {
        SearchViewModel(
            repository = FakeSearchRepository()
        )
    }
}