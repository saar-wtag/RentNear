package com.example.rentnear

import com.example.rentnear.data.locals.library.draft.DraftEntity
import com.example.rentnear.ui.library.components.missingFields
import org.junit.Assert.assertEquals
import org.junit.Test

class DraftProgressTest {
    private val ready = DraftEntity(
        ownerId = 1, title = "Studio", monthlyRent = "18000", floorAreaSqFt = "600",
        area = "Mirpur", address = "Road 1", latitude = 23.8, longitude = 90.4,
    )

    @Test fun emptyDraftHasFiveMissingSteps() {
        assertEquals(5, DraftEntity(ownerId = 1).missingFields().size)
    }

    @Test fun photosAndDescriptionAreOptional() {
        assertEquals(emptyList<String>(), ready.missingFields())
    }

    @Test fun partialAddressAndPartialPinEachCountOnce() {
        assertEquals(listOf("Area and address", "Pin on map"),
            ready.copy(address = " ", latitude = null).missingFields())
    }

    @Test fun invalidNumbersDoNotCountAsComplete() {
        assertEquals(listOf("Monthly rent", "Floor area"),
            ready.copy(monthlyRent = "abc", floorAreaSqFt = "0").missingFields())
    }
}
