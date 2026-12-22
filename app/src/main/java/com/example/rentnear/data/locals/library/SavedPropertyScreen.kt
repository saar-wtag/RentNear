package com.example.rentnear.data.locals.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.propertyCard

@Composable
fun SavedPropertiesScreen(
    properties: List<PropertyEntity>,
    onRemoveFavourite: (String) -> Unit,
    onPropertyClick: (String) -> Unit
) {
    if (properties.isEmpty()) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "No saved properties",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Save properties from Discover",
                style = MaterialTheme.typography.bodyMedium
            )
        }

    } else {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement =
                Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                vertical = 12.dp
            )
        ) {

            items(
                items = properties,
                key = { it.id }
            ) { property ->

                propertyCard(
                    property = property,

                    isFavourite = true,
                    onFavourite = {
                        onRemoveFavourite(property.id)
                    },

                    onClick = {
                        onPropertyClick(property.id)
                    }
                )
            }
        }
    }
}