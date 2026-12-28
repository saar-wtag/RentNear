package com.example.rentnear.ui.map.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PriceMarkerPill(
    monthlyRent: Int,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
) {
    val durationMillis = 220
    val formattedRent = if (monthlyRent % 1000 == 0) {
        "৳${monthlyRent / 1000}k"
    } else {
        "৳${monthlyRent / 1000.0}k"
    }

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else Color.White,
        animationSpec = tween(durationMillis),
        label = "Marker background",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else activeColor,
        animationSpec = tween(durationMillis),
        label = "Marker foreground",
    )

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.94f,
        animationSpec = tween(220),
        label = "Marker scale",
    )

    val iconAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(220),
        label = "Marker icon opacity",
    )

    Surface(
        onClick = onClick,
        modifier = Modifier.graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            scaleX = scale
            scaleY = scale
        },
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(16.dp)
                    .graphicsLayer { alpha = iconAlpha },
            )

            Text(
                text = formattedRent,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}