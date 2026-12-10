package com.example.rentnear.utils

import com.example.rentnear.data.locals.property.ExpensesEntity
import com.example.rentnear.data.locals.property.PropertyDto
import com.example.rentnear.data.locals.property.PropertyEntity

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
