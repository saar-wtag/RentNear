package com.example.rentnear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.rentnear.ui.theme.RentNearTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RentNearTheme {
                Scaffold(modifier = Modifier.fillMaxSize()
                ,
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    rentNearNavigationBar(innerPadding)
                }
            }
        }
    }
}
