package com.example.rentnear.ui.library

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.data.locals.library.LibraryTabs
import com.example.rentnear.data.locals.library.SavedPropertiesScreen
import com.example.rentnear.ui.library.components.DraftScreen
import com.example.rentnear.ui.library.components.MyListingPropertyScreen
import com.example.rentnear.ui.viewModels.AuthviewModel
import com.example.rentnear.ui.viewModels.DraftViewModel
import com.example.rentnear.ui.viewModels.PropertyViewModel

@Composable
fun LibraryScreen(
    viewModel: PropertyViewModel = hiltViewModel(),
    authViewModel: AuthviewModel = hiltViewModel(),
    onViewDetails: (String) -> Unit = {},
    onEditClick: (String) -> Unit = {},
    onCreateDraft: () -> Unit = {},
    onContinueDraft: (String) -> Unit = {},
    draftViewModel: DraftViewModel = hiltViewModel(),
) {
    val favouriteProperties by viewModel.favouriteProperties.collectAsStateWithLifecycle()
    val myListings by viewModel.myListings.collectAsStateWithLifecycle()
    val session by authViewModel.currentSesssion.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val drafts by draftViewModel.drafts.collectAsStateWithLifecycle()
    val deletingDraftId by draftViewModel.deletingDraftId.collectAsStateWithLifecycle()
    val draftError by draftViewModel.error.collectAsStateWithLifecycle()
    val myListingFilter by viewModel.myListingsFilter.collectAsStateWithLifecycle()
    val myListingSearchQuery by viewModel.myListingsSearchQuery.collectAsStateWithLifecycle()
    val myListingSortType by viewModel.myListingsSortType.collectAsStateWithLifecycle()

    LaunchedEffect(draftError) {
        draftError?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            draftViewModel.clearError()
        }
    }
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val deletingPropertyId by viewModel.deletingPropertyId
        .collectAsStateWithLifecycle()

    val listingError by viewModel.listingError
        .collectAsStateWithLifecycle()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        LaunchedEffect(listingError) {
            listingError?.let { message ->
                Toast
                    .makeText(
                        context,
                        message,
                        Toast.LENGTH_SHORT,
                    ).show()

                viewModel.clearListingError()
            }
        }
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            LibraryTabs(
                selectedTabIndex = selectedTabIndex,
                savedCount = favouriteProperties.size,
                myListingsCount = myListings.size,
                draftCount = drafts.size,
                onTabSelected = {
                    selectedTabIndex = it
                },
            )

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
            ) {
                when (selectedTabIndex) {
                    2 -> {
                        DraftScreen(
                            drafts = drafts,
                            deletingDraftId = deletingDraftId,
                            onCreateDraft = onCreateDraft,
                            onContinueDraft = onContinueDraft,
                            onDeleteDraft = draftViewModel::deleteDraft,
                        )
                    }

                    0 -> {
                        SavedPropertiesScreen(
                            properties = favouriteProperties,
                            onRemoveFavourite = { propertyId ->
                                viewModel.toggleFavouriteProperty(
                                    propertyId,
                                    session?.email,
                                ) { isAdded ->

                                    if (!isAdded) {
                                        Toast
                                            .makeText(
                                                context,
                                                "Removed from favourites",
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                    }
                                }
                            },
                            onPropertyClick = { propertyId ->
                                onViewDetails(propertyId)
                            },
                        )
                    }

                    1 -> {
                        MyListingPropertyScreen(
                            myListings = myListings,
                            currentFilter = myListingFilter,
                            onFilterChanged = viewModel::setMyListingsFilter,
                            onPropertyClick = { propertyId ->
                                onViewDetails(propertyId)
                            },
                            onEditClick = { propertyId ->
                                onEditClick(propertyId)
                            },
                            onAvailabilityChange = { propertyId, status ->
                                viewModel.updateListingAvailability(propertyId, status)
                            },
                            onDeleteClick = { propertyId ->
                                viewModel.deleteListing(propertyId)
                            },
                            deletingPropertyId = deletingPropertyId,
                            searchQuery = myListingSearchQuery,
                            onSearchQueryChanged = viewModel::setMyListingsSearchQuery,
                            currentSortType = myListingSortType,
                            onSortChanged = viewModel::setMyListingsSortType,
                        )
                    }
                }
            }
        }
    }
}
