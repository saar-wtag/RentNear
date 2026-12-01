package com.example.rentnear.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.example.rentnear.ui.theme.RentNearTheme

class ProfileActivity: ComponentActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RentNearTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ){ innerPadding ->
                    Text(text = "Profile Screen", modifier = Modifier.padding(innerPadding))
                }
            }

        }
    }
}