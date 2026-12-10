package com.example.rentnear.ui.addproperty

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddScreen() {
    Scaffold(
        modifier = Modifier.fillMaxSize().padding(16.dp),
    ) {
        Text(text = "Add Screen")
    }
}
