package com.example.rentnear.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarScreen(
    title: String,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
   return  TopAppBar(
       colors = TopAppBarDefaults.topAppBarColors(
           containerColor = MaterialTheme.colorScheme.background
       ),
       actions = {
           IconButton(onClick = onProfileClick) {
               Icon(
                   imageVector = Icons.Default.AccountCircle,
                   contentDescription = "${title}",
                   tint = MaterialTheme.colorScheme.onBackground
               )
           }
       },
        title = {
            Text(title)
        },
       modifier = modifier
    )
}