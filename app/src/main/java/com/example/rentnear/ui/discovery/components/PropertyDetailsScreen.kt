package com.example.rentnear.ui.discovery.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyDetailsTopBar
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyMediaSection
import com.example.rentnear.ui.viewModels.PropertyDetailsViewModel




val PrimaryTeal = Color(0xFF00695C)
val LightTeal = Color(0xFFD9F7F1)
val ScreenBackground = Color(0xFFF5F7F6)
val BorderColor = Color(0xFFE7ECE9)
val SecondaryText = Color(0xFF757575)
val PrimaryText = Color(0xFF202824)
@Composable
fun PropertyDetailsScreen(
    propertyId: String,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    propertyDetailsViewModel: PropertyDetailsViewModel = hiltViewModel()
) {
    val propertyState by propertyDetailsViewModel.propertyDetailState.collectAsStateWithLifecycle()
    val property = propertyState.property

    Scaffold(
        containerColor = ScreenBackground,
         topBar = {
             PropertyDetailsTopBar(
                 isFavorite = false,
                 onBackClick = onBackClick,
                 onShareClick = { TODO("Share property") },
                 onFavoriteClick = { TODO("Favouritbe property") },
                 onProfileClick = onProfileClick
             )
         },
         bottomBar = {}
    ) { innerPadding ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            PropertyMediaSection(
                imageUrls = property?.imageUrls ?: emptyList(),
                videoUrl = property?.videoUrl,
                onVideoClick = { /* Handle video click */ }
            )
        }
    }
}