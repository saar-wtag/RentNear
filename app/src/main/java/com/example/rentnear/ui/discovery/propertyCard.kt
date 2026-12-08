package com.example.rentnear.ui.discovery

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.property.ExpensesEntity
import com.example.rentnear.data.locals.property.SamplePropertyEntity
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.core.R
import coil3.compose.AsyncImage
import java.text.NumberFormat

@Composable
fun propertyCard(
    property: SamplePropertyEntity,
    isFavourite: Boolean,
    onFavourite:()-> Unit,
    onClick:()->Unit
){
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                Modifier.fillMaxWidth().height(200.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                ,
                contentAlignment = Alignment.Center,
            ) {

                Log.d("Image", "propertyCard: ${property.imageUrls.isNotEmpty()}")
                ImageCarousel(property.imageUrls)



                   // availability
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = property.availability,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                   // Favourite Icon
                   Surface(
                       shape= CircleShape,
                       modifier = Modifier.align(alignment = Alignment.TopEnd)
                   ) {
                       IconButton(onClick =onFavourite
                           ,
                           colors = IconButtonDefaults.iconButtonColors(
                               containerColor = Color.Transparent,
                               contentColor = MaterialTheme.colorScheme.primary,
                               disabledContainerColor = Color.Transparent,
                               disabledContentColor = Color.Gray
                           )
                       ){
                           Icon(  modifier = Modifier,
                               imageVector = if(isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                               contentDescription = "Favorite",
                               tint = MaterialTheme.colorScheme.primary,

                               )
                       }
                   }


            }
                // details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val rent = NumberFormat.getIntegerInstance().format(property.monthlyRent)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),

                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "৳$rent",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "/mon",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        propertySummary(property)
                    }
                }
            }
        }
}

@Preview(
    showSystemUi = true, showBackground = true
)
@Composable
fun propertyCardPreview(){
    val sample = SamplePropertyEntity(
        id = "prop_001",
        title = "Lakeview 3-Bedroom Luxury Apartment",
        description = "Spacious south-facing apartment overlooking Gulshan Lake with modern fittings, ample natural light, and 24/7 security.",
        area = "Gulshan 2",
        address = "House 18, Road 71, Gulshan 2, Dhaka 1212",
        latitude = 23.7945,
        longitude = 90.4142,
        propertyType = "Apartment",
        bedrooms = 3,
        bathrooms = 4,
        floorAreaSqFt = 2250,
        monthlyRent = 85000,
        expenses = ExpensesEntity(
            monthlyServiceCharge = 8000,
            monthlyUtilitiesEstimate = 5500,
            monthlyParkingFee = 3000,
            securityDeposit = 170000
        ),
        facilities = listOf("Lift", "Generator Backup", "24/7 Security", "CCTV", "Gym", "Rooftop Garden"),
        availability = "Available Now",
        imageUrls = listOf(
            "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2",
            "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688",
            "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267"
        ),
        videoUrl = null,
        createdAt = "2026-12-01T10:30:00Z",
        updatedAt = "2026-12-05T14:15:00Z"
    )
    propertyCard(
        sample,
        isFavourite = TODO(),
        onFavourite = TODO(),
        onClick = TODO()
    )
}

//