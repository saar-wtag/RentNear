package com.example.rentnear.ui.discovery.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.DisposableEffectScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Task
import java.security.Permission

@Composable
fun LocationRequester(
    onLocationUpdate:(latitude: Double, longitude: Double) -> Unit,
    onPermissionDenied: () -> Unit

){
    val localContext = LocalContext.current
    // permission
    val permission_granted = permissionManager(localContext, onPermissionDenied)
    getCurrentLocation(localContext, onLocationUpdate, permission_granted)



}

@SuppressLint("MissingPermission")
@Composable
fun getCurrentLocation(localContext: Context, onLocationUpdate:  (latitude: Double, longitude: Double) -> Unit, permission: Boolean) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(localContext)
    val locationRequest = remember {
        LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            10_000L,
        )
            .setMinUpdateIntervalMillis(5_000L)
//            .setMinUpdateDistanceMeters(10f)
            .build()
    }

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                onLocationUpdate(location.latitude, location.longitude)
            }
        }
    }

    DisposableEffect(permission) {
        if (permission) {
            fusedLocationClient.lastLocation.addOnSuccessListener { cached ->
                if (cached != null) {
                    onLocationUpdate(cached.latitude, cached.longitude)
                }
            }
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper. getMainLooper(),
            )
        }

        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

}
@Composable
fun permissionManager(localContext: Context, onPermissionDenied: () -> Unit): Boolean{
    // permision already granted
    var locationPermissionsAlreadyGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                localContext,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        localContext,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED,
        )
    }

    // ifg the permission not granted

    val list_of_permissions = listOf( Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION)
    val lifecycleOwner = LocalLifecycleOwner.current
    // Permission launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = {
                permissions ->
            val permission_granted = permissions.values.any { it }

            if(!permission_granted){
                onPermissionDenied()
            }

            locationPermissionsAlreadyGranted = permission_granted


        }

    )

    // launch the permission if not granted
    LaunchedEffect(Unit) {
        if(!locationPermissionsAlreadyGranted){
            launcher.launch(list_of_permissions.toTypedArray())
        }
    }

    // recheck the permission after return from the settings
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        locationPermissionsAlreadyGranted =
            ContextCompat.checkSelfPermission(
                localContext,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        localContext,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
    }
    return locationPermissionsAlreadyGranted
}


@Composable
fun getAddressFromCoordinates(
    latitude: Double,
    longitude: Double,
    context: Context,
    onAddressReady: (String) -> Unit,
) {
    val geocoder = Geocoder(context)
    val addresses = geocoder.getFromLocation(latitude, longitude, 1)

}