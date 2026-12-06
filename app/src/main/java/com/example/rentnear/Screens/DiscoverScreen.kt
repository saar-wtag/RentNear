package com.example.rentnear.Screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.viewModels.PropertyViewModel
import dagger.hilt.android.lifecycle.HiltViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DiscoverScreen(
    viewModel: PropertyViewModel = hiltViewModel()
){
    val state by viewModel.propertyState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(16.dp),
    ) {
        Text(text = "Discover Screen")

        if (state.isRefreshing && !state.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        when{
            state.isLoading -> {
                CircularProgressIndicator()
            }
            state.error != null -> {
                state?.error?.let { text ->
                    Text(
                        text = text,
                        modifier = Modifier.fillMaxSize()
                    )
                    Button(
                        onClick = {
                            viewModel.refreshProperties()
                        }
                    ) {
                        Text("Retry")
                    }
                }
            }
            state.properties.isEmpty() -> {
                Text(
                    text = "No properties found",
                    modifier = Modifier.fillMaxSize()
                )
            }else -> {
            LazyColumn {
                items(
                    items = state.properties,
                    key = { it.id }
                ) { property ->
                    Text(property.title)
                    Text(property.address)
                }

            }
            }



        }

    }
}