package com.example.rentnear.ui.discovery.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment

@Composable
fun SortDropdown(
    selectedSort: SortType,
    isLocationAvailable: Boolean,
    onSortSelected: (SortType) -> Unit,
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box {
        TextButton(
            onClick = {
                expanded = true
            },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                        if (selectedSort == SortType.DEFAULT) {
                            "Sort by"
                        } else {
                            selectedSort.label
                        },
                    color = MaterialTheme.colorScheme.primary,
                )

                Icon(
                    imageVector = selectedSort.icon,
                    contentDescription = "Sort options",
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
        ) {
            SortType.entries.forEach { sortOption ->

                DropdownMenuItem(
                    text = {
                        Text(sortOption.label)
                    },
                    enabled =
                        sortOption != SortType.DISTANCE ||
                            isLocationAvailable,
                    onClick = {
                        onSortSelected(sortOption)
                        expanded = false
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = sortOption.icon,
                            contentDescription = sortOption.label,
                        )
                    },
                    trailingIcon = {
                        if (selectedSort == sortOption) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                            )
                        }
                    },
                )
            }
        }
    }
}
