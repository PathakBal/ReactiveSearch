package com.example.reactivesearch.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reactivesearch.data.model.User

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel(
        factory = searchViewModelFactory
    )
) {

    val query by viewModel.query.collectAsStateWithLifecycle()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Reactive Search",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChanged,
            label = { Text("Search users") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Render the current search state
        when (val state = uiState) {

            SearchUiState.Idle -> {
                Text("Enter a name to search")
            }

            SearchUiState.Loading -> {
                CircularProgressIndicator()
            }

            SearchUiState.Empty -> {
                Text("No users found")
            }

            is SearchUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = state.users,
                        key = { user -> user.id }
                    ) { user ->
                        UserRow(user)
                    }
                }
            }

            is SearchUiState.Error -> {
                Column {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = viewModel::retry
                    ) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}

@Composable
private fun UserRow(user: User) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {

        Text(
            text = user.name,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = user.designation
        )

        Text(
            text = user.location,
            style = MaterialTheme.typography.bodySmall
        )
    }

    HorizontalDivider()
}