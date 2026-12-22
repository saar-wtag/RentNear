package com.example.rentnear.ui.discovery

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.property.ExpensesEntity
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.CardComponents.CardAvailabilityFavouriteIcon
import com.example.rentnear.ui.discovery.components.CardComponents.CardDetails
import java.text.NumberFormat

@Composable
fun propertyCard(
    property: PropertyEntity,
    isFavourite: Boolean,
    onFavourite: () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Log.d("Image", "propertyCard: ${property.imageUrls.isNotEmpty()}")
                ImageCarousel(property.imageUrls)

                // availability and FavouiteIcon
                CardAvailabilityFavouriteIcon(
                    isFavourite,
                    onFavourite,
                    property,
                )
            }
            // details
            CardDetails(property)
        }
    }
    }
//@Preview(
//            showSystemUi = true,
//            showBackground = true,
//        )
//        @Composable
//        fun propertyCardPreview() {
//            val sample =
//                PropertyEntity(
//                    id = "prop_001",
//                    title = "Lakeview 3-Bedroom Luxury Apartment",
//                    description = "Spacious south-facing apartment overlooking Gulshan Lake with modern fittings, ample natural light, and 24/7 security.",
//                    area = "Gulshan 2",
//                    address = "House 18, Road 71, Gulshan 2, Dhaka 1212",
//                    latitude = 23.7945,
//                    longitude = 90.4142,
//                    propertyType = "Apartment",
//                    bedrooms = 3,
//                    bathrooms = 4,
//                    floorAreaSqFt = 2250,
//                    monthlyRent = 85000,
//                    expenses =
//                        ExpensesEntity(
//                            monthlyServiceCharge = 8000,
//                            monthlyUtilitiesEstimate = 5500,
//                            monthlyParkingFee = 3000,
//                            securityDeposit = 170000,
//                        ),
//                    facilities = listOf(
//                        "Lift",
//                        "Generator Backup",
//                        "24/7 Security",
//                        "CCTV",
//                        "Gym",
//                        "Rooftop Garden"
//                    ),
//                    availability = "Available Now",
//                    imageUrls =
//                        listOf(
//                            "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2",
//                            "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688",
//                            "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267",
//                        ),
//                    videoUrl = null,
//                    createdAt = "2026-12-01T10:30:00Z",
//                    updatedAt = "2026-12-05T14:15:00Z",
//                )
//            propertyCard(
//                sample,
//                isFavourite = TODO(),
//                onFavourite = TODO(),
//                onClick = TODO(),
//            )
//        }
////
