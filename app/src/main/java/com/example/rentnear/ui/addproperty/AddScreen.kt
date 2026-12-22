package com.example.rentnear.ui.addproperty

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.ui.viewModels.AddPropertyViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rentnear.ui.addproperty.components.PropertyImageSection
import com.example.rentnear.ui.addproperty.utils.createImageUri

@Composable
fun AddScreen(
    viewModel: AddPropertyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var cameraUri by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = cameraUri
        if (success && uri != null) {
            viewModel.addImages(listOf(uri))
        }

        cameraUri = null
    }
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(
                context,
                "Property saved successfully",
                Toast.LENGTH_SHORT
            ).show()

            viewModel.clearSaveSuccess()
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "Local • New Listing",
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),
                style = MaterialTheme.typography.labelMedium
            )
        }


        // imgage
        PropertyImageSection(
            images = state.images,
            onCameraClick = {
                try {
                    // create the uri
                    Log.d("CameraDebug", "Creating image URI")

                    val uri = createImageUri(context)
                    Log.d("CameraDebug", "URI created: $uri")

                    cameraUri = uri.toString()
                    Log.d("CameraDebug", "Launching camera")

                    cameraLauncher.launch(uri)
                    Log.d("CameraDebug", "Launch requested")


                } catch (e: Exception) {
                    Log.e("CameraDebug", "Camera operation failed", e)

                    cameraUri = null
                    Toast.makeText(context, "Unable to open camera", Toast.LENGTH_SHORT).show()
                }
            },
            onImagesSelected = { images ->
                viewModel.addImages(images)
            },
            onRemoveImage = { image ->
                viewModel.remoteImage(image)
            }
        )

        Text(
            text = "Property Details",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = state.title,
            onValueChange = { title ->
                viewModel.updateState {
                    it.copy(title = title)
                }
            },
            label = {
                Text("Property Title *")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        OutlinedTextField(
            value = state.description,
            onValueChange = { description ->
                if (description.length <= 500) {
                    viewModel.updateState {
                        it.copy(description = description)
                    }
                }
            },
            label = {
                Text("Description")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            supportingText = {
                Text("${state.description.length}/500")
            },
            shape = RoundedCornerShape(14.dp)
        )

        Text(
            text = "Property Details",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = state.title,
            onValueChange = { title ->
                viewModel.updateState {
                    it.copy(title = title)
                }
            },
            label = {
                Text("Property Title *")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = state.description,
            onValueChange = { description ->
                if (description.length <= 500) {
                    viewModel.updateState {
                        it.copy(description = description)
                    }
                }
            },
            label = {
                Text("Description")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            supportingText = {
                Text("${state.description.length}/500")
            },
            shape = RoundedCornerShape(14.dp)
        )
        Text(
            text = "Location",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = state.area,
            onValueChange = { area ->
                viewModel.updateState {
                    it.copy(area = area)
                }
            },
            label = {
                Text("Area *")
            },
            placeholder = {
                Text("Dhanmondi")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = state.address,
            onValueChange = { address ->
                viewModel.updateState {
                    it.copy(address = address)
                }
            },
            label = {
                Text("Street Address *")
            },
            placeholder = {
                Text("House 42, Road 27, Dhanmondi")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Button(
            onClick = {
            },
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Save Listing",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )


    }

}