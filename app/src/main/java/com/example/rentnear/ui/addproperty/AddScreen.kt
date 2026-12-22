package com.example.rentnear.ui.addproperty

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.viewModels.AddPropertyViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AddScreen(
    viewModel: AddPropertyViewModel = hiltViewModel()
){
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current


}