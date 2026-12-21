package com.example.rentnear.ui.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RadiusSelector(
    selectedRadius: Int,
    onRadiusChange:(Int) -> Unit,
    modifier: Modifier = Modifier
){
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(1,3,5,10).forEach { radius ->
            FilterChip(
                selected = selectedRadius == radius,
                onClick = { onRadiusChange(radius) },
                label = { Text("$radius km") }

            )
        }
    }
}