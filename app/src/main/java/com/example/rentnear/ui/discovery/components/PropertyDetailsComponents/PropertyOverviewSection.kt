package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.BuildConfig
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.PrimaryTeal
import com.example.rentnear.ui.discovery.components.PrimaryText
import com.example.rentnear.ui.discovery.components.SecondaryText
import com.example.rentnear.ui.discovery.components.SortType
import com.example.rentnear.ui.discovery.utils.LocationRequester
import com.example.rentnear.ui.viewModels.PropertyViewModel
import com.example.rentnear.utils.toRelativeTime
import java.text.NumberFormat

@Composable
fun PropertyOverViewSection(
    property: PropertyEntity,
    propertyViewModel: PropertyViewModel = hiltViewModel()
){

    val userLocation by propertyViewModel.userLocation.collectAsStateWithLifecycle()

    // calcualte the distance from current locatipn

    val distanceInKm = userLocation?.let{ curLoc ->
        val distance = propertyViewModel.calculateDistance(
            userLocation = curLoc,
            propertyLocation = property,
        )
        "%.2f km away".format(distance / 1000f)
    }?: "Distance Unavailable"
    val rent = NumberFormat.getIntegerInstance().format(property.monthlyRent)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // availability + listing time
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if(property.availability == "AVAILABLE") MaterialTheme.colorScheme.secondaryContainer else Color.Red)
                        .padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)

                ) {

                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if(property.availability == "AVAILABLE") MaterialTheme.colorScheme.secondary else Color.Red)
                    )
                    Text(
                        text = property.availability,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = "${property.createdAt.toRelativeTime()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
            Text(
                text = property.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp,
                color = PrimaryText
            )

            // location and distance
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "property location",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,

                    )
                Text(
                    style = MaterialTheme.typography.bodySmall,
                    text= (if (property.address.isNotBlank()) property.address else property.area  ) + " • ${distanceInKm}",
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
            }
            Row(  modifier =
                Modifier
                    .wrapContentHeight(),
                verticalAlignment = Alignment.CenterVertically,) {
                Text(
                    text = "৳${rent}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "/mon",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Text(
                text = "Additional monthly expenses may apply",
                fontSize = 11.sp,
                color = SecondaryText
            )
        }

    }

}