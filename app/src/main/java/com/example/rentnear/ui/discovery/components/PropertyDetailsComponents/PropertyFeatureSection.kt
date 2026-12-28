package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Bathtub
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.property.PropertyEntity
@Composable
fun PropertyFeatureSection(
    property: PropertyEntity
){
    Row (
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        PropertyFeatureItem(
            icon = Icons.Outlined.Bed,
            text = "${property.bedrooms} Beds",
            modifier = Modifier.weight(1f)
        )

        PropertyFeatureItem(
            icon = Icons.Outlined.Bathtub,
            text = "${property.bathrooms} Baths",
            modifier = Modifier.weight(1f)
        )

        PropertyFeatureItem(
            icon = Icons.Outlined.SquareFoot,
            text = "${property.floorAreaSqFt} sqft",
            modifier = Modifier.weight(1f)
        )

        PropertyFeatureItem(
            icon = Icons.Outlined.Apartment,
            text = property.propertyType,
            modifier = Modifier.weight(1f)
        )
    }
}