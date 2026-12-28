package com.example.rentnear.ui.discovery.components.PropertyDetailsComponents

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Balcony
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Elevator
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalParking
import androidx.compose.material.icons.outlined.Pool
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.ui.graphics.vector.ImageVector


fun getFacilityIcon(
    facility: String
): ImageVector {

    return when (facility.uppercase()) {

        "ELEVATOR", "LIFT" ->
            Icons.Outlined.Elevator

        "BALCONY" ->
            Icons.Outlined.Balcony

        "SECURITY" ->
            Icons.Outlined.Security

        "PARKING", "COVERED_PARKING" ->
            Icons.Outlined.LocalParking

        "GENERATOR", "GENERATOR_BACKUP" ->
            Icons.Outlined.Bolt

        "WIFI", "WI_FI" ->
            Icons.Outlined.Wifi

        "GAS", "GAS_SUPPLY" ->
            Icons.Outlined.LocalFireDepartment

        "CCTV" ->
            Icons.Outlined.Videocam

        "GYM" ->
            Icons.Outlined.FitnessCenter

        "SWIMMING_POOL" ->
            Icons.Outlined.Pool

        "AIR_CONDITIONING" ->
            Icons.Outlined.AcUnit

        "WATER_SUPPLY" ->
            Icons.Outlined.WaterDrop

        else ->
            Icons.Outlined.CheckCircle
    }
}

fun getFacilityLabel(
    facility: String
): String {

    return when (facility.uppercase()) {

        "ELEVATOR", "LIFT" ->
            "Lift / Elevator"

        "WIFI", "WI_FI" ->
            "Wi-Fi"

        "GENERATOR", "GENERATOR_BACKUP" ->
            "Generator Backup"

        "GAS", "GAS_SUPPLY" ->
            "Gas Supply"

        "CCTV" ->
            "CCTV"

        else ->
            facility
    }
}