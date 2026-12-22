package com.example.rentnear.ui.discovery

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetAvailabilityApply
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetBathroom
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetBedroom
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetHeader
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetLocation
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetMonthlyRent
import com.example.rentnear.ui.discovery.components.BottomSheetComponents.BottomSheetPropertySize
import com.example.rentnear.ui.states.PropertyFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetFilter(
    onApply: (PropertyFilter) -> Unit,
    currentFilters: PropertyFilter,
    onDismissRequest: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filterState by remember {
        mutableStateOf(currentFilters)
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = Modifier.imePadding(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp)
                    .navigationBarsPadding()
                    ,
        ) {
            // Header
            BottomSheetHeader(
                onReset = {
                    filterState = PropertyFilter()
                },
            )
            HorizontalDivider()
            // location
            BottomSheetLocation(
                filterState = filterState,
                onFilterChange = { it ->

                    Log.d("location", "${it}")
                    filterState = filterState.copy(location = it)
                },
            )
            HorizontalDivider()
            // price range
            BottomSheetMonthlyRent(
                filterState = filterState,
                onRangeChange = { range ->
                    filterState =
                        filterState.copy(
                            minPrice =
                                range.start
                                    .toInt()
                                    .takeUnless { it == 5000 },
                            maxPrice =
                                range.endInclusive
                                    .toInt()
                                    .takeUnless { it == 200000 },
                        )
                },
            )
            HorizontalDivider()
            // Bedroom
            BottomSheetBedroom(
                filterState = filterState,
                onSelect = { number ->

                    filterState =
                        when (number) {
                            0 ->
                                filterState.copy(
                                    minBedrooms = 1,
                                    maxBedrooms = null,
                                )

                            5 ->
                                filterState.copy(
                                    minBedrooms = 5,
                                    maxBedrooms = null,
                                )

                            else ->
                                filterState.copy(
                                    minBedrooms = number,
                                    maxBedrooms = number,
                                )
                        }
                },
            )
            HorizontalDivider()
            // Bathroom
            BottomSheetBathroom(
                filterState = filterState,
                onSelect = { number ->
                    filterState = filterState.copy(minBathrooms = if (filterState.minBathrooms == number) null else number)
                },
            )
            HorizontalDivider()
            // property Size
            BottomSheetPropertySize(
                filterState = filterState,
                onFilterChange = { minVal, maxVal ->
                    filterState = filterState.copy(minArea = minVal, maxArea = maxVal)
                },
            )
            HorizontalDivider()
            // Availabnility and  // Apply Filter utton
            BottomSheetAvailabilityApply(
                filterState,
                onAvailabilityChange = {availability ->
                        filterState = filterState.copy(availability = availability) // Fixed: update filterState
                },
                onApply = onApply,
                onDismissRequest = onDismissRequest,
                scope = scope,
                sheetState = sheetState,
            )
        }
    }
}
//
//@Preview(
//    showBackground = true,
//    showSystemUi = true,
//)
//@Composable
//fun BottomSheetFilterPreview() {
//    BottomSheetFilter(
//        onApply = {},
//        currentFilters = PropertyFilter(),
//        onDismissRequest = {},
//    )
//}
