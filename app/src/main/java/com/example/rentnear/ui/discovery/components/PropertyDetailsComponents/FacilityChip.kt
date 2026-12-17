package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


val onBackground = Color(0xFF0F172A)
val onSurface = Color(0xFF0F172A)
val PrimaryTeal = Color(0xFF00695C)
val LightTeal = Color(0xFFD9F7F1)
val ScreenBackground = Color(0xFFF5F7F6)
val BorderColor = Color(0xFFE7ECE9)
val SecondaryText = Color(0xFFAFAFAF)
val PrimaryText = Color(0xFF202824)

@Composable
fun FacilityChip(
    facility: String
){
//    Surface(
//        modifier = Modifier,
//        shape = RoundedCornerShape(16.dp),
//        shadowElevation = 4.dp,
//        contentColor = contentColorFor(backgroundColor = MaterialTheme.colorScheme.surface)
//    ) {
        Row(

            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .border(
                    width = 1.dp,
                    color = BorderColor,
                    shape = RoundedCornerShape(6.dp)
                ).background(MaterialTheme.colorScheme.surface)
                .padding(
                    horizontal = 9.dp,
                    vertical = 7.dp
                ),

            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)

        ) {

            Icon(
                imageVector = getFacilityIcon(facility),
                contentDescription = null,
                tint = PrimaryTeal,
                modifier = Modifier.size(16.dp)
            )

            Text(
                text = getFacilityLabel(facility),
                fontSize = 11.sp,
                color = PrimaryText
            )

    }

}