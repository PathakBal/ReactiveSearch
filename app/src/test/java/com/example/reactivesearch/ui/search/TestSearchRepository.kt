package com.example.reactivesearch.ui.search

import com.example.reactivesearch.data.model.User
import com.example.reactivesearch.data.repository.SearchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.IOException

class TestSearchRepository : SearchRepository {

    val searchCalls = mutableListOf<String>()

    val cancelledCalls = mutableListOf<String>()

    var shouldFail = false

    var response = listOf(
        User(1, "Alex Morgan", "California", "Android Engineer")
    )

    override suspend fun search(query: String): List<User> {

        searchCalls.add(query)

        try {
            delay(2000)

            if (shouldFail) {
                throw IOException("Network error")
            }

            return response

        } catch (e: CancellationException) {
            cancelledCalls.add(query)
            throw e
        }
    }
}