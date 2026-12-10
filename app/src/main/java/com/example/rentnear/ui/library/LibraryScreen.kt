package com.example.rentnear.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.viewModels.PropertyViewModel

@Composable
fun LibraryScreen(viewModel: PropertyViewModel = hiltViewModel()) {
    val favouriteProperties by viewModel.favouriteProperties.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Text(
            text = "Library Screen",
            modifier = Modifier.padding(innerPadding),
        )

        LazyColumn(
            modifier = Modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = favouriteProperties,
                key = { it.id },
            ) { property ->
                Text(
                    property.title,
                )
            }
        }
    }
}
