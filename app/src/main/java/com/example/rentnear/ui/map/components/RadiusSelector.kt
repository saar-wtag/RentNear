package com.example.rentnear.ui.map.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RadiusSelector(
    selectedRadius: Int?,
    onRadiusChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
){

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {

            FilterChip(
                selected = selectedRadius == null,
                onClick = {
                    onRadiusChange(null)
                },
                label = {
                    Text("All")
                },
            )
            listOf(1, 3, 5, 10).forEach { radius ->
                FilterChip(
                    selected = selectedRadius == radius,
                    onClick = { onRadiusChange(radius) },
                    label = { Text("$radius km") }

                )
            }
        }

    }
}