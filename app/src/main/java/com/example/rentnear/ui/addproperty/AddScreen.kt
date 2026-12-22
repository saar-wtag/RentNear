package com.example.rentnear.ui.addproperty

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.addproperty.components.FacilitiesSelector
import com.example.rentnear.ui.addproperty.components.PropertyImageSection
import com.example.rentnear.ui.addproperty.components.PropertyLocationPicker
import com.example.rentnear.ui.addproperty.utils.createImageUri
import com.example.rentnear.ui.viewModels.AddPropertyViewModel

@Composable
fun AddScreen(
    viewModel: AddPropertyViewModel = hiltViewModel(),
    onSaved: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var cameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture(),
        ) { success ->
            val uri = cameraUri
            if (success && uri != null) {
                viewModel.addImages(listOf(uri))
            }
            cameraUri = null
        }

    LaunchedEffect(state.isDraftSaved) {
        if (state.isDraftSaved) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            Toast.makeText(context, "Draft saved", Toast.LENGTH_SHORT).show()
            if (!viewModel.isContinuingDraft) scrollState.scrollTo(0)
            viewModel.clearDraftSuccess()
            onSaved()
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            val message =
                if (viewModel.isEditing) {
                    "Property updated successfully"
                } else if (viewModel.isContinuingDraft) {
                    "Draft published successfully"
                } else {
                    "Property saved successfully"
                }
            Toast
                .makeText(
                    context,
                    message,
                    Toast.LENGTH_SHORT,
                ).show()

            viewModel.clearSaveSuccess()

            onSaved()
        }
    }

    if (viewModel.isLoadingExistingForm && !state.editReady) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (state.isLoadingEdit) {
                CircularProgressIndicator()
            } else {
                Text(
                    text =
                        state.generalError
                            ?: "Unable to load property",
                )
            }
        }

        return
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!viewModel.isLoadingExistingForm) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = "Local • New Listing",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 6.dp,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        // Image Section
        PropertyImageSection(
            images = state.images,
            onCameraClick = {
                try {
                    val uri = createImageUri(context)
                    cameraUri = uri.toString()
                    cameraLauncher.launch(uri)
                } catch (e: Exception) {
                    Log.e("AddScreen", "Camera error", e)
                    cameraUri = null
                    Toast.makeText(context, "Unable to open camera", Toast.LENGTH_SHORT).show()
                }
            },
            onImagesSelected = { images ->
                viewModel.addImages(images)
            },
            onRemoveImage = { image ->
                viewModel.removeImage(image)
            },
        )

        Text(
            text = "Property Details",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        // Title
        OutlinedTextField(
            value = state.title,
            onValueChange = { title ->
                viewModel.updateState { it.copy(title = title) }
            },
            label = { Text("Property Title *") },
            isError = state.titleError != null,
            supportingText = state.titleError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        // Description
        OutlinedTextField(
            value = state.description,
            onValueChange = { description ->
                if (description.length <= 500) {
                    viewModel.updateState { it.copy(description = description) }
                }
            },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            supportingText = { Text("${state.description.length}/500") },
            shape = RoundedCornerShape(14.dp),
        )

        // Monthly Rent
        OutlinedTextField(
            value = state.monthlyRent,
            onValueChange = { rent ->
                viewModel.updateState { it.copy(monthlyRent = rent) }
            },
            label = { Text("Monthly Rent *") },
            placeholder = { Text("25000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = state.monthlyRentError != null,
            supportingText = state.monthlyRentError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        // Floor Area
        OutlinedTextField(
            value = state.floorAreaSqFt,
            onValueChange = { area ->
                viewModel.updateState { it.copy(floorAreaSqFt = area) }
            },
            label = { Text("Floor Area (sq. ft.) *") },
            placeholder = { Text("1200") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = state.floorAreaError != null,
            supportingText = state.floorAreaError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        Text(
            text = "Location",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        // Area
        OutlinedTextField(
            value = state.area,
            onValueChange = { area ->
                viewModel.updateState { it.copy(area = area) }
            },
            label = { Text("Area *") },
            placeholder = { Text("Dhanmondi") },
            isError = state.areaError != null,
            supportingText = state.areaError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        // Street Address
        OutlinedTextField(
            value = state.address,
            onValueChange = { address ->
                viewModel.updateState { it.copy(address = address) }
            },
            label = { Text("Street Address *") },
            placeholder = { Text("House 42, Road 27, Dhanmondi") },
            isError = state.addressError != null,
            supportingText = state.addressError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        )

        // Property Location Picker
        PropertyLocationPicker(
            selectedLocation = state.selectedLocation,
            onLocationSelected = { point ->
                viewModel.updateState { it.copy(selectedLocation = point) }
            },
        )

        state.locationError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        // Facilities Selector
        FacilitiesSelector(
            selectedFacilities = state.facilities,
            onFacilityClick = viewModel::toggleFacility,
        )

        state.generalError?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        val canSave = !state.isSaving && !state.isSavingDraft
        if (!viewModel.isEditing) {
            OutlinedButton(
                onClick = viewModel::saveDraft,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                if (state.isSavingDraft) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Save as Draft")
                }
            }
        }
        Button(
            onClick = {
                viewModel.saveProperty()
            },
            enabled = canSave,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text =
                        if (viewModel.isEditing) {
                            "Save Changes"
                        } else if (viewModel.isContinuingDraft) {
                            "Publish Listing"
                        } else {
                            "Save Listing"
                        },
                )
            }
        }
        Spacer(
            modifier = Modifier.height(24.dp),
        )
    }
}
