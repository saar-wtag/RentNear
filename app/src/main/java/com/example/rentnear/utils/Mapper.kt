package com.example.rentnear.utils

import android.os.Build
import android.text.format.DateUtils
import androidx.annotation.RequiresApi
import com.example.rentnear.data.locals.property.ExpensesEntity
import com.example.rentnear.data.locals.property.PropertyDto
import com.example.rentnear.data.locals.property.PropertyEntity
import java.time.Instant

fun PropertyDto.toEntity(): PropertyEntity =
    PropertyEntity(
        id = id,
        title = title,
        description = description,
        area = area,
        address = address,
        latitude = latitude,
        longitude = longitude,
        propertyType = propertyType,
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        floorAreaSqFt = floorAreaSqFt,
        monthlyRent = monthlyRent,
        expenses =
            ExpensesEntity(
                monthlyServiceCharge =
                    expenses.monthlyServiceCharge,
                monthlyUtilitiesEstimate =
                    expenses.monthlyUtilitiesEstimate,
                monthlyParkingFee =
                    expenses.monthlyParkingFee,
                securityDeposit =
                    expenses.securityDeposit,
            ),
        facilities = facilities,
        availability = availability,
        imageUrls = imageUrls,
        videoUrl = videoUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

@RequiresApi(Build.VERSION_CODES.O)
fun String.toRelativeTime(): String {
    return try {
        val timeInMillis = Instant.parse(this).toEpochMilli()
        DateUtils.getRelativeTimeSpanString(
            timeInMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()
    } catch (e: Exception) {
        this // Fallback if the string is malformed or empty
    }
}