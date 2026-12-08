package com.example.rentnear.ui.discovery

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.viewModels.AuthviewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DiscoverScreen(
    viewModel: PropertyViewModel = hiltViewModel(),
    authViewModel: AuthviewModel = hiltViewModel()
){
    val context = LocalContext.current
    val state by viewModel.propertyState.collectAsStateWithLifecycle()
    val session by authViewModel.currentSesssion.collectAsStateWithLifecycle()
    val favourites by viewModel.favouriteIds.collectAsStateWithLifecycle()


    Log.d("properties", "${state.properties.size}")
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ){ innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp, vertical = 12.dp).border(width = 3.dp, color= Color.Red
            ),

            ) {
            when{
                state.isRefreshing && !state.isLoading  -> {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                state.isLoading && !state.properties.isEmpty() -> {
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
                state.properties.isEmpty() && !state.isRefreshing && !state.isLoading -> {
                    Text(
                        text = "No properties found",
                        modifier = Modifier.fillMaxSize()
                    )
                }else -> {
                LazyColumn (
                    modifier = Modifier,
                    verticalArrangement = Arrangement.spacedBy(12.dp)

                ){
                    items(
                        items = state.properties,
                        key = { it.id }
                    ) { property ->
                        propertyCard(
                            property,
                            isFavourite = favourites.contains(property.id),
                            onFavourite ={
                                Log.d("favourite", "clicked")
                                viewModel.toggleFavouriteProperty(property.id, session?.email){
                                    isAdded ->
                                    val message = if(isAdded) {
                                        "Added to favourites"
                                    }
                                     else{
                                         "Removed from favourites"
                                     }
                                    Log.d("favourite", "Show Toast")
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                }
                            },
                            onClick = {}
                            )

                    }

                }
            }
            }

        }
    }

}