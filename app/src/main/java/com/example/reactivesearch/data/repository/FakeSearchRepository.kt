package com.example.reactivesearch.data.repository

import android.util.Log
import com.example.reactivesearch.data.model.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.IOException

class FakeSearchRepository : SearchRepository {

    private val users = listOf(
        User(1, "Alex Morgan", "California", "Android Engineer"),
        User(2, "Alex Chen", "Texas", "Software Engineer"),
        User(3, "John Smith", "California", "Product Manager"),
        User(4, "Sarah Lee", "New York", "Designer"),
        User(5, "John Davis", "Texas", "Android Engineer")
    )

    // NEW: Simulate one temporary failure
    private var shouldFail = true

    override suspend fun search(query: String): List<User> {

        Log.d("ReactiveSearch", "START: $query")

        try {
            delay(2000)

            // Fail the first completed attempt for John
            if (query.equals("john", ignoreCase = true)
                && shouldFail
            ) {
                shouldFail = false

                Log.d("ReactiveSearch", "FAILED: $query")

                throw IOException("Unable to connect to server")
            }

            val result = users.filter {
                it.name.contains(query, ignoreCase = true)
            }

            Log.d("ReactiveSearch", "SUCCESS: $query")

            return result

        } catch (e: CancellationException) {

            Log.d("ReactiveSearch", "CANCELLED: $query")

            throw e
        }
    }
}