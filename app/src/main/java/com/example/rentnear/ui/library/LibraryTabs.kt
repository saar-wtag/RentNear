package com.example.rentnear.data.locals.library

import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun LibraryTabs(
    selectedTabIndex: Int,
    savedCount: Int,
    myListingsCount:Int,
    draftCount:Int,
    onTabSelected: (Int) -> Unit
) {

    val tabs = listOf(
        "Saved ($savedCount)",
        "My Listings (${myListingsCount})",
        "Drafts (${draftCount})"
    )

    PrimaryTabRow(
        selectedTabIndex = selectedTabIndex
    ) {

        tabs.forEachIndexed { index, title ->

            Tab(
                selected = selectedTabIndex == index,

                onClick = {
                    onTabSelected(index)
                },

                text = {
                    Text(title)
                }
            )
        }
    }
}
