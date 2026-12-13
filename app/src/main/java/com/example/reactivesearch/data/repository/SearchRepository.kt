package com.example.reactivesearch.data.repository

import com.example.reactivesearch.data.model.User

interface SearchRepository {
    suspend fun search(query: String): List<User>
}