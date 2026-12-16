package com.example.rentnear.ui.discovery

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.rentnear.R
import kotlinx.coroutines.delay

@Composable
fun ImageCarousel(images: List<String>) {
    // If there are no images
    if (images.isEmpty()) {
        Image(
            painter = painterResource(id = R.drawable.ic_rentnear),
            contentDescription = "Fall back image",
            Modifier.size(56.dp),
        )

        return
    }

    // Pager state
    val pagerState =
        rememberPagerState(
            pageCount = { images.size },
        )

    // Observe whether the user is dragging
    val isDragged by pagerState.interactionSource
        .collectIsDraggedAsState()

    // Auto-sliding
    LaunchedEffect(pagerState, isDragged, images.size) {
        if (!isDragged && images.size > 1) {
            while (true) {
                delay(3000)

                if (!pagerState.isScrollInProgress) {
                    val nextPage =
                        (pagerState.currentPage + 1) % images.size

                    pagerState.animateScrollToPage(nextPage)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Images
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(),
                pageSpacing = 8.dp,
                modifier = Modifier.fillMaxSize(),
            ) { index ->

                AsyncImage(
                    model = images[index],
                    contentDescription = "Property photo ${index + 1}",
                    contentScale = ContentScale.Crop,
                    placeholder =
                        ColorPainter(
                            MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    error =
                        ColorPainter(
                            MaterialTheme.colorScheme.errorContainer,
                        ),
                    onError = { state ->
                        Log.e(
                            "CoilError",
                            "Failed to load ${images[index]}",
                            state.result.throwable,
                        )
                    },
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                )
            }

            // Slider numbers badge
            if (images.size > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 10.dp, vertical = 6.dp).border(width = 2.dp, color = Color.Red)
                ) {
                    androidx.compose.material3.Text(
                        text = "${pagerState.currentPage + 1}/${images.size}",
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Indicator dots
        if (images.size > 1) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp).border(width = 2.dp, color = Color.Red),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(images.size) { index ->

                    Box(
                        modifier =
                            Modifier
                                .padding(horizontal = 4.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == index) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                    )
                }
            }
        }
    }
}
