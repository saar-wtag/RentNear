package com.example.rentnear.ui.discovery.components.CardComponents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.property.PropertyEntity
import com.example.rentnear.ui.discovery.propertySummary
import java.text.NumberFormat

@Composable
fun CardDetails(
    property: PropertyEntity
){
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(
            Modifier.padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val rent = NumberFormat.getIntegerInstance().format(property.monthlyRent)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "৳$rent",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "/mon",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            propertySummary(property)
        }
    }
}