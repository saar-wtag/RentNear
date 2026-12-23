package com.example.rentnear.ui.library.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.rentnear.ui.discovery.components.SortType

@Composable
fun MyListingSortDropDown(
    currentSortType: SortType,
    onSortChanged: (SortType) -> Unit,
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    val sortingOptions =
        listOf(
            SortType.DEFAULT to "Default",
            SortType.RECENTLY_ADDED to "Recently added",
            SortType.PRICE_LOW_TO_HIGH to "Rent: Low to high",
            SortType.PRICE_HIGH_TO_LOW to "Rent: High to low",
        )

    val selectedLabel =
        sortingOptions
            .firstOrNull { it.first == currentSortType }
            ?.second ?: "Sort"

    Box {
        OutlinedButton(
            onClick = {
                expanded = true
            },
        ) {
            Text(selectedLabel)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Sort listings",
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
        ) {
            sortingOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option.second)
                    },
                    onClick = {
                        onSortChanged(option.first)
                        expanded = false
                    },
                )
            }
        }
    }
}
