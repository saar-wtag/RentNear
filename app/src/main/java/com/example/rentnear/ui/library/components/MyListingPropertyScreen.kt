package com.example.rentnear.ui.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.FilterChip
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
fun MyListingPropertyScreen(
    myListings: List<PropertyEntity>,
    currentFilter:String,
    onFilterChanged: (String) -> Unit,
    onPropertyClick: (String) -> Unit,
    onEditClick: (String) -> Unit,
    onAvailabilityChange: (String, String) -> Unit,
    onDeleteClick: (String) -> Unit,
    deletingPropertyId: String?,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // filter based on the availability of the property
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf("All", "AVAILABLE", "RENTED")
            filters.forEach { filter ->
                FilterChip(
                    selected = currentFilter.equals(filter, ignoreCase = true),
                    onClick = { onFilterChanged(filter) },
                    label = {
                        Text(
                            when (filter) {
                                "AVAILABLE" -> "Available"
                                "RENTED" -> "Rented"
                                else -> "All"
                            }
                        )
                    }
                )
            }
        }
        if (myListings.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "No property listings yet",
                    style = MaterialTheme.typography.titleMedium,
                )

                Text(
                    text = "Add new listings to see them here",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                items(
                    items = myListings,
                    key = { it.id },
                ) { property ->
                    MyListingCard(
                        property = property,
                        onClick = {
                            onPropertyClick(property.id)
                        },
                        onEditClick = {
                            onEditClick(property.id)
                        },
                        onAvailabilityChange = { status ->
                            onAvailabilityChange(
                                property.id,
                                status,
                            )
                        },
                        onDeleteClick = {
                            onDeleteClick(property.id)
                        },
                        isDeleting = deletingPropertyId == property.id,
                        deletionEnabled = deletingPropertyId == null,
                    )
                }
            }
        }
    }
}
