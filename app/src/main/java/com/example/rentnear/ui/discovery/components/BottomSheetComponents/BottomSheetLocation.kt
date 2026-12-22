package com.example.rentnear.ui.discovery.components.BottomSheetComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.states.PropertyFilter

@Composable
fun BottomSheetLocation(
    filterState: PropertyFilter,
    onFilterChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Location", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
        OutlinedTextField(
            value = filterState.location,
            onValueChange = onFilterChange,
            label = {
                Text("Location")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
