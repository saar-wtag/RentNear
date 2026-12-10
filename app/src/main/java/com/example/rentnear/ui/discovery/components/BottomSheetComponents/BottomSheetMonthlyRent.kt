package com.example.rentnear.ui.discovery.components.BottomSheetComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.states.PropertyFilter

@Composable
fun BottomSheetMonthlyRent(
    filterState: PropertyFilter,
    onRangeChange: (range: ClosedFloatingPointRange<Float>) -> Unit,
) {
    Text("Monthly Rent", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RangeSlider(
            value =
                (filterState.minPrice ?: 5000).toFloat()..(filterState.maxPrice ?: 200000).toFloat(),
            onValueChange = onRangeChange,
            valueRange = 5000f..200000f,
            steps = 38,
        )
        Text(
            text =
                "Range: " +
                    "${filterState.minPrice ?: "Any minimum"} - " +
                    "${filterState.maxPrice ?: "Any maximum"}",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
