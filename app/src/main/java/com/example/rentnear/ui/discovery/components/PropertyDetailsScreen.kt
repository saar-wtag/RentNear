package com.example.rentnear.ui.discovery.components

import android.annotation.SuppressLint
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.util.TableInfo
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyDescription
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyDetailsTopBar
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyFeatureSection
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyMediaSection
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyOverViewSection
import com.example.rentnear.ui.viewModels.PropertyDetailsViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.FacilitiesSection
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.PropertyLocationSection
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.RentalExpenseSection
import com.example.rentnear.ui.discovery.components.PropertyDetailsComponents.SavePropertyBottomBar
import com.example.rentnear.ui.viewModels.AuthviewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel
import android.content.Intent.ACTION_SEND

val PrimaryTeal = Color(0xFF00695C)
val LightTeal = Color(0xFFD9F7F1)
val ScreenBackground = Color(0xFFF5F7F6)
val BorderColor = Color(0xFFE7ECE9)
val SecondaryText = Color(0xFF757575)
val PrimaryText = Color(0xFF202824)
@Composable
fun PropertyDetailsScreen(
    propertyId: String,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMapClick: (Double, Double, PropertyEntity) -> Unit = { _, _, _-> },
    propertyDetailsViewModel: PropertyDetailsViewModel = hiltViewModel(),
    propertyViewModel: PropertyViewModel = hiltViewModel(),
    authViewModel: AuthviewModel = hiltViewModel(),

) {
    val propertyState by propertyDetailsViewModel.propertyDetailState.collectAsStateWithLifecycle()
    val property = propertyState.property
    val session by authViewModel.currentSesssion.collectAsStateWithLifecycle()
    val favIds by propertyViewModel.favouriteIds.collectAsStateWithLifecycle()
    val context =  LocalContext.current
    var isFav = propertyId in favIds
    Log.d("PropetyDetails", "${favIds}")
    Scaffold(
        containerColor = ScreenBackground,
         topBar = {
             PropertyDetailsTopBar(
                 isFavorite = isFav,
                 onBackClick = onBackClick,
                 onShareClick = {
                        Log.d("share", "ShareButton Clicked")
                     val content = buildString {
                         appendLine("${property?.title}")
                         appendLine("${property?.monthlyRent}/mon")
                         appendLine("${property?.address}")
                         appendLine("Bed - ${property?.bedrooms}, Bath - ${property?.bathrooms}")
                     }
                     val sendIntent: Intent = Intent().apply{
                         action = ACTION_SEND
                         type = "text/plain"
                         putExtra(Intent.EXTRA_SUBJECT, "${property?.title}")
                         putExtra(Intent.EXTRA_TEXT, "${content}")
                     }
                     val shareIntent = Intent.createChooser(sendIntent, "share property via")
                     context.startActivity(shareIntent)
                 },
                 onFavoriteClick = {
                     Log.d("favourite", "clicked")
                     propertyViewModel.toggleFavouriteProperty(property!!.id, session?.email) { isAdded ->
                         val message =
                             if (isAdded) {
                                 "Added to favourites"
                             } else {
                                 "Removed from favourites"
                             }
                         Log.d("favourite", "Show Toast")
                         Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                     }
                 },
                 onProfileClick = onProfileClick
             )
         },
         bottomBar = {
             property?.let{
                 SavePropertyBottomBar(
                     onSaveClick = {
                         Log.d("favourite", "clicked")
                         propertyViewModel.toggleFavouriteProperty(property!!.id, session?.email) { isAdded ->
                             val message =
                                 if (isAdded) {
                                     "Added to favourites"
                                 } else {
                                     "Removed from favourites"
                                 }
                             Log.d("favourite", "Show Toast")
                             Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                         }
                     }
                 )
             }
         }
        )  { innerPadding ->
            when{
                propertyState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = PrimaryTeal
                        )
                    }
                }
                propertyState.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),

                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = propertyState.error ?: "Something went wrong",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                property != null -> {

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {

                        item {
                           PropertyMediaSection(
                               imageUrls = property?.imageUrls ?: emptyList(),
                               videoUrl = property?.videoUrl,
                               onVideoClick = { TODO()}
                           )
                       }
                    // property overvieew
                        item {
                            PropertyOverViewSection(property)
                        }
                        item {
                            PropertyFeatureSection(property)
                        }

                        // expenses
                        item {
                            RentalExpenseSection(
                                monthlyRent =
                                    property.monthlyRent.toDouble(),

                                serviceCharge =
                                    property.expenses.monthlyServiceCharge.toDouble(),

                                utilities =
                                    property.expenses.monthlyUtilitiesEstimate.toDouble(),

                                parkingFee= property.expenses.monthlyParkingFee.toDouble(),
                                securityDeposit =
                                    property.expenses.securityDeposit.toDouble()
                            )
                        }
                        item {
                            FacilitiesSection(
                                facilities = property.facilities.map{
                                    it.toString()
                                }
                            )
                        }
                        // description
                        item {
                            PropertyDescription(
                                title = "Description",
                                description = property.description
                            )
                        }

                        // Location
                        item {
                            PropertyLocationSection(
                                address = property.address,
                                latitude = property.latitude,
                                longitude = property.longitude,
                                onMapClick = onMapClick,
                                property = property
                            )
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ){
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = SecondaryText
                            )

                            Text("Property not found")
                        }
                    }
                }
            }

        }
    }